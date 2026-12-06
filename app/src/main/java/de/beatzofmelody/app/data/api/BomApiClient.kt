package de.beatzofmelody.app.data.api

import de.beatzofmelody.app.BuildConfig
import de.beatzofmelody.app.data.model.ApplicationInitResponse
import de.beatzofmelody.app.data.model.ApplicationSubmitRequest
import de.beatzofmelody.app.data.model.ApplicationSubmitResponse
import de.beatzofmelody.app.data.model.ChatPostResponse
import de.beatzofmelody.app.data.model.CurrentSongResponse
import de.beatzofmelody.app.data.model.ListenerChatResponse
import de.beatzofmelody.app.data.model.LiveStatusResponse
import de.beatzofmelody.app.data.model.MusicRequestStatusResponse
import de.beatzofmelody.app.data.model.MusicRequestSubmitResponse
import de.beatzofmelody.app.data.model.PublicScheduleResponse
import de.beatzofmelody.app.data.model.PublicTeamResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.FormBody
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

private class SessionCookieJar : CookieJar {
    private val store = ConcurrentHashMap<String, MutableMap<String, Cookie>>()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        val hostMap = store.getOrPut(url.host) { ConcurrentHashMap() }
        val now = System.currentTimeMillis()
        for (cookie in cookies) {
            if (cookie.expiresAt < now) {
                hostMap.remove(cookie.name)
            } else {
                hostMap[cookie.name] = cookie
            }
        }
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val hostMap = store[url.host] ?: return emptyList()
        val now = System.currentTimeMillis()
        val valid = mutableListOf<Cookie>()
        val iterator = hostMap.entries.iterator()
        while (iterator.hasNext()) {
            val cookie = iterator.next().value
            if (cookie.expiresAt < now) {
                iterator.remove()
            } else if (cookie.matches(url)) {
                valid.add(cookie)
            }
        }
        return valid
    }
}

class BomApiClient(
    private val baseUrl: String = BuildConfig.API_BASE_URL.trimEnd('/')
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val client = OkHttpClient.Builder()
        .cookieJar(SessionCookieJar())
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("Accept", "application/json")
                .header("User-Agent", "BeatzOfMelody-Android/${BuildConfig.VERSION_NAME}")
                .build()
            chain.proceed(request)
        }
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun fetchLiveStatus(): Result<LiveStatusResponse> = getJson("/api/live-status")

    suspend fun fetchCurrentSong(): Result<CurrentSongResponse> = getJson("/api/current-song")

    suspend fun fetchChat(): Result<ListenerChatResponse> = getJson("/api/listener-chat")

    suspend fun postChatMessage(
        nickname: String,
        message: String,
        csrf: String
    ): Result<ChatPostResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val form = FormBody.Builder()
                .add("nickname", nickname)
                .add("message", message)
                .add("csrf", csrf)
                .build()
            val request = Request.Builder()
                .url("$baseUrl/api/listener-chat")
                .post(form)
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) {
                    ChatPostResponse(success = response.isSuccessful, error = if (response.isSuccessful) null else "Serverfehler (${response.code})")
                } else {
                    json.decodeFromString<ChatPostResponse>(body)
                }
            }
        }
    }

    suspend fun fetchMusicRequestStatus(): Result<MusicRequestStatusResponse> =
        getJson("/api/music-request")

    suspend fun submitMusicRequest(
        artist: String,
        songTitle: String,
        listenerName: String,
        message: String,
        csrf: String
    ): Result<MusicRequestSubmitResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val form = FormBody.Builder()
                .add("artist", artist)
                .add("song_title", songTitle)
                .add("listener_name", listenerName)
                .add("message", message)
                .add("csrf", csrf)
                .build()
            val request = Request.Builder()
                .url("$baseUrl/api/music-request")
                .header("X-CSRF-Token", csrf)
                .post(form)
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) {
                    MusicRequestSubmitResponse(success = response.isSuccessful, error = "Serverfehler (${response.code})")
                } else {
                    json.decodeFromString<MusicRequestSubmitResponse>(body)
                }
            }
        }
    }

    suspend fun fetchSchedule(): Result<PublicScheduleResponse> = getJson("/api/public-schedule")

    suspend fun fetchTeam(): Result<PublicTeamResponse> = getJson("/api/public-team")

    suspend fun fetchApplicationInit(): Result<ApplicationInitResponse> = getJson("/api/application")

    suspend fun submitApplication(payload: ApplicationSubmitRequest): Result<ApplicationSubmitResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val encoded = json.encodeToString(payload)
                val request = Request.Builder()
                    .url("$baseUrl/api/application")
                    .header("X-CSRF-Token", payload.csrf)
                    .post(encoded.toRequestBody(jsonMediaType))
                    .build()
                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (body.isBlank()) {
                        ApplicationSubmitResponse(success = response.isSuccessful, error = "Serverfehler (${response.code})")
                    } else {
                        json.decodeFromString<ApplicationSubmitResponse>(body)
                    }
                }
            }
        }

    private suspend inline fun <reified T> getJson(path: String): Result<T> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url("$baseUrl$path")
                    .get()
                    .build()
                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful && body.isBlank()) {
                        error("HTTP ${response.code}")
                    }
                    json.decodeFromString<T>(body)
                }
            }
        }
}
