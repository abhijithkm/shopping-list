package space.abhijithkm.shoppinglist.data

import android.content.Context
import androidx.annotation.StringRes
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import space.abhijithkm.shoppinglist.R

@Database(
    entities = [ShoppingList::class, Category::class, Item::class],
    version = 2,
    // 2 added shopping_lists.priority. It has a default, so Room writes the migration itself.
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): ShoppingDao

    companion object {
        private const val FILE_NAME = "shoppinglist.db"

        fun create(context: Context): AppDatabase =
            build(Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, FILE_NAME), context)

        /** For tests: the same schema and the same default categories, kept in memory only. */
        fun inMemory(context: Context): AppDatabase =
            build(Room.inMemoryDatabaseBuilder(context.applicationContext, AppDatabase::class.java), context)

        private fun build(builder: Builder<AppDatabase>, context: Context): AppDatabase =
            builder.addCallback(SeedCategories(context.applicationContext)).build()
    }
}

/** Fills the categories table once, when the database file is first created. */
private class SeedCategories(private val context: Context) : RoomDatabase.Callback() {

    @StringRes
    private val defaults = listOf(
        R.string.cat_fruit_veg,
        R.string.cat_dairy,
        R.string.cat_meat,
        R.string.cat_bakery,
        R.string.cat_pantry,
        R.string.cat_frozen,
        R.string.cat_drinks,
        R.string.cat_snacks,
        R.string.cat_household,
        R.string.cat_personal,
    )

    override fun onCreate(db: SupportSQLiteDatabase) {
        defaults.forEachIndexed { index, nameRes ->
            db.execSQL(
                "INSERT INTO categories (name, sortOrder, isFallback) VALUES (?, ?, 0)",
                arrayOf<Any>(context.getString(nameRes), index),
            )
        }
        db.execSQL(
            "INSERT INTO categories (name, sortOrder, isFallback) VALUES (?, ?, 1)",
            arrayOf<Any>(context.getString(R.string.cat_other), FALLBACK_SORT_ORDER),
        )
    }
}
