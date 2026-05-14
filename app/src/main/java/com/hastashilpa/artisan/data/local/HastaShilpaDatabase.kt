package com.hastashilpa.artisan.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.hastashilpa.artisan.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [DesignEntity::class, BatchEntity::class, ListingEntity::class], version = 1, exportSchema = false)
abstract class HastaShilpaDatabase : RoomDatabase() {
    abstract fun dao(): HastaShilpaDao

    companion object {
        @Volatile
        private var INSTANCE: HastaShilpaDatabase? = null

        fun getDatabase(context: Context): HastaShilpaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HastaShilpaDatabase::class.java,
                    "hastashilpa_database"
                )
                .addCallback(DatabaseCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateDatabase(database.dao())
                }
            }
        }

        suspend fun populateDatabase(dao: HastaShilpaDao) {
            val initialDesigns = listOf(
                DesignEntity(
                    name = "Bamboo Laptop Stand",
                    category = "Furniture",
                    material = "Bamboo",
                    dimensions = "30cm x 25cm x 15cm",
                    steps = "1. Cut 4 bamboo poles to 30cm.\n2. Create joints using notches.\n3. Assemble and sand the edges.",
                    imageRes = R.drawable.bamboo_laptop_stand
                ),
                DesignEntity(
                    name = "Cane Lamp Shade",
                    category = "Decor",
                    material = "Cane",
                    dimensions = "40cm x 40cm x 30cm",
                    steps = "1. Soak cane strips for flexibility.\n2. Weave the circular base.\n3. Build the sides upwards.",
                    imageRes = R.drawable.cane_lamp_shade
                ),
                DesignEntity(
                    name = "Bamboo Bookshelf",
                    category = "Furniture",
                    material = "Bamboo",
                    dimensions = "80cm x 30cm x 120cm",
                    steps = "1. Prepare main structural poles.\n2. Create 3 shelf layers.\n3. Secure with cane bindings.",
                    imageRes = R.drawable.bamboo_bookshelf
                ),
                DesignEntity(
                    name = "Cane Wall Mirror Frame",
                    category = "Decor",
                    material = "Cane",
                    dimensions = "60cm diameter",
                    steps = "1. Create the inner ring for the mirror.\n2. Weave the decorative sunburst pattern.",
                    imageRes = R.drawable.cane_mirror_frame
                ),
                DesignEntity(
                    name = "Bamboo Fruit Basket",
                    category = "Storage",
                    material = "Bamboo",
                    dimensions = "35cm x 35cm x 15cm",
                    steps = "1. Split bamboo into thin strips.\n2. Weave using a hexagonal pattern.",
                    imageRes = R.drawable.bamboo_fruit_basket
                ),
                DesignEntity(
                    name = "Cane Side Table",
                    category = "Furniture",
                    material = "Cane",
                    dimensions = "45cm x 45cm x 50cm",
                    steps = "1. Build the circular top.\n2. Attach 4 sturdy cane legs.\n3. Add a lower shelf for stability.",
                    imageRes = R.drawable.cane_side_table
                )
            )
            dao.insertDesigns(initialDesigns)
        }
    }
}
