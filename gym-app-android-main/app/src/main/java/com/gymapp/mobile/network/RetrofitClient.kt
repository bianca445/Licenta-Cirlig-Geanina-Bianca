package com.gymapp.mobile.network
import android.content.Context
import com.google.gson.GsonBuilder
import com.gymapp.mobile.BuildConfig
import com.gymapp.mobile.data.SessionManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
object RetrofitClient {
    private var okHttpClient: OkHttpClient? = null

    fun init(context: Context) {
        val sessionManager = SessionManager(context)
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager))
            .addInterceptor(logging)
            .build()
    }

     val gson = GsonBuilder()
        .setLenient()
        .create()

    private fun <T> createService(serviceClass: Class<T>): T {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient ?: throw IllegalStateException("Init needed"))
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(serviceClass)
    }

    val userApi by lazy { createService(UserApi::class.java) }
    val subscriptionApi by lazy { createService(SubscriptionApi::class.java) }
    val adminApi by lazy { createService(AdminApi::class.java) }
    val workoutApi by lazy { createService(WorkoutApi::class.java) }
    val workoutSessionApi by lazy { createService(WorkoutSessionApi::class.java) }
    val exerciseSetApi by lazy { createService(ExerciseSetApi::class.java) }
    val statsApi by lazy { createService(StatsApi::class.java) }
    val clientTrainerApi by lazy { createService(ClientTrainerApi::class.java) }
}