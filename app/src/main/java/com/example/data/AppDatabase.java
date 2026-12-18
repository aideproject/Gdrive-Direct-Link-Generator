package com.example.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Local Room database storing recently generated Google Drive direct download links.
 */
@Database(entities = {LinkHistoryEntity.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "drive_direct_history.db";
    private static volatile AppDatabase instance;

    private static final ExecutorService DATABASE_WRITE_EXECUTOR =
            Executors.newSingleThreadExecutor();

    public abstract LinkHistoryDao linkHistoryDao();

    @NonNull
    public static AppDatabase getInstance(@NonNull Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            DATABASE_NAME
                    ).build();
                }
            }
        }
        return instance;
    }

    @NonNull
    public static ExecutorService getWriteExecutor() {
        return DATABASE_WRITE_EXECUTOR;
    }
}
