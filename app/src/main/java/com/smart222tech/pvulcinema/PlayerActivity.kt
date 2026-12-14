package com.smart222tech.pvulcinema

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import java.util.HashMap

@UnstableApi
class PlayerActivity : Activity() {
    private var exoPlayer: ExoPlayer? = null
    companion object {
        private const val URL = "pvul_stream_url"
        private const val MIME = "pvul_stream_mime"
        private const val HEADERS = "pvul_stream_headers"
        fun intent(context: Context, url: String, mime: String, headers: HashMap<String,String>): Intent =
            Intent(context, PlayerActivity::class.java).putExtra(URL,url).putExtra(MIME,mime).putExtra(HEADERS,headers)
    }
    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val url = intent.getStringExtra(URL) ?: run { finish(); return }
        val mime = intent.getStringExtra(MIME) ?: "application/x-mpegURL"
        val headers = intent.getSerializableExtra(HEADERS) as? HashMap<String,String> ?: hashMapOf()
        val http = DefaultHttpDataSource.Factory().setUserAgent(headers["User-Agent"] ?: "PVUL-CINEMA/0.2")
            .setDefaultRequestProperties(headers).setAllowCrossProtocolRedirects(false)
        exoPlayer = ExoPlayer.Builder(this).setMediaSourceFactory(DefaultMediaSourceFactory(http)).build().also { p ->
            p.setMediaItem(MediaItem.Builder().setUri(url).setMimeType(mime).build())
            p.prepare(); p.playWhenReady = true
        }
        setContentView(PlayerView(this).apply { player = exoPlayer }, ViewGroup.LayoutParams(-1,-1))
    }
    override fun onStop() { exoPlayer?.pause(); super.onStop() }
    override fun onDestroy() { exoPlayer?.release(); exoPlayer = null; super.onDestroy() }
}
