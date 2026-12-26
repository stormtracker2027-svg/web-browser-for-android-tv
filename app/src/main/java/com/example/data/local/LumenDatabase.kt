package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [BookmarkEntity::class, HistoryEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class LumenDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun historyDao(): HistoryDao

    companion object {
        @Volatile
        private var INSTANCE: LumenDatabase? = null

        val DefaultBookmarks: List<BookmarkEntity> = listOf(
            BookmarkEntity(title = "YouTube", url = "https://www.youtube.com", category = "Entertainment", accentHex = 0xFFEF4444, sortOrder = 0),
            BookmarkEntity(title = "Wikipedia", url = "https://www.wikipedia.org", category = "Knowledge", accentHex = 0xFF94A3B8, sortOrder = 1),
            BookmarkEntity(title = "BBC News", url = "https://www.bbc.com/news", category = "News", accentHex = 0xFFF59E0B, sortOrder = 2),
            BookmarkEntity(title = "Reddit", url = "https://www.reddit.com", category = "Community", accentHex = 0xFFF97316, sortOrder = 3),
            BookmarkEntity(title = "NASA", url = "https://www.nasa.gov", category = "Explore", accentHex = 0xFF38BDF8, sortOrder = 4),
            BookmarkEntity(title = "GitHub", url = "https://github.com", category = "Tech", accentHex = 0xFF818CF8, sortOrder = 5),
            BookmarkEntity(title = "ESPN", url = "https://www.espn.com", category = "Sports", accentHex = 0xFF22C55E, sortOrder = 6),
            BookmarkEntity(title = "The Verge", url = "https://www.theverge.com", category = "Tech", accentHex = 0xFFE879F9, sortOrder = 7),
        )

        fun getInstance(context: Context): LumenDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LumenDatabase::class.java,
                    "lumen_tv_browser.db",
                )
                    .addCallback(
                        object : Callback() {
                            override fun onCreate(db: SupportSQLiteDatabase) {
                                super.onCreate(db)
                                CoroutineScope(Dispatchers.IO).launch {
                                    getInstance(context).bookmarkDao().insertAllIgnore(DefaultBookmarks)
                                }
                            }
                        },
                    )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
