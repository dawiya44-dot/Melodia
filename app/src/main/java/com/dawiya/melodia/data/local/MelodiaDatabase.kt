package com.dawiya.melodia.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.dawiya.melodia.data.local.dao.FavoriteDao
import com.dawiya.melodia.data.local.dao.PlaylistDao
import com.dawiya.melodia.data.local.dao.PlaylistSongDao
import com.dawiya.melodia.data.local.entity.FavoriteEntity
import com.dawiya.melodia.data.local.entity.PlaylistEntity
import com.dawiya.melodia.data.local.entity.PlaylistSongEntity

@Database(
    entities = [FavoriteEntity::class, PlaylistEntity::class, PlaylistSongEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MelodiaDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun playlistSongDao(): PlaylistSongDao

    companion object {
        @Volatile private var INSTANCE: MelodiaDatabase? = null

        fun getInstance(context: Context): MelodiaDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    MelodiaDatabase::class.java,
                    "melodia_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
