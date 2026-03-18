package com.scytheralpha.flickboxtv.data.repository

import com.scytheralpha.flickboxtv.data.model.BannerItem
import com.scytheralpha.flickboxtv.data.model.CategoryItem
import com.scytheralpha.flickboxtv.data.model.ContentItem
import com.scytheralpha.flickboxtv.data.model.HomeData
import com.scytheralpha.flickboxtv.data.model.HomeSection
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

class MovieBoxRepository(cacheDir: File) {

    private val client = OkHttpClient.Builder()
        .cache(Cache(File(cacheDir, "http_cache"), 50L * 1024 * 1024))
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    fun fetchHomePage(): HomeData {
        val json = fetch(HOME_URL)
        val opList = json.getJSONObject("data").getJSONArray("operatingList")

        val sections = ArrayList<HomeSection>(opList.length())
        for (i in 0 until opList.length()) {
            try {
                parseSection(opList.getJSONObject(i))?.let { sections.add(it) }
            } catch (_: Exception) {
            }
        }
        return HomeData(sections)
    }

    private fun parseSection(obj: JSONObject): HomeSection? {
        val type = obj.optString("type")
        val position = obj.optInt("position")
        val title = obj.optString("title")

        return when (type) {
            "BANNER" -> parseBanner(obj, title, position)
            "FILTER" -> parseFilter(obj, title, position)
            "SUBJECTS_MOVIE" -> parseContentRow(obj, title, position)
            "APPOINTMENT_LIST" -> parseUpcoming(obj, title, position)
            "CUSTOM" -> parseCustom(obj, title, position)
            else -> null
        }
    }

    private fun parseBanner(obj: JSONObject, title: String, pos: Int): HomeSection.Banner {
        val bannerItems = obj.optJSONObject("banner")?.optJSONArray("items") ?: JSONArray()
        val items = ArrayList<BannerItem>(bannerItems.length())

        for (i in 0 until bannerItems.length()) {
            try {
                val b = bannerItems.getJSONObject(i)
                val subject = b.optJSONObject("subject")
                items.add(
                    BannerItem(
                        title = b.optString("title"),
                        imageUrl = b.optJSONObject("image")?.optString("url").orEmpty(),
                        subjectId = b.optString("subjectId"),
                        subjectType = b.optInt("subjectType"),
                        detailPath = b.optString("detailPath"),
                        genre = subject?.optString("genre").orEmpty(),
                        rating = subject?.optString("imdbRatingValue").orEmpty(),
                        year = subject?.optString("releaseDate").orEmpty().take(4)
                    )
                )
            } catch (_: Exception) {
            }
        }
        return HomeSection.Banner(title, pos, items)
    }

    private fun parseFilter(obj: JSONObject, title: String, pos: Int): HomeSection.Filter {
        val filters = obj.optJSONArray("filters") ?: JSONArray()
        val cats = ArrayList<CategoryItem>(filters.length())

        for (i in 0 until filters.length()) {
            try {
                val f = filters.getJSONObject(i)
                cats.add(
                    CategoryItem(
                        title = f.optString("title"),
                        query = f.optString("query"),
                        imageUrl = f.optJSONObject("image")?.optString("url").orEmpty()
                    )
                )
            } catch (_: Exception) {
            }
        }
        return HomeSection.Filter(title, pos, cats)
    }

    private fun parseContentRow(obj: JSONObject, title: String, pos: Int): HomeSection.ContentRow =
        HomeSection.ContentRow(title, pos, parseSubjects(obj.optJSONArray("subjects")), obj.optString("detailPath"))

    private fun parseUpcoming(obj: JSONObject, title: String, pos: Int): HomeSection.Upcoming =
        HomeSection.Upcoming(title, pos, parseSubjects(obj.optJSONArray("subjects")))

    private fun parseCustom(obj: JSONObject, title: String, pos: Int): HomeSection.ContentRow? {
        val items = obj.optJSONObject("customData")?.optJSONArray("items") ?: return null
        val subjects = parseSubjects(items)
        if (subjects.isEmpty()) return null
        return HomeSection.ContentRow(title, pos, subjects, "")
    }

    private fun parseSubjects(arr: JSONArray?): List<ContentItem> {
        if (arr == null) return emptyList()
        val list = ArrayList<ContentItem>(arr.length())
        for (i in 0 until arr.length()) {
            try {
                val s = arr.getJSONObject(i)
                list.add(
                    ContentItem(
                        subjectId = s.optString("subjectId"),
                        subjectType = s.optInt("subjectType"),
                        title = s.optString("title"),
                        releaseDate = s.optString("releaseDate"),
                        duration = s.optInt("duration"),
                        genre = s.optString("genre"),
                        coverUrl = s.optJSONObject("cover")?.optString("url").orEmpty(),
                        countryName = s.optString("countryName"),
                        imdbRating = s.optString("imdbRatingValue"),
                        hasResource = s.optBoolean("hasResource"),
                        detailPath = s.optString("detailPath"),
                        season = s.optInt("season"),
                        corner = s.optString("corner")
                    )
                )
            } catch (_: Exception) {
            }
        }
        return list
    }

    private fun fetch(url: String): JSONObject {
        val request = Request.Builder().url(url).get().build()
        val response = client.newCall(request).execute()
        if (!response.isSuccessful) throw Exception("HTTP ${response.code}: ${response.message}")
        val body = response.body?.string() ?: throw Exception("Empty response")
        val json = JSONObject(body)
        if (json.optInt("code") != 0) throw Exception(json.optString("message", "API error"))
        return json
    }

    companion object {
        private const val BASE = "https://h5-api.aoneroom.com/wefeed-h5api-bff"
        private const val HOME_URL = "$BASE/home?host=moviebox.ph"
    }
}
