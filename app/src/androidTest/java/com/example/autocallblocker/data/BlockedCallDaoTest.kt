package com.example.autocallblocker.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.autocallblocker.data.database.AppDatabase
import com.example.autocallblocker.data.database.BlockedCallEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BlockedCallDaoTest {

    private lateinit var db: AppDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun insertAndReadNewestFirst() = runBlocking {
        val dao = db.blockedCallDao()
        dao.insert(BlockedCallEntity(phoneNumber = "0296111", normalizedNumber = "0296111", timestamp = 1000, matchedPrefix = "0296", createdAt = 1000))
        dao.insert(BlockedCallEntity(phoneNumber = "0297222", normalizedNumber = "0297222", timestamp = 2000, matchedPrefix = "0297", createdAt = 2000))

        val items = dao.observeLatest(100).first()
        assertEquals(2, items.size)
        assertEquals("0297222", items[0].phoneNumber)
        assertEquals("0297", items[0].matchedPrefix)
        assertEquals("0296111", items[1].phoneNumber)
    }

    @Test
    fun clearAllRemovesRecords() = runBlocking {
        val dao = db.blockedCallDao()
        dao.insert(BlockedCallEntity(phoneNumber = "0296111", normalizedNumber = "0296111", timestamp = 1000, matchedPrefix = "0296", createdAt = 1000))
        dao.clearAll()
        val items = dao.observeLatest(100).first()
        assertTrue(items.isEmpty())
    }

    @Test
    fun countRecentForNumber() = runBlocking {
        val dao = db.blockedCallDao()
        dao.insert(BlockedCallEntity(phoneNumber = "0296111", normalizedNumber = "0296111", timestamp = 5000, matchedPrefix = "0296", createdAt = 5000))
        val count = dao.countRecentForNumber("0296111", 4000)
        assertEquals(1, count)
        val none = dao.countRecentForNumber("0296111", 6000)
        assertEquals(0, none)
    }
}
