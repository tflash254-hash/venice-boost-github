package ai.venice.clone.net

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

data class BoostRes(val queued: Boolean, val hooks: List<String>, val hour: Int)

interface Endpoints {
    @POST("boost") suspend fun boost(@Body t: Map<String, String>): BoostRes
    @POST("push") suspend fun push(@Body t: Map<String, String>): BoostRes
    @GET("queue") suspend fun queue(): List<String>
}

object Api {
    private val svc = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:8000/")
        .addConverterFactory(GsonConverterFactory.create())
        .build().create(Endpoints::class.java)

    suspend fun boost(topic: String) = svc.boost(mapOf("topic" to topic))
    suspend fun push(url: String) = svc.push(mapOf("url" to url, "topic" to ""))
    suspend fun queue() = svc.queue()
}
