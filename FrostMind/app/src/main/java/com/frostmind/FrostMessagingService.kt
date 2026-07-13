package com.frostmind

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessagingService

class FrostMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "New token received: $token")
        saveTokenToDatabase(token)
    }

    private fun saveTokenToDatabase(token: String) {
        val auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val database = FirebaseDatabase.getInstance("https://frostmind-73e70-default-rtdb.europe-west1.firebasedatabase.app/").reference
            database.child("users").child(currentUser.uid).child("fcmToken").setValue(token)
                .addOnSuccessListener {
                    Log.d("FCM", "Token saved successfully")
                }
                .addOnFailureListener { e ->
                    Log.e("FCM", "Failed to save token", e)
                }
        }
    }
}
