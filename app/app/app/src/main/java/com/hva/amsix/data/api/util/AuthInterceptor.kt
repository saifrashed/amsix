package com.hva.amsix.data.api.util

import android.content.Context
import com.hva.amsix.util.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Auth Interceptor
 * For attaching auth token to requests.
 */
class AuthInterceptor(context: Context) : Interceptor {
    private val sessionManager = SessionManager(context)

    override fun intercept(chain: Interceptor.Chain): Response {
        val requestBuilder = chain.request().newBuilder()

        // If token has been saved, add it to the request
        sessionManager.fetchAuthToken()?.let {
            requestBuilder.addHeader("Authorization", "Bearer $it")
        }

        return chain.proceed(requestBuilder.build())
    }
}