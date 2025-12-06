package com.example.nexoft_case.data

import okhttp3.Interceptor // Doğrusu bu
import okhttp3.Response    // Doğrusu bu

class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response { // suspend kaldırıldı
        val originalRequest = chain.request()
        val newRequest = originalRequest.newBuilder()
            // Case study'de belirtilen ApiKey Header'a ekleniyor
            .addHeader("ApiKey", "6acc4fc6-a311-4176-b528-0df957bae2ee")
            .addHeader("accept", "text/plain")
            .build()

        return chain.proceed(newRequest)
    }
}