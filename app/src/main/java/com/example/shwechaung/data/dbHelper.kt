package com.example.shwechaung.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class dbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ShweChaung.db"
        private const val DATABASE_VERSION = 1
        const val TABLE_NAME = "LatexRecords"
        const val COL_ID = "id"
        const val COL_SUPPLIER = "supplierName"
        const val COL_DATE = "date"
        const val COL_LATEX_WEIGHT = "ttlLatexWeight"
        const val COL_DRC_PERCENT = "drcPercent"
        const val COL_DRY_WEIGHT = "ttlDryLatexWeight"
        const val COL_PRICE = "tdyPrice"
        const val COL_TOTAL_PAY = "ttlPay"

        const val TABLE_USER = "User"
        const val COL_USER_ID = "userId"
        const val COL_USERNAME = "username"
        const val COL_PASSWORD = "password" // New Column
        const val COL_ROLE = "role"


    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTableQuery = ("CREATE TABLE " + TABLE_NAME + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_SUPPLIER + " TEXT, "
                + COL_DATE + " TEXT, "
                + COL_LATEX_WEIGHT + " REAL, "
                + COL_DRC_PERCENT + " REAL, "
                + COL_DRY_WEIGHT + " REAL, "
                + COL_PRICE + " REAL, "
                + COL_TOTAL_PAY + " REAL)")

        db?.execSQL(createTableQuery)

        val createUserTable = ("CREATE TABLE " + TABLE_USER + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USERNAME + " TEXT, "
                + COL_PASSWORD + " TEXT, "
                + COL_ROLE + " TEXT)")
        db?.execSQL(createUserTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_USER")
        onCreate(db)
    }

    fun insertRecord(
        supplier: String,
        date: String,
        latexWeight: Double,
        drc: Double,
        dryWeight: Double,
        price: Double,
        totalPay: Double
    ): Boolean {
        val db = this.writableDatabase
        val values = ContentValues()

        values.put(COL_SUPPLIER, supplier)
        values.put(COL_DATE, date)
        values.put(COL_LATEX_WEIGHT, latexWeight)
        values.put(COL_DRC_PERCENT, drc)
        values.put(COL_DRY_WEIGHT, dryWeight)
        values.put(COL_PRICE, price)
        values.put(COL_TOTAL_PAY, totalPay)

        val result = db.insert(TABLE_NAME, null, values)
        db.close()
        return result != -1L
    }

    fun getAllLatexRecords(): ArrayList<LatexRecord> {
        val recordList = ArrayList<LatexRecord>()
        val db = this.readableDatabase

        val selectQuery = "SELECT * FROM $TABLE_NAME ORDER BY $COL_ID DESC"
        val cursor = db.rawQuery(selectQuery, null)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID))
                val supplier = cursor.getString(cursor.getColumnIndexOrThrow(COL_SUPPLIER))
                val date = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE))
                val latexWeight = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LATEX_WEIGHT))
                val drc = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_DRC_PERCENT))
                val dryWeight = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_DRY_WEIGHT))
                val price = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PRICE))
                val totalPay = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TOTAL_PAY))

                // 2. Map to your Data Class
                val record = LatexRecord(
                    id = id,
                    supplierName = supplier,
                    date = date,
                    totalLatexWeight = latexWeight,
                    drcPercentage = drc,
                    totalDryLatexWeight = dryWeight,
                    todayPrice = price,
                    totalPay = totalPay
                )

                recordList.add(record)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()

        return recordList
    }
    fun checkAndCreateDefaultUser(): Boolean {
        val db = this.readableDatabase
        val countQuery = "SELECT count(*) FROM $TABLE_USER"
        val cursor = db.rawQuery(countQuery, null)

        cursor.moveToFirst()
        val count = cursor.getInt(0)
        cursor.close()

        if (count == 0) {
            val writeDb = this.writableDatabase
            val values = ContentValues()

            values.put(COL_USERNAME, "Admin")
            values.put(COL_PASSWORD, "123456")
            values.put(COL_ROLE, "Admin")

            writeDb.insert(TABLE_USER, null, values)
            writeDb.close()
            return true
        }
        return false
    }

    fun addUser(user: User): Boolean {
        val db = this.writableDatabase
        val values = ContentValues()

        values.put(COL_USERNAME, user.username)
        values.put(COL_PASSWORD, user.password)
        values.put(COL_ROLE, user.role)

        val result = db.insert(TABLE_USER, null, values)
        db.close()

        return result != -1L
    }

    fun getAllUsers(): ArrayList<User> {
        val userList = ArrayList<User>()
        val db = this.readableDatabase
        val selectQuery = "SELECT * FROM $TABLE_USER"
        val cursor = db.rawQuery(selectQuery, null)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(COL_USERNAME))
                val pass = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASSWORD))
                val role = cursor.getString(cursor.getColumnIndexOrThrow(COL_ROLE))

                val user = User(id, name, pass, role)
                userList.add(user)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return userList
    }
    fun deleteUser(userId: Int): Boolean {
        val db = this.writableDatabase
        val result = db.delete(TABLE_USER, "$COL_USER_ID=?", arrayOf(userId.toString()))
        db.close()
        return result > 0
    }

    fun updateUser(user: User): Boolean {
        val db = this.writableDatabase
        val values = ContentValues()

        values.put(COL_USERNAME, user.username)
        values.put(COL_PASSWORD, user.password)
        values.put(COL_ROLE, user.role)

        val result = db.update(TABLE_USER, values, "$COL_USER_ID=?", arrayOf(user.id.toString()))
        db.close()

        return result > 0
    }

    fun authenticateUser(username: String, pass: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_USER WHERE $COL_USERNAME=? AND $COL_PASSWORD=?",
            arrayOf(username, pass)
        )

        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun getUserRole(username: String): String {
        val db = this.readableDatabase
        var role = "Staff"

        val cursor = db.rawQuery(
            "SELECT $COL_ROLE FROM $TABLE_USER WHERE $COL_USERNAME=?",
            arrayOf(username)
        )

        if (cursor.moveToFirst()) {
            role = cursor.getString(0)
        }
        cursor.close()
        return role
    }

    fun getDashboardTotals(): Triple<Double, Double, Double> {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT SUM($COL_LATEX_WEIGHT), SUM($COL_DRY_WEIGHT), SUM($COL_TOTAL_PAY) FROM $TABLE_NAME",
            null
        )

        var totalWet = 0.0
        var totalDry = 0.0
        var totalPay = 0.0

        if (cursor.moveToFirst()) {
            totalWet = cursor.getDouble(0)
            totalDry = cursor.getDouble(1)
            totalPay = cursor.getDouble(2)
        }
        cursor.close()
        db.close()
        return Triple(totalWet, totalDry, totalPay)
    }

    fun getRecentRecords(): ArrayList<LatexRecord> {
        val list = ArrayList<LatexRecord>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME ORDER BY $COL_ID DESC LIMIT 50", null)

        if (cursor.moveToFirst()) {
            do {
                // ... (Copy the mapping logic from your getAllLatexRecords function here) ...
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID))
                val supplier = cursor.getString(cursor.getColumnIndexOrThrow(COL_SUPPLIER))
                val date = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE))
                val wet = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LATEX_WEIGHT))
                val drc = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_DRC_PERCENT))
                val dry = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_DRY_WEIGHT))
                val price = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PRICE))
                val pay = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TOTAL_PAY))

                list.add(LatexRecord(id, supplier, date, wet, drc, dry, price, pay))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    fun getDailyChartData(): Map<String, Float> {
        val db = this.readableDatabase
        val data = LinkedHashMap<String, Float>()
        val query = "SELECT $COL_DATE, SUM($COL_LATEX_WEIGHT) FROM $TABLE_NAME GROUP BY $COL_DATE ORDER BY $COL_DATE ASC LIMIT 7"
        val cursor = db.rawQuery(query, null)
        if (cursor.moveToFirst()) {
            do {
                val date = cursor.getString(0)
                val weight = cursor.getFloat(1)
                val shortDate = if (date.length >= 10) date.substring(5) else date
                data[shortDate] = weight
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return data
    }

    fun getMonthlyChartData(): Map<String, Float> {
        val db = this.readableDatabase
        val data = LinkedHashMap<String, Float>()
        val query = "SELECT substr($COL_DATE, 1, 7) as month, SUM($COL_LATEX_WEIGHT) FROM $TABLE_NAME GROUP BY month ORDER BY month ASC LIMIT 12"
        val cursor = db.rawQuery(query, null)
        if (cursor.moveToFirst()) {
            do {
                val month = cursor.getString(0)
                val weight = cursor.getFloat(1)
                data[month] = weight
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return data
    }




}