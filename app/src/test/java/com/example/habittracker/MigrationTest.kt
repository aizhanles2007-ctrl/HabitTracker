package com.example.habittracker

import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.habittracker.data.local.AppDatabase
import com.example.habittracker.data.local.CompletionEntity
import com.example.habittracker.data.local.MIGRATION_1_2
import com.example.habittracker.data.local.MIGRATION_2_3
import com.example.habittracker.domain.HabitColor
import com.example.habittracker.domain.HabitIcon
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 1-нұсқадағы базаны SQL-мен құрып, жаңа нұсқамен ашамыз. Схеманы Room өзі салыстырады. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class MigrationTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun `version 1 data survives the update`() = runBlocking {
        createVersion1()
        val database = Room.databaseBuilder(context, AppDatabase::class.java, FILE)
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()

        val habits = database.habitDao().observeHabits().first()
        assertEquals(listOf("Reading", "Sport"), habits.map { it.name })
        assertEquals(listOf(HabitColor.BLUE, HabitColor.TEAL), habits.map { it.color })
        assertEquals(HabitIcon.BOOK, habits.first().icon)
        // Ескі белгі 1/1 болып, яғни орындалған күйінде қалады.
        assertEquals(
            CompletionEntity(1, "2027-03-01", amount = 1, goal = 1),
            database.habitDao().observeCompletions().first().single()
        )
        assertEquals(listOf("Sport"), database.habitDao().getRemainingNames("2027-03-01"))
        assertEquals("Quote", database.quoteDao().observeLatest().first()?.text)
        database.close()
    }

    // SQL мәтіні schemas/…/1.json файлынан алынған.
    private fun createVersion1() {
        val path = context.getDatabasePath(FILE).apply { parentFile?.mkdirs() }
        SQLiteDatabase.openOrCreateDatabase(path, null).use { db ->
            db.execSQL(
                "CREATE TABLE habits (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "name TEXT NOT NULL, description TEXT NOT NULL, createdDate TEXT NOT NULL)"
            )
            db.execSQL(
                "CREATE TABLE completions (habitId INTEGER NOT NULL, date TEXT NOT NULL, " +
                    "PRIMARY KEY(habitId, date), FOREIGN KEY(habitId) REFERENCES habits(id) " +
                    "ON UPDATE NO ACTION ON DELETE CASCADE )"
            )
            db.execSQL(
                "CREATE TABLE daily_quotes (date TEXT NOT NULL, text TEXT NOT NULL, " +
                    "author TEXT NOT NULL, PRIMARY KEY(date))"
            )
            db.execSQL("INSERT INTO habits VALUES (1, 'Reading', '', '2027-02-01')")
            db.execSQL("INSERT INTO habits VALUES (2, 'Sport', '', '2027-02-01')")
            db.execSQL("INSERT INTO completions VALUES (1, '2027-03-01')")
            db.execSQL("INSERT INTO daily_quotes VALUES ('2027-03-01', 'Quote', 'Author')")
            db.version = 1
        }
    }

    private companion object {
        const val FILE = "migration-test.db"
    }
}
