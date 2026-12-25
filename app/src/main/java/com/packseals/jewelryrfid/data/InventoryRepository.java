package com.packseals.jewelryrfid.data;

import android.content.Context;
import androidx.lifecycle.LiveData;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class InventoryRepository {
    private static volatile InventoryRepository instance;
    private final JewelryDao dao;
    private final UserDao userDao;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    private InventoryRepository(Context context) {
        JewelryDatabase database = JewelryDatabase.getInstance(context);
        dao = database.jewelryDao();
        userDao = database.userDao();
    }

    public static InventoryRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (InventoryRepository.class) {
                if (instance == null) {
                    instance = new InventoryRepository(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    public LiveData<List<JewelryItem>> observeItems() {
        return dao.observeItems();
    }

    public LiveData<Integer> observeItemCount() {
        return dao.observeItemCount();
    }

    public LiveData<Integer> observeTaggedCount() {
        return dao.observeTaggedCount();
    }

    public void execute(Runnable operation) {
        io.execute(operation);
    }

    public JewelryDao jewelryDao() {
        return dao;
    }

    public UserDao userDao() {
        return userDao;
    }
}
