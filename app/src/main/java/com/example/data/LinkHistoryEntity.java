package com.example.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Room entity storing a recently generated Google Drive direct download link.
 * Enforces a unique index on {@code file_id} so re-generating a link for the same file
 * refreshes its timestamp instead of creating duplicate entries.
 */
@Entity(
        tableName = "link_history",
        indices = {@Index(value = {"file_id"}, unique = true)}
)
public class LinkHistoryEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    @ColumnInfo(name = "file_id")
    public String fileId;

    @NonNull
    @ColumnInfo(name = "original_link")
    public String originalLink;

    @NonNull
    @ColumnInfo(name = "direct_link")
    public String directLink;

    @ColumnInfo(name = "created_at")
    public long createdAt;

    public LinkHistoryEntity(
            @NonNull String fileId,
            @NonNull String originalLink,
            @NonNull String directLink,
            long createdAt
    ) {
        this.fileId = fileId;
        this.originalLink = originalLink;
        this.directLink = directLink;
        this.createdAt = createdAt;
    }
}
