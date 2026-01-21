package com.jacksonmonteiro.notificationhandler.helpers

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.jacksonmonteiro.notificationhandler.NotificationItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore("notifications")


class DataStoreManager(private val context: Context) {
    companion object {
        private val NOTIFICATIONS = stringPreferencesKey("notifications")
    }

    private val gson = Gson()
    val notificationsFlow: Flow<List<NotificationItem>> =
        context.dataStore.data.map { preferences ->
            val json = preferences[NOTIFICATIONS]
            if (json.isNullOrEmpty()) {
                emptyList()
            } else {
                val type = object : TypeToken<List<NotificationItem>>() {}.type
                gson.fromJson(json, type) ?: emptyList()
            }
        }

    suspend fun saveNotification(newItem: NotificationItem) {
        context.dataStore.edit { preferences ->
            val json = preferences[NOTIFICATIONS]
            val type = object : TypeToken<List<NotificationItem>>() {}.type

            val list = if (json.isNullOrEmpty()) {
                mutableListOf()
            } else {
                gson.fromJson<List<NotificationItem>>(json, type).toMutableList()
            }

            list.add(0, newItem)
            preferences[NOTIFICATIONS] = gson.toJson(list)
        }
    }
}