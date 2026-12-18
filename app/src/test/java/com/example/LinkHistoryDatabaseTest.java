package com.example;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;

import com.example.data.AppDatabase;
import com.example.data.LinkHistoryDao;
import com.example.data.LinkHistoryEntity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {36})
public class LinkHistoryDatabaseTest {

    private AppDatabase database;
    private LinkHistoryDao dao;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase.class)
                .allowMainThreadQueries()
                .build();
        dao = database.linkHistoryDao();
    }

    @After
    public void tearDown() {
        database.close();
    }

    @Test
    public void insertsAndOrdersByNewestFirst() {
        dao.upsert(new LinkHistoryEntity(
                "fileIdOlder12345",
                "https://drive.google.com/file/d/fileIdOlder12345/view",
                "https://drive.google.com/uc?id=fileIdOlder12345&export=download",
                1000L
        ));
        dao.upsert(new LinkHistoryEntity(
                "fileIdNewer67890",
                "https://drive.google.com/file/d/fileIdNewer67890/view",
                "https://drive.google.com/uc?id=fileIdNewer67890&export=download",
                2000L
        ));

        List<LinkHistoryEntity> results = dao.getAllLinksSync();
        assertEquals(2, results.size());
        assertEquals("fileIdNewer67890", results.get(0).fileId);
        assertEquals("fileIdOlder12345", results.get(1).fileId);
    }

    @Test
    public void upsertingSameFileIdDeduplicatesAndUpdatesTimestamp() {
        dao.upsert(new LinkHistoryEntity(
                "1JS0hsrSyeZZf4qBH3efK8oXU5EBthMkj",
                "https://drive.google.com/file/d/1JS0hsrSyeZZf4qBH3efK8oXU5EBthMkj/view",
                "https://drive.google.com/uc?id=1JS0hsrSyeZZf4qBH3efK8oXU5EBthMkj&export=download",
                1000L
        ));
        dao.upsert(new LinkHistoryEntity(
                "1JS0hsrSyeZZf4qBH3efK8oXU5EBthMkj",
                "https://drive.google.com/open?id=1JS0hsrSyeZZf4qBH3efK8oXU5EBthMkj",
                "https://drive.google.com/uc?id=1JS0hsrSyeZZf4qBH3efK8oXU5EBthMkj&export=download",
                5000L
        ));

        List<LinkHistoryEntity> results = dao.getAllLinksSync();
        assertEquals(1, results.size());
        assertEquals(5000L, results.get(0).createdAt);
    }

    @Test
    public void deletesSingleItemAndClearsAll() {
        dao.upsert(new LinkHistoryEntity(
                "fileIdOne123456",
                "https://drive.google.com/file/d/fileIdOne123456/view",
                "https://drive.google.com/uc?id=fileIdOne123456&export=download",
                1000L
        ));
        dao.upsert(new LinkHistoryEntity(
                "fileIdTwo654321",
                "https://drive.google.com/file/d/fileIdTwo654321/view",
                "https://drive.google.com/uc?id=fileIdTwo654321&export=download",
                2000L
        ));

        List<LinkHistoryEntity> initial = dao.getAllLinksSync();
        dao.deleteById(initial.get(0).id);

        List<LinkHistoryEntity> afterSingleDelete = dao.getAllLinksSync();
        assertEquals(1, afterSingleDelete.size());
        assertEquals("fileIdOne123456", afterSingleDelete.get(0).fileId);

        dao.deleteAll();
        assertTrue(dao.getAllLinksSync().isEmpty());
    }
}
