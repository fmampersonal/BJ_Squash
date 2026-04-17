package ca.hccis.squash.network

import ca.hccis.squash.network.AssessmentApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Singleton object that manages the Retrofit network client.
 */
object ApiClient {

    // The Logging Interceptor allows you to see the raw HTTP requests and responses
    // in Logcat (Headers, Body, etc.), which is vital for debugging.
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // OkHttpClient is the underlying engine that handles the connection.
    // We attach the logging interceptor here to monitor the traffic.
    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()

    // The 'lazy' delegate ensures the Retrofit instance is only created when it's first accessed.
    val api: AssessmentApi by lazy {
        Retrofit.Builder()
            // Sets the root URL for all endpoints defined in AssessmentApi
            .baseUrl(ApiConfig.BASE_URL)
            // Tells Retrofit to use our specific OkHttp client with logging
            .client(okHttp)
            // Automatically converts JSON response bodies into Kotlin Data Objects using GSON
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            // Generates the implementation of the AssessmentApi interface
            .create(AssessmentApi::class.java)
    }
}
