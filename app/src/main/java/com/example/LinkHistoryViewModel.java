package com.example;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.data.LinkHistoryEntity;
import com.example.data.LinkHistoryRepository;

import java.util.List;

/**
 * ViewModel coordinating local Room history state with the UI.
 */
public class LinkHistoryViewModel extends AndroidViewModel {

    private final LinkHistoryRepository repository;
    private final LiveData<List<LinkHistoryEntity>> recentLinks;

    public LinkHistoryViewModel(@NonNull Application application) {
        super(application);
        this.repository = new LinkHistoryRepository(application);
        this.recentLinks = repository.getRecentLinks();
    }

    @NonNull
    public LiveData<List<LinkHistoryEntity>> getRecentLinks() {
        return recentLinks;
    }

    public void saveLink(
            @NonNull String fileId,
            @NonNull String originalLink,
            @NonNull String directLink
    ) {
        repository.saveGeneratedLink(fileId, originalLink, directLink);
    }

    public void deleteLink(long id) {
        repository.deleteById(id);
    }

    public void clearAllHistory() {
        repository.clearAllHistory();
    }
}
