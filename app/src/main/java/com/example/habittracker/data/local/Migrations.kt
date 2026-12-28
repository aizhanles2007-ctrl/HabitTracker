package com.example.habittracker.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** 2-нұсқа: әдетке түс пен белгіше қосылды. Бұрынғы әдеттер мен тарих сақталады. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE habits ADD COLUMN color TEXT NOT NULL DEFAULT 'BLUE'")
        db.execSQL("ALTER TABLE habits ADD COLUMN icon TEXT NOT NULL DEFAULT 'BOOK'")
        // Ескі әдеттердің бәрі бір түсті болып қалмауы үшін түстерді кезекпен береміз.
        db.execSQL(
            """
            UPDATE habits SET color = CASE id % 6
                WHEN 1 THEN 'BLUE'
                WHEN 2 THEN 'TEAL'
                WHEN 3 THEN 'CORAL'
                WHEN 4 THEN 'PLUM'
                WHEN 5 THEN 'GOLD'
                ELSE 'GREEN'
            END
            """.trimIndent()
        )
    }
}

/**
 * 3-нұсқа: өлшенетін мақсат, күндік жазба, еске салу уақыты, таңдаулы цитаталар және фокус.
 * Бұрынғы белгілер 1/1 болып қалады, яғни орындалған күндер мен сериялар өзгермейді.
 */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE habits ADD COLUMN goal INTEGER NOT NULL DEFAULT 1")
        db.execSQL("ALTER TABLE habits ADD COLUMN unit TEXT NOT NULL DEFAULT 'TIMES'")
        db.execSQL("ALTER TABLE habits ADD COLUMN step INTEGER NOT NULL DEFAULT 1")
        db.execSQL("ALTER TABLE habits ADD COLUMN reminderTime TEXT")
        db.execSQL("ALTER TABLE completions ADD COLUMN amount INTEGER NOT NULL DEFAULT 1")
        db.execSQL("ALTER TABLE completions ADD COLUMN goal INTEGER NOT NULL DEFAULT 1")
        db.execSQL("ALTER TABLE completions ADD COLUMN note TEXT NOT NULL DEFAULT ''")
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS favorite_quotes (
                text TEXT NOT NULL,
                author TEXT NOT NULL,
                savedAt INTEGER NOT NULL,
                PRIMARY KEY(text)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS focus_sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                date TEXT NOT NULL,
                minutes INTEGER NOT NULL,
                memo TEXT NOT NULL,
                habitName TEXT
            )
            """.trimIndent()
        )
    }
}
