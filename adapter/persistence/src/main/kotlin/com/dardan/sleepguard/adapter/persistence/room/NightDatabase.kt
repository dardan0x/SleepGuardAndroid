package com.dardan.sleepguard.adapter.persistence.room

import androidx.room3.Database
import androidx.room3.RoomDatabase

/**
 * The app's database. Version 1; each later version gets a migration and a
 * migration test against the exported schema in `schemas/` (data-layer.md).
 */
@Database(entities = [NightEntity::class, NightEventEntity::class], version = 1, exportSchema = true)
internal abstract class NightDatabase : RoomDatabase() {
    abstract fun nightDao(): NightDao
}
