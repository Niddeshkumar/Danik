package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferences(private val context: Context) {

    companion object {
        val JWT_TOKEN = stringPreferencesKey("jwt_token")
        val API_URL = stringPreferencesKey("api_url")
        val THEME = stringPreferencesKey("theme")
        val CURRENCY = stringPreferencesKey("currency")
        val LANGUAGE = stringPreferencesKey("language")
        val USERNAME = stringPreferencesKey("username")
        val EMAIL = stringPreferencesKey("email")
        val BUSINESS_NAME = stringPreferencesKey("business_name")
        val PREF_ALERT_LOW_STOCK = booleanPreferencesKey("pref_alert_low_stock")
        val PREF_ALERT_REVENUE_DROP = booleanPreferencesKey("pref_alert_revenue_drop")
        val PREF_ALERT_ORDERS_SPIKE = booleanPreferencesKey("pref_alert_orders_spike")
        val PREF_ALERT_HIGH_VALUE = booleanPreferencesKey("pref_alert_high_value")
    }

    val jwtToken: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[JWT_TOKEN]
    }

    val apiUrl: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[API_URL] ?: "https://api.commerceinsight.ai"
    }

    val theme: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[THEME] ?: "System"
    }

    val currency: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[CURRENCY] ?: "USD"
    }

    val language: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[LANGUAGE] ?: "English"
    }

    val username: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[USERNAME] ?: "demo_user"
    }

    val email: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[EMAIL] ?: "owner@commerceinsight.ai"
    }

    val businessName: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[BUSINESS_NAME] ?: "Apex Retail Inc."
    }

    val alertLowStock: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[PREF_ALERT_LOW_STOCK] ?: true
    }

    val alertRevenueDrop: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[PREF_ALERT_REVENUE_DROP] ?: true
    }

    val alertOrdersSpike: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[PREF_ALERT_ORDERS_SPIKE] ?: true
    }

    val alertHighValueCustomer: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[PREF_ALERT_HIGH_VALUE] ?: true
    }

    suspend fun saveToken(token: String?) {
        context.dataStore.edit { prefs ->
            if (token == null) {
                prefs.remove(JWT_TOKEN)
            } else {
                prefs[JWT_TOKEN] = token
            }
        }
    }

    suspend fun saveApiUrl(url: String) {
        context.dataStore.edit { prefs ->
            prefs[API_URL] = url
        }
    }

    suspend fun saveTheme(themeName: String) {
        context.dataStore.edit { prefs ->
            prefs[THEME] = themeName
        }
    }

    suspend fun saveCurrency(currencyName: String) {
        context.dataStore.edit { prefs ->
            prefs[CURRENCY] = currencyName
        }
    }

    suspend fun saveLanguage(langName: String) {
        context.dataStore.edit { prefs ->
            prefs[LANGUAGE] = langName
        }
    }

    suspend fun saveProfile(user: String, emailVal: String, bizName: String) {
        context.dataStore.edit { prefs ->
            prefs[USERNAME] = user
            prefs[EMAIL] = emailVal
            prefs[BUSINESS_NAME] = bizName
        }
    }

    suspend fun saveAlertSettings(lowStock: Boolean, revenueDrop: Boolean, ordersSpike: Boolean, highValue: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[PREF_ALERT_LOW_STOCK] = lowStock
            prefs[PREF_ALERT_REVENUE_DROP] = revenueDrop
            prefs[PREF_ALERT_ORDERS_SPIKE] = ordersSpike
            prefs[PREF_ALERT_HIGH_VALUE] = highValue
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(JWT_TOKEN)
        }
    }
}
