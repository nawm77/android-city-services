package ru.course.cityservices.storage

import android.content.Context
import ru.course.cityservices.domain.Session
import ru.course.cityservices.domain.SessionStorePort
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.sessionStore by preferencesDataStore(name = "session")



class SessionStore(private val context: Context) : SessionStorePort {

    override suspend fun save(session: Session) {
        val (username,userId,displayName)=session
        context.sessionStore.edit { prefs ->
            prefs[USER_ID] = userId
            prefs[USERNAME] = username
            prefs[DISPLAY_NAME] = displayName
        }
    }

    override suspend fun load(): Session? {
        val prefs = context.sessionStore.data.first()
        val id = prefs[USER_ID] ?: return null
        val name = prefs[USERNAME] ?: return null

        return Session(username = name, userId = id, displayName = prefs[DISPLAY_NAME] ?: name)
    }

    override suspend fun clear() {
        context.sessionStore.edit(transform = MutablePreferences::clear)
    }

    private companion object {

        val USER_ID = longPreferencesKey(name = "user_id")

        val USERNAME = stringPreferencesKey(name = "username")

        val DISPLAY_NAME = stringPreferencesKey(name = "display_name")
    }
}
