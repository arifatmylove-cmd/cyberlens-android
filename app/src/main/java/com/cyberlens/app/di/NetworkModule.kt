package com.cyberlens.app.di

import com.cyberlens.app.data.api.DnsApiService
import com.cyberlens.app.data.api.HeaderCheckService
import com.cyberlens.app.data.api.IpApiService
import com.cyberlens.app.data.api.RdapApiService
import com.cyberlens.app.data.api.UsernameOsintService
import com.cyberlens.app.data.api.VirusTotalApiService
import com.cyberlens.app.data.api.VisionApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    @Named("ipApi")
    fun provideIpApiRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl("http://ip-api.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideIpApiService(@Named("ipApi") retrofit: Retrofit): IpApiService =
        retrofit.create(IpApiService::class.java)

    @Provides
    @Singleton
    @Named("dnsApi")
    fun provideDnsRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://dns.google/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideDnsApiService(@Named("dnsApi") retrofit: Retrofit): DnsApiService =
        retrofit.create(DnsApiService::class.java)

    @Provides
    @Singleton
    @Named("rdapApi")
    fun provideRdapRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://rdap.org/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideRdapApiService(@Named("rdapApi") retrofit: Retrofit): RdapApiService =
        retrofit.create(RdapApiService::class.java)

    @Provides
    @Singleton
    @Named("virusTotalApi")
    fun provideVirusTotalRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://www.virustotal.com/api/v3/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideVirusTotalApiService(@Named("virusTotalApi") retrofit: Retrofit): VirusTotalApiService =
        retrofit.create(VirusTotalApiService::class.java)

    @Provides
    @Singleton
    @Named("visionApi")
    fun provideVisionRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://vision.googleapis.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideVisionApiService(@Named("visionApi") retrofit: Retrofit): VisionApiService =
        retrofit.create(VisionApiService::class.java)

    @Provides
    @Singleton
    fun provideHeaderCheckService(client: OkHttpClient): HeaderCheckService =
        HeaderCheckService(client)

    @Provides
    @Singleton
    fun provideUsernameOsintService(client: OkHttpClient): UsernameOsintService =
        UsernameOsintService(client)
}
