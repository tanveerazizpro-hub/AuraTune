package com.tanveer.animeapp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

data class Anime(
    val id: Int,
    val title: String,
    val image: String,
    val description: String,
    val episodes: Int?,
    val score: Int?
)

object AniListRepository {
    private val client = OkHttpClient()
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    suspend fun getAnime(search: String? = null): List<Anime> = withContext(Dispatchers.IO) {
        val query = """
            query ($page: Int, $search: String) {
              Page(page: $page, perPage: 20) {
                media(type: ANIME, sort: POPULARITY_DESC, search: $search) {
                  id
                  title { romaji english }
                  coverImage { large }
                  description(asHtml: false)
                  episodes
                  averageScore
                }
              }
            }
        """.trimIndent()
        val variables = JSONObject().put("page", 1)
        if (!search.isNullOrBlank()) variables.put("search", search)
        val payload = JSONObject().put("query", query).put("variables", variables)
        val request = Request.Builder().url("https://graphql.anilist.co")
            .post(payload.toString().toRequestBody(jsonType))
            .header("Accept", "application/json").build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("AniList returned HTTP ${response.code}")
            val root = JSONObject(response.body?.string() ?: throw IOException("Empty response"))
            val media = root.getJSONObject("data").getJSONObject("Page").getJSONArray("media")
            buildList {
                for (i in 0 until media.length()) {
                    val item = media.getJSONObject(i)
                    val title = item.getJSONObject("title")
                    val name = title.optString("english").takeIf { it.isNotBlank() }
                        ?: title.optString("romaji", "Untitled")
                    add(Anime(
                        item.getInt("id"), name,
                        item.getJSONObject("coverImage").optString("large"),
                        item.optString("description", ""),
                        if (item.isNull("episodes")) null else item.optInt("episodes"),
                        if (item.isNull("averageScore")) null else item.optInt("averageScore")
                    ))
                }
            }
        }
    }
}
