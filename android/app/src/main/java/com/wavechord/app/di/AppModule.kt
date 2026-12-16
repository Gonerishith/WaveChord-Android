package com.wavechord.app.di

import android.content.Context
import androidx.room.Room
import com.wavechord.app.BuildConfig
import com.wavechord.app.authentication.SpotifyOAuthPkceManager
import com.wavechord.app.database.HistoryDao
import com.wavechord.app.database.LyricsDao
import com.wavechord.app.database.OfflineDao
import com.wavechord.app.database.PlaylistDao
import com.wavechord.app.database.QueueDao
import com.wavechord.app.database.SearchHistoryDao
import com.wavechord.app.database.TrackDao
import com.wavechord.app.database.WaveChordDatabase
import com.wavechord.shared.lyrics.LrclibProvider
import com.wavechord.shared.network.HttpClientFactory
import com.wavechord.shared.providers.AudiusProvider
import com.wavechord.shared.providers.ItunesCatalogProvider
import com.wavechord.shared.providers.SpotifyAuthorizedProvider
import com.wavechord.shared.providers.YouTubeAuthorizedProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideJson(): Json = HttpClientFactory.sharedJson

    @Provides
    @Singleton
    fun provideHttpClient(): HttpClient = HttpClientFactory.create()

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): WaveChordDatabase =
        Room.databaseBuilder(context, WaveChordDatabase::class.java, "wavechord.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideTrackDao(db: WaveChordDatabase): TrackDao = db.trackDao()
    @Provides fun providePlaylistDao(db: WaveChordDatabase): PlaylistDao = db.playlistDao()
    @Provides fun provideHistoryDao(db: WaveChordDatabase): HistoryDao = db.historyDao()
    @Provides fun provideQueueDao(db: WaveChordDatabase): QueueDao = db.queueDao()
    @Provides fun provideOfflineDao(db: WaveChordDatabase): OfflineDao = db.offlineDao()
    @Provides fun provideLyricsDao(db: WaveChordDatabase): LyricsDao = db.lyricsDao()
    @Provides fun provideSearchHistoryDao(db: WaveChordDatabase): SearchHistoryDao = db.searchHistoryDao()

    @Provides
    @Singleton
    fun provideAudiusProvider(httpClient: HttpClient): AudiusProvider = AudiusProvider(httpClient)

    @Provides
    @Singleton
    fun provideItunesProvider(httpClient: HttpClient, json: Json): ItunesCatalogProvider =
        ItunesCatalogProvider(httpClient, json)

    @Provides
    @Singleton
    fun provideYouTubeProvider(
        httpClient: HttpClient,
        credentialStore: com.wavechord.app.authentication.KeystoreCredentialStore,
    ): YouTubeAuthorizedProvider = YouTubeAuthorizedProvider(
        httpClient = httpClient,
        apiKey = BuildConfig.YOUTUBE_API_KEY,
        oauthTokenProvider = { credentialStore.getYouTubeAccessToken() },
    )

    @Provides
    @Singleton
    fun provideSpotifyProvider(
        httpClient: HttpClient,
        spotifyAuth: SpotifyOAuthPkceManager,
    ): SpotifyAuthorizedProvider = SpotifyAuthorizedProvider(
        httpClient = httpClient,
        tokenProvider = { spotifyAuth.getValidAccessToken() },
        clientConfigured = BuildConfig.SPOTIFY_CLIENT_ID.isNotBlank(),
    )

    @Provides
    @Singleton
    fun provideLrclibProvider(httpClient: HttpClient, json: Json): LrclibProvider =
        LrclibProvider(httpClient, json)

    @Provides
    @Singleton
    fun provideSimpleCache(@ApplicationContext context: Context): androidx.media3.datasource.cache.SimpleCache {
        val cacheDir = java.io.File(context.cacheDir, "wavechord_song_cache")
        if (!cacheDir.exists()) cacheDir.mkdirs()
        val databaseProvider = androidx.media3.database.StandaloneDatabaseProvider(context)
        return androidx.media3.datasource.cache.SimpleCache(
            cacheDir,
            androidx.media3.datasource.cache.NoOpCacheEvictor(),
            databaseProvider
        )
    }

    @Provides
    @Singleton
    fun provideCacheDataSourceFactory(
        simpleCache: androidx.media3.datasource.cache.SimpleCache,
    ): androidx.media3.datasource.cache.CacheDataSource.Factory {
        val upstreamFactory = androidx.media3.datasource.DefaultHttpDataSource.Factory()
        return androidx.media3.datasource.cache.CacheDataSource.Factory()
            .setCache(simpleCache)
            .setUpstreamDataSourceFactory(upstreamFactory)
            .setFlags(androidx.media3.datasource.cache.CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
    }
}

