package com.example.util

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore

object FirestoreProvider {
    private const val TAG = "FirestoreProvider"

    @Volatile
    private var instance: FirebaseFirestore? = null

    fun get(context: Context): FirebaseFirestore {
        return instance ?: synchronized(this) {
            instance ?: run {
                val appContext = context.applicationContext
                val app = try {
                    FirebaseApp.getInstance()
                } catch (e: Exception) {
                    Log.w(TAG, "FirebaseApp not initialized, initializing with applicationContext: ${e.message}")
                    FirebaseApp.initializeApp(appContext) ?: throw e
                }

                val dbId = try {
                    val resId = appContext.resources.getIdentifier("firestore_database_id", "string", appContext.packageName)
                    if (resId != 0) appContext.getString(resId) else ""
                } catch (e: Exception) {
                    Log.w(TAG, "Could not read firestore_database_id from resources: ${e.message}")
                    ""
                }

                val firestore = if (dbId.isNotBlank() && dbId != "(default)") {
                    try {
                        FirebaseFirestore.getInstance(app, dbId)
                    } catch (e: Exception) {
                        FirebaseFirestore.getInstance(app)
                    }
                } else {
                    FirebaseFirestore.getInstance(app)
                }

                firestore.also { instance = it }
            }
        }
    }
}
