package com.example.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

/**
 * Data Access Object for saved Google Drive direct download link history.
 */
@Dao
public interface LinkHistoryDao {

    @Query("SELECT * FROM link_history ORDER BY created_at DESC LIMIT 50")
    LiveData<List<LinkHistoryEntity>> getRecentLinks();

    @Query("SELECT * FROM link_history ORDER BY created_at DESC")
    List<LinkHistoryEntity> getAllLinksSync();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(LinkHistoryEntity entry);

    @Query("DELETE FROM link_history WHERE id = :id")
    void deleteById(long id);

    @Query("DELETE FROM link_history")
    void deleteAll();
}
