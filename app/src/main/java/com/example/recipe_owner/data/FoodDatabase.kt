package com.example.recipe_owner.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [FoodEntity::class, FoodImageEntity::class, CategoryEntity::class],
    version = 8
)
abstract class FoodDatabase : RoomDatabase() {

    abstract fun foodDao(): FoodDao
    abstract fun foodImageDao(): FoodImageDao
    abstract fun categoryDao(): CategoryDao

    companion object {

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE food_table ADD COLUMN imageUri TEXT DEFAULT NULL")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS food_image_table (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, foodId INTEGER NOT NULL, imagePath TEXT NOT NULL, FOREIGN KEY (foodId) REFERENCES food_table(id) ON DELETE CASCADE)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_food_image_table_foodId ON food_image_table(foodId)")

                db.execSQL("INSERT INTO food_image_table (foodId, imagePath) SELECT id, imageUri FROM food_table WHERE imageUri IS NOT NULL")

                db.execSQL("CREATE TABLE IF NOT EXISTS food_table_new (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, calories INTEGER, timestamp INTEGER NOT NULL DEFAULT 0)")
                db.execSQL("INSERT INTO food_table_new (id, name, calories) SELECT id, name, calories FROM food_table")
                db.execSQL("DROP TABLE food_table")
                db.execSQL("ALTER TABLE food_table_new RENAME TO food_table")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE food_table ADD COLUMN description TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE food_table ADD COLUMN dataValue TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE food_table ADD COLUMN category TEXT NOT NULL DEFAULT 'FOOD'")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS category_table (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, colorHex TEXT NOT NULL, emoji TEXT NOT NULL)")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE category_table ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE category_table ADD COLUMN sortOrder INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP INDEX IF EXISTS index_category_table_key")
                db.execSQL("CREATE TABLE IF NOT EXISTS category_table_v6 (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, key TEXT NOT NULL, name TEXT NOT NULL, colorHex TEXT NOT NULL, emoji TEXT NOT NULL)")
                val cursor = db.query("PRAGMA table_info(category_table)")
                var hasKeyCol = false
                while (cursor.moveToNext()) {
                    if (cursor.getString(1) == "key") { hasKeyCol = true; break }
                }
                cursor.close()
                if (hasKeyCol) {
                    db.execSQL("INSERT INTO category_table_v6 (id, key, name, colorHex, emoji) SELECT id, key, name, colorHex, emoji FROM category_table")
                } else {
                    db.execSQL("INSERT INTO category_table_v6 (id, key, name, colorHex, emoji) SELECT id, name, name, colorHex, emoji FROM category_table")
                }
                db.execSQL("DROP TABLE category_table")
                db.execSQL("ALTER TABLE category_table_v6 RENAME TO category_table")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_category_table_key ON category_table(key)")
            }
        }

        @Volatile
        private var INSTANCE: FoodDatabase? = null

        fun getDatabase(context: Context): FoodDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FoodDatabase::class.java,
                    "food_database"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance

                instance
            }
        }
    }
}
