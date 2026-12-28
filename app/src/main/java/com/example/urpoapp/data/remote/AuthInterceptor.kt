package com.example.urpoapp.data.remote

import com.example.urpoapp.data.local.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor : Interceptor {

    override fun intercept(
        chain: Interceptor.Chain
    ): Response {

        val request = chain.request()
        val path = request.url.encodedPath

        val token = SessionManager.getToken()

        val authorizedRequest = if (
            !token.isNullOrBlank() &&
            request.url.host == "urpo-backend-production.up.railway.app" &&
            path.startsWith("/api/") &&
            !path.startsWith("/api/auth/")
        ) {

            request.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()

        } else {

            request
        }

        return chain.proceed(authorizedRequest)
    }
}