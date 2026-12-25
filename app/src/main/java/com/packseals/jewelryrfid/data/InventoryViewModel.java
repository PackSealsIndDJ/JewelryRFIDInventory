package com.packseals.jewelryrfid.data;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import java.util.List;

public class InventoryViewModel extends AndroidViewModel {
    private final InventoryRepository repository;

    public InventoryViewModel(@NonNull Application application) {
        super(application);
        repository = InventoryRepository.getInstance(application);
    }

    public LiveData<List<JewelryItem>> items() {
        return repository.observeItems();
    }

    public LiveData<Integer> itemCount() {
        return repository.observeItemCount();
    }

    public LiveData<Integer> taggedCount() {
        return repository.observeTaggedCount();
    }
}
