package com.packseals.jewelryrfid.rfid;

import com.gg.reader.api.dal.GClient;
import com.gg.reader.api.dal.HandlerTagEpcLog;
import com.gg.reader.api.protocol.gx.EnumG;
import com.gg.reader.api.protocol.gx.LogBaseEpcInfo;
import com.gg.reader.api.protocol.gx.MsgBaseInventoryEpc;
import com.gg.reader.api.protocol.gx.MsgBaseStop;
import com.gg.reader.api.protocol.gx.ParamEpcReadTid;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public final class NationG2RfidReader {
    private static final String POWER_CONTROL_PATH = "/proc/gpiocontrol/set_uhf";
    private static final String SERIAL_PORT = "/dev/ttyS3:";
    private static final int[] BAUD_RATES = {460800, 115200};
    private static final NationG2RfidReader INSTANCE = new NationG2RfidReader();

    private final GClient client = new GClient();
    private final ExecutorService commandExecutor = Executors.newSingleThreadExecutor();
    private final ScheduledExecutorService callbackExecutor = Executors.newSingleThreadScheduledExecutor();
    private final ConcurrentHashMap<String, PendingTagRead> pendingReads = new ConcurrentHashMap<>();
    private final AtomicBoolean firstTagHandled = new AtomicBoolean();
    private ScheduledFuture<?> pendingFlush;
    private volatile Listener listener;
    private volatile boolean connected;
    private volatile boolean scanning;
    private volatile boolean starting;
    private volatile boolean powered;
    private volatile boolean singleTagScan;

    private NationG2RfidReader() {}

    public static NationG2RfidReader getInstance() {
        return INSTANCE;
    }

    public boolean isConnected() {
        return connected;
    }

    public boolean isScanning() {
        return scanning;
    }

    public synchronized void startInventory(Listener newListener, boolean stopAfterFirstTag,
                                            OperationCallback callback) {
        if (scanning || starting) {
            complete(callback, null);
            return;
        }
        starting = true;
        listener = newListener;
        singleTagScan = stopAfterFirstTag;
        firstTagHandled.set(false);
        pendingReads.clear();
        if (pendingFlush != null) {
            pendingFlush.cancel(false);
        }
        pendingFlush = callbackExecutor.scheduleAtFixedRate(
                this::flushPendingReads, 150, 150, TimeUnit.MILLISECONDS);
        publishState("Connecting to Nation G2 reader…");
        commandExecutor.execute(() -> {
            try {
                openReaderIfNeeded();
                client.onTagEpcLog = createTagCallback();
                client.sendUnsynMsg(new MsgBaseStop());
                MsgBaseInventoryEpc inventory = new MsgBaseInventoryEpc();
                inventory.setAntennaEnable(EnumG.AntennaNo_1);
                inventory.setInventoryMode(EnumG.InventoryMode_Inventory);
                inventory.setReadTid(new ParamEpcReadTid(EnumG.ParamTidMode_Auto, 6));
                client.sendSynMsg(inventory);
                if (inventory.getRtCode() != 0) {
                    throw new IllegalStateException("Inventory start failed: " + inventory.getRtMsg());
                }
                scanning = true;
                starting = false;
                publishState("Nation G2 reader connected; RFID scanning.");
                complete(callback, null);
            } catch (Exception exception) {
                scanning = false;
                starting = false;
                finishTagCallbacks();
                releaseAfterFailure(exception);
                publishState("RFID reader error: " + safeMessage(exception));
                complete(callback, exception);
            }
        });
    }

    public void stopInventory(OperationCallback callback) {
        commandExecutor.execute(() -> {
            try {
                stopOnCommandThread();
                publishState(connected ? "Reader connected; scanning stopped." : "Reader disconnected.");
                complete(callback, null);
            } catch (Exception exception) {
                publishState("Could not stop RFID scanning: " + safeMessage(exception));
                complete(callback, exception);
            }
        });
    }

    public void close(OperationCallback callback) {
        commandExecutor.execute(() -> {
            Exception failure = null;
            try {
                if (connected && scanning) {
                    stopOnCommandThread();
                }
            } catch (Exception exception) {
                failure = exception;
            }
            client.onTagEpcLog = null;
            finishTagCallbacks();
            if (connected) {
                try {
                    if (!client.close()) {
                        failure = appendFailure(failure,
                                new IllegalStateException("Reader connection did not close."));
                    }
                } catch (Exception exception) {
                    failure = appendFailure(failure, exception);
                } finally {
                    connected = false;
                }
            }
            scanning = false;
            if (powered) {
                try {
                    setReaderPower(false);
                } catch (Exception exception) {
                    failure = appendFailure(failure, exception);
                }
            }
            publishState(failure == null ? "Nation G2 reader disconnected."
                    : "Reader cleanup error: " + safeMessage(failure));
            listener = null;
            complete(callback, failure);
        });
    }

    private HandlerTagEpcLog createTagCallback() {
        return (source, tag) -> {
            if (tag == null || tag.getResult() != 0 || tag.getEpc() == null
                    || tag.getEpc().trim().isEmpty()) {
                return;
            }
            pendingReads.compute(tag.getEpc(), (epc, pending) -> {
                if (pending == null) {
                    return new PendingTagRead(tag);
                }
                pending.add(tag);
                return pending;
            });
            if (singleTagScan && firstTagHandled.compareAndSet(false, true)) {
                commandExecutor.execute(() -> {
                    try {
                        stopOnCommandThread();
                        publishState("RFID tag captured; scanning stopped.");
                    } catch (Exception exception) {
                        publishState("Tag captured, but reader stop failed: " + safeMessage(exception));
                    }
                });
            }
        };
    }

    private void openReaderIfNeeded() throws Exception {
        if (connected) {
            return;
        }
        setReaderPower(true);
        Thread.sleep(300);
        for (int baudRate : BAUD_RATES) {
            if (!client.openAndroidSerial(SERIAL_PORT + baudRate, 1000)) {
                continue;
            }
            connected = true;
            MsgBaseStop stop = new MsgBaseStop();
            client.sendSynMsg(stop);
            if (stop.getRtCode() == 0) {
                return;
            }
            client.close();
            connected = false;
        }
        setReaderPower(false);
        throw new IllegalStateException("Could not open /dev/ttyS3 at 460800 or 115200 baud.");
    }

    private void stopOnCommandThread() {
        if (!connected || !scanning) {
            scanning = false;
            client.onTagEpcLog = null;
            finishTagCallbacks();
            return;
        }
        MsgBaseStop stop = new MsgBaseStop();
        client.sendSynMsg(stop);
        if (stop.getRtCode() != 0) {
            throw new IllegalStateException("Reader stop failed: " + stop.getRtMsg());
        }
        scanning = false;
        client.onTagEpcLog = null;
        finishTagCallbacks();
    }

    private void finishTagCallbacks() {
        flushPendingReads();
        if (pendingFlush != null) {
            pendingFlush.cancel(false);
            pendingFlush = null;
        }
    }

    private void setReaderPower(boolean enabled) throws IOException, InterruptedException {
        try (FileOutputStream output = new FileOutputStream(POWER_CONTROL_PATH)) {
            output.write((enabled ? "1" : "0").getBytes(StandardCharsets.US_ASCII));
            output.flush();
        }
        powered = enabled;
        Thread.sleep(300);
    }

    private void releaseAfterFailure(Exception original) {
        client.onTagEpcLog = null;
        finishTagCallbacks();
        if (connected) {
            try {
                if (!client.close()) {
                    original.addSuppressed(new IllegalStateException("Reader connection did not close."));
                }
            } catch (Exception exception) {
                original.addSuppressed(exception);
            } finally {
                connected = false;
            }
        }
        if (powered) {
            try {
                setReaderPower(false);
            } catch (Exception cleanupException) {
                original.addSuppressed(cleanupException);
            }
        }
    }

    private Exception appendFailure(Exception current, Exception additional) {
        if (current == null) {
            return additional;
        }
        current.addSuppressed(additional);
        return current;
    }

    private void publishState(String message) {
        Listener target = listener;
        callbackExecutor.execute(() -> {
            if (target != null) {
                target.onStateChanged(message, connected, scanning);
            }
        });
    }

    private void flushPendingReads() {
        pendingReads.forEach((epc, pending) -> {
            if (pendingReads.remove(epc, pending)) {
                TagRead read = pending.toTagRead();
                callbackExecutor.execute(() -> {
                    Listener target = listener;
                    if (target != null) {
                        target.onTagRead(read);
                    }
                });
            }
        });
    }

    private void complete(OperationCallback callback, Exception exception) {
        if (callback != null) {
            callbackExecutor.execute(() -> callback.onComplete(exception));
        }
    }

    private String safeMessage(Exception exception) {
        return exception.getMessage() == null ? "hardware communication failed" : exception.getMessage();
    }

    public interface Listener {
        void onTagRead(TagRead tag);
        void onStateChanged(String message, boolean connected, boolean scanning);
    }

    public interface OperationCallback {
        void onComplete(Exception error);
    }

    public static final class TagRead {
        public final String epc;
        public final String tid;
        public final int rssi;
        public final int antennaId;
        public final int readCount;

        private TagRead(String epc, String tid, int rssi, int antennaId, int readCount) {
            this.epc = epc;
            this.tid = tid;
            this.rssi = rssi;
            this.antennaId = antennaId;
            this.readCount = readCount;
        }
    }

    private static final class PendingTagRead {
        private final String epc;
        private String tid;
        private int rssi;
        private int antennaId;
        private int readCount = 1;

        private PendingTagRead(LogBaseEpcInfo tag) {
            epc = tag.getEpc();
            update(tag);
        }

        private synchronized void add(LogBaseEpcInfo tag) {
            readCount++;
            update(tag);
        }

        private void update(LogBaseEpcInfo tag) {
            tid = tag.getTid();
            rssi = tag.getRssi();
            antennaId = tag.getAntId();
        }

        private synchronized TagRead toTagRead() {
            return new TagRead(epc, tid, rssi, antennaId, readCount);
        }
    }
}
