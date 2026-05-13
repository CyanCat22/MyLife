package com.example.recipe_owner.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [FoodEntity::class, FoodImageEntity::class],
    version = 4
)
abstract class FoodDatabase : RoomDatabase() {

    abstract fun foodDao(): FoodDao
    abstract fun foodImageDao(): FoodImageDao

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

        @Volatile
        private var INSTANCE: FoodDatabase? = null

        fun getDatabase(context: Context): FoodDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FoodDatabase::class.java,
                    "food_database"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()

                INSTANCE = instance

                instance
            }
        }
    }
}
