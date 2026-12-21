package com.teamname.handa.data.local

import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * First-run data for the local database: sample evacuation centers, hotlines, alerts and the
 * emergency checklist for Barangay San Isidro. The background refresh worker overwrites the
 * reference data when real remote data is available.
 */
object SeedData {

    const val DEFAULT_BARANGAY = "san_isidro"

    private const val NOW_MS = "(CAST(strftime('%s','now') AS INTEGER) * 1000)"

    fun insertDefaults(db: SupportSQLiteDatabase) {
        insertCenters(db)
        insertHotlines(db)
        insertAlerts(db)
        insertChecklist(db)
    }

    private fun insertCenters(db: SupportSQLiteDatabase) {
        val centers = listOf(
            Triple("ec_1", "San Isidro Covered Court", "Purok 1, Brgy. San Isidro, Batangas City") to Triple(13.7565, 121.0583, 200 to 40),
            Triple("ec_2", "San Isidro Elementary School Gym", "Purok 3, Brgy. San Isidro, Batangas City") to Triple(13.7571, 121.0590, 350 to 350),
            Triple("ec_3", "San Isidro Parish Hall", "Purok 5, Brgy. San Isidro, Batangas City") to Triple(13.7552, 121.0568, 120 to 15)
        )
        val numbers = mapOf("ec_1" to "(043) 123-4567", "ec_2" to "(043) 123-4568", "ec_3" to "(043) 123-4569")
        db.beginTransaction()
        try {
            centers.forEachIndexed { index, (info, coords) ->
                val (id, name, address) = info
                val (lat, lng, occupancy) = coords
                db.execSQL(
                    "INSERT OR IGNORE INTO evacuation_centers " +
                        "(id, barangayId, name, address, latitude, longitude, capacity, currentOccupancy, contactNumber, updatedAt) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, $NOW_MS)",
                    arrayOf(id, DEFAULT_BARANGAY, name, address, lat, lng, occupancy.first, occupancy.second, numbers.getValue(id))
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun insertHotlines(db: SupportSQLiteDatabase) {
        val hotlines = listOf(
            arrayOf<Any>("h_emergency", "National Emergency Hotline", "911", "Emergency"),
            arrayOf<Any>("h_pdrrmo", "Batangas PDRRMO", "(043) 722-2877", "Disaster"),
            arrayOf<Any>("h_cdrrmo", "Batangas City CDRRMO", "(043) 723-1234", "Disaster"),
            arrayOf<Any>("h_phivolcs", "PHIVOLCS Taal Volcano Bulletin", "(02) 8926-1468", "Disaster"),
            arrayOf<Any>("h_redcross", "Philippine Red Cross Batangas", "143", "Medical"),
            arrayOf<Any>("h_bfp", "Bureau of Fire Protection Batangas", "(043) 723-2566", "Fire"),
            arrayOf<Any>("h_barangay", "San Isidro Barangay Hall", "(043) 123-4560", "Barangay")
        )
        db.beginTransaction()
        try {
            hotlines.forEach { row ->
                db.execSQL(
                    "INSERT OR IGNORE INTO hotlines (id, barangayId, label, number, category, updatedAt) " +
                        "VALUES (?, ?, ?, ?, ?, $NOW_MS)",
                    arrayOf(row[0], DEFAULT_BARANGAY, row[1], row[2], row[3])
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun insertAlerts(db: SupportSQLiteDatabase) {
        val alerts = listOf(
            arrayOf<Any>(
                "al_seed_1", "ADVISORY", "Typhoon signal no. 1 raised over Batangas",
                "PAGASA raised Tropical Cyclone Wind Signal No. 1 over Batangas. Expect light to moderate rain and gusts. Secure loose objects and prepare your go-bag.",
                "WARNING", 1, 7200
            ),
            arrayOf<Any>(
                "al_seed_2", "EVACUATION_ORDER", "Pre-emptive evacuation for low-lying puroks",
                "Residents of Puroks 2, 4 and 6 near the river are advised to move to the San Isidro Covered Court now. Bring water, food and medicines.",
                "EVACUATE", 0, 1800
            )
        )
        db.beginTransaction()
        try {
            alerts.forEach { row ->
                val hoursAgo = row[6] as Int
                db.execSQL(
                    "INSERT OR IGNORE INTO alerts (id, barangayId, type, title, message, severity, receivedAt, isRead) " +
                        "VALUES (?, ?, ?, ?, ?, ?, (CAST(strftime('%s','now') AS INTEGER) - ?) * 1000, ?)",
                    arrayOf(row[0], DEFAULT_BARANGAY, row[1], row[2], row[3], row[4], row[5], hoursAgo)
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun insertChecklist(db: SupportSQLiteDatabase) {
        val items = listOf(
            "Go-Bag" to "Drinking water (3 days)",
            "Go-Bag" to "Ready-to-eat food (3 days)",
            "Go-Bag" to "Flashlight and spare batteries",
            "Go-Bag" to "First aid kit and maintenance medicines",
            "Go-Bag" to "Whistle",
            "Go-Bag" to "Power bank and charging cable",
            "Go-Bag" to "IDs and important documents in a waterproof bag",
            "Go-Bag" to "Cash and emergency contact list",
            "Go-Bag" to "Face masks and hygiene kit",
            "Go-Bag" to "Blanket and spare clothes",
            "Home" to "Know the nearest evacuation center",
            "Home" to "Agree on a family meeting point",
            "Home" to "Keep a battery-powered radio",
            "Home" to "Save the barangay hotlines"
        )
        db.beginTransaction()
        try {
            items.forEach { (category, label) ->
                db.execSQL(
                    "INSERT INTO checklist_items (label, category, isChecked) VALUES (?, ?, 0)",
                    arrayOf(label, category)
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}
