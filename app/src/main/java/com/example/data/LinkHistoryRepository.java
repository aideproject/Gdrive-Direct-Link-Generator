package com.example.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;

/**
 * Repository abstracting Room database access for generated link history.
 * All write operations run off the main thread on the database write executor.
 */
public class LinkHistoryRepository {

    private final LinkHistoryDao linkHistoryDao;
    private final ExecutorService writeExecutor;
    private final LiveData<List<LinkHistoryEntity>> recentLinks;

    public LinkHistoryRepository(@NonNull Context context) {
        this(
                AppDatabase.getInstance(context).linkHistoryDao(),
                AppDatabase.getWriteExecutor()
        );
    }

    public LinkHistoryRepository(
            @NonNull LinkHistoryDao linkHistoryDao,
            @NonNull ExecutorService writeExecutor
    ) {
        this.linkHistoryDao = linkHistoryDao;
        this.writeExecutor = writeExecutor;
        this.recentLinks = linkHistoryDao.getRecentLinks();
    }

    @NonNull
    public LiveData<List<LinkHistoryEntity>> getRecentLinks() {
        return recentLinks;
    }

    public void saveGeneratedLink(
            @NonNull String fileId,
            @NonNull String originalLink,
            @NonNull String directLink
    ) {
        LinkHistoryEntity entity = new LinkHistoryEntity(
                fileId,
                originalLink.trim(),
                directLink,
                System.currentTimeMillis()
        );
        writeExecutor.execute(() -> linkHistoryDao.upsert(entity));
    }

    public void deleteById(long id) {
        writeExecutor.execute(() -> linkHistoryDao.deleteById(id));
    }

    public void clearAllHistory() {
        writeExecutor.execute(linkHistoryDao::deleteAll);
    }
}
