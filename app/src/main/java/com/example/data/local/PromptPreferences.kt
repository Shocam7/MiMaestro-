package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.ai.PromptConfig
import com.example.data.ai.PromptSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.promptDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mi_maestro_prompt_prefs"
)

class PromptPreferences(private val context: Context) {

    private object Keys {
        val SYSTEM_INSTRUCTION = stringPreferencesKey("system_instruction")
        val PROMPT_TEMPLATE = stringPreferencesKey("prompt_template")
    }

    val promptSettings: Flow<PromptSettings> = context.promptDataStore.data
        .catch { e ->
            if (e is IOException) {
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { prefs ->
            PromptSettings(
                systemInstruction = prefs[Keys.SYSTEM_INSTRUCTION]
                    ?: PromptConfig.DEFAULT_SYSTEM_INSTRUCTION,
                promptTemplate = prefs[Keys.PROMPT_TEMPLATE]
                    ?: PromptConfig.DEFAULT_PROMPT_TEMPLATE
            )
        }

    suspend fun getCurrent(): PromptSettings = promptSettings.first()

    suspend fun save(settings: PromptSettings) {
        context.promptDataStore.edit { prefs ->
            prefs[Keys.SYSTEM_INSTRUCTION] = settings.systemInstruction
            prefs[Keys.PROMPT_TEMPLATE] = settings.promptTemplate
        }
    }

    suspend fun resetToDefaults() {
        context.promptDataStore.edit { prefs ->
            prefs.remove(Keys.SYSTEM_INSTRUCTION)
            prefs.remove(Keys.PROMPT_TEMPLATE)
        }
    }
}
