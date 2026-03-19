package com.adriwebicu.deliverygirls.core.utils

import android.util.Log

object DatabaseLogger {
    private const val TAG = "RoomDatabase"

    fun logInsert(entityName: String, count: Int) {
        Log.d(TAG, "💾 Insertados $count registro(s) en $entityName")
    }

    fun logDelete(entityName: String) {
        Log.d(TAG, "🗑️ Eliminados todos los registros de $entityName")
    }

    fun logQuery(entityName: String, count: Int) {
        Log.d(TAG, "📖 Consultados $count registro(s) de $entityName")
    }
}