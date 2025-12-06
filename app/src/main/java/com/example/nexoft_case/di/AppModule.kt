package com.example.nexoft_case.di

import android.content.Context
import com.example.nexoft_case.data.AuthInterceptor
import com.example.nexoft_case.data.ContactApi
import com.example.nexoft_case.data.local.SearchHistoryManager
import com.example.nexoft_case.data.repository.ContactRepositoryImpl
import com.example.nexoft_case.domain.repo.ContactRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.inject.Singleton
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // HTTPS ve 11234 Portu (Curl örneğindeki gibi)
    @Provides
    @Singleton
    fun provideBaseUrl() = "https://146.59.52.68:11234/"

    @Provides
    @Singleton
    fun provideAuthInterceptor(): AuthInterceptor {
        return AuthInterceptor()
    }

    // GÜNCELLENEN KISIM: SSL Sertifikalarını yoksayan Client
    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient {
        return try {
            // Güvenlik kontrolünü devre dışı bırakan TrustManager
            val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
            })

            // SSL Context oluştur
            val sslContext = SSLContext.getInstance("SSL")
            sslContext.init(null, trustAllCerts, SecureRandom())
            val sslSocketFactory = sslContext.socketFactory

            OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .sslSocketFactory(sslSocketFactory, trustAllCerts[0] as X509TrustManager)
                .hostnameVerifier { _, _ -> true } // Tüm hostname'leri kabul et
                .build()

        } catch (e: Exception) {
            // Hata olursa standart client dön (Fallback)
            OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .build()
        }
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideContactApi(retrofit: Retrofit): ContactApi {
        return retrofit.create(ContactApi::class.java)
    }

    @Provides
    @Singleton
    fun provideContactRepository(api: ContactApi): ContactRepository {
        return ContactRepositoryImpl(api)
    }

    @Provides
    @Singleton
    fun provideSearchHistoryManager(@ApplicationContext context: Context): SearchHistoryManager {
        return SearchHistoryManager(context)
    }
}