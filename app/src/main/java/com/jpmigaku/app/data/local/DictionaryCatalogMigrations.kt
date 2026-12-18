package com.jpmigaku.app.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DictionaryCatalogMigrations {
    val MIGRATION_1_2: Migration = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE dictionary_vocabulary ADD COLUMN writtenForms TEXT NOT NULL DEFAULT ''"
            )
        }
    }
}
