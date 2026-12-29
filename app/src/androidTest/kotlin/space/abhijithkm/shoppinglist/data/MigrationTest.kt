package space.abhijithkm.shoppinglist.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

/** The database that version 1.0.0 left on a phone must survive the update. */
@RunWith(AndroidJUnit4::class)
class MigrationTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val name = "migration-test.db"

    @After
    fun tearDown() {
        context.deleteDatabase(name)
    }

    @Test
    fun aVersion1DatabaseKeepsItsListsWithPriorityOff() = runBlocking {
        context.deleteDatabase(name)
        context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { db ->
            // The statements of schemas/.../1.json.
            db.execSQL(
                "CREATE TABLE shopping_lists (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "name TEXT NOT NULL, createdAt INTEGER NOT NULL)",
            )
            db.execSQL(
                "CREATE TABLE categories (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "name TEXT NOT NULL COLLATE NOCASE, sortOrder INTEGER NOT NULL, isFallback INTEGER NOT NULL)",
            )
            db.execSQL("CREATE UNIQUE INDEX index_categories_name ON categories (name)")
            db.execSQL(
                "CREATE TABLE items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, listId INTEGER NOT NULL, " +
                    "categoryId INTEGER NOT NULL, name TEXT NOT NULL, quantity TEXT NOT NULL, " +
                    "checked INTEGER NOT NULL, createdAt INTEGER NOT NULL, " +
                    "FOREIGN KEY(listId) REFERENCES shopping_lists(id) ON UPDATE NO ACTION ON DELETE CASCADE , " +
                    "FOREIGN KEY(categoryId) REFERENCES categories(id) ON UPDATE NO ACTION ON DELETE RESTRICT )",
            )
            db.execSQL("CREATE INDEX index_items_listId ON items (listId)")
            db.execSQL("CREATE INDEX index_items_categoryId ON items (categoryId)")
            db.execSQL("INSERT INTO shopping_lists VALUES (7, 'Weekly', 1000)")
            db.execSQL("INSERT INTO categories VALUES (1, 'Other', 1000000, 1)")
            db.execSQL("INSERT INTO items VALUES (1, 7, 1, 'Milk', '', 0, 1001)")
            db.version = 1
        }

        val migrated = Room.databaseBuilder(context, AppDatabase::class.java, name).build()
        try {
            val list = migrated.dao().getList(7)!!
            assertEquals("Weekly", list.name)
            assertFalse(list.priority)
            assertEquals("Milk", migrated.dao().getItems(7).single().name)
        } finally {
            migrated.close()
        }
    }
}
