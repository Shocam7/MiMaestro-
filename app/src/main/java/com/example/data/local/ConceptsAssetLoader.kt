package com.example.data.local

import android.content.Context
import com.example.data.model.ConceptEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

class ConceptsAssetLoader(private val context: Context) {

    suspend fun loadConcepts(assetFileName: String = "concepts_db.json"): List<ConceptEntry> =
        withContext(Dispatchers.IO) {
            val rawJson = context.assets.open(assetFileName).bufferedReader().use { it.readText() }
            val array = JSONArray(rawJson)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        ConceptEntry(
                            id = obj.getString("id"),
                            stage = obj.getInt("stage"),
                            stageTitle = obj.getString("stage_title"),
                            topic = obj.getString("topic"),
                            concept = obj.getString("concept")
                        )
                    )
                }
            }
        }
}
