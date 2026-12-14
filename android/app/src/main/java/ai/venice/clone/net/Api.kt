package ai.venice.clone.net

import android.content.Context
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

data class BoostRes(val queued: Boolean, val hooks: List<String>, val hour: Int)

interface Endpoints {
    @POST("boost") suspend fun boost(@Body t: Map<String, String>): BoostRes
    @POST("push") suspend fun push(@Body t: Map<String, String>): BoostRes
    @GET("queue") suspend fun queue(): List<String>
}

object Api {
    private const val PREFS = "venice_prefs"
    private const val KEY_URL = "backend_url"
    private const val DEFAULT_URL = "http://192.168.150.1:8000/"

    @Volatile
    private var currentUrl: String = DEFAULT_URL
    @Volatile
    private var svc: Endpoints = buildService(DEFAULT_URL)

    private fun normalize(url: String): String {
        val u = url.trim().ifEmpty { DEFAULT_URL }
        return if (u.endsWith("/")) u else "$u/"
    }

    private fun buildService(url: String): Endpoints {
        val client = OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
        return Retrofit.Builder()
            .baseUrl(normalize(url))
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(Endpoints::class.java)
    }

    fun init(ctx: Context) {
        val saved = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_URL, DEFAULT_URL) ?: DEFAULT_URL
        setBaseUrl(ctx, saved)
    }

    fun getBaseUrl(): String = currentUrl

    fun setBaseUrl(ctx: Context, url: String) {
        val clean = normalize(url)
        currentUrl = clean
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_URL, clean).apply()
        svc = buildService(clean)
    }

    suspend fun boost(topic: String) = svc.boost(mapOf("topic" to topic))
    suspend fun push(url: String) = svc.push(mapOf("url" to url, "topic" to ""))
    suspend fun queue() = svc.queue()
}
