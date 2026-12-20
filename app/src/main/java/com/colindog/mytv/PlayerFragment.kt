package com.colindog.mytv

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import androidx.annotation.OptIn
import androidx.fragment.app.Fragment
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.colindog.mytv.databinding.PlayerBinding
import com.colindog.mytv.models.TVViewModel


class PlayerFragment : Fragment() {

    private var _binding: PlayerBinding? = null
    private var playerView: PlayerView? = null
    private var tvViewModel: TVViewModel? = null
    private val aspectRatio = 16f / 9f

    // 断流续播控制
    private var refreshCount = 0
    private var lastRefreshAt = 0L
    private var refreshing = false
    private var bufferingSince = 0L

    private val mainHandler = Handler(Looper.getMainLooper())

    // 直播卡在缓冲时的看门狗：超过 12 秒无画面就重新申请地址
    private val watchdog = object : Runnable {
        override fun run() {
            val player = playerView?.player
            if (player != null) {
                if (player.playbackState == Player.STATE_BUFFERING) {
                    if (bufferingSince == 0L) {
                        bufferingSince = System.currentTimeMillis()
                    } else if (System.currentTimeMillis() - bufferingSince > 12000) {
                        bufferingSince = 0L
                        refreshStream("buffering timeout")
                    }
                } else {
                    bufferingSince = 0L
                }
            }
            mainHandler.postDelayed(this, 3000)
        }
    }

    @OptIn(UnstableApi::class)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = PlayerBinding.inflate(inflater, container, false)

        _binding!!.surfaceView.visibility = View.GONE
        playerView = _binding!!.playerView

        playerView?.viewTreeObserver?.addOnGlobalLayoutListener(object :
            ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                playerView!!.viewTreeObserver.removeOnGlobalLayoutListener(this)
                // 使用 ExoPlayer 默认数据源：凤凰的 FLV 直播流对自定义 UA/超时较敏感
                playerView!!.player = activity?.let { ExoPlayer.Builder(it).build() }
                playerView!!.player?.playWhenReady = true
                playerView!!.player?.addListener(object : Player.Listener {
                    override fun onVideoSizeChanged(videoSize: VideoSize) {
                        val ratio = playerView?.measuredWidth?.div(playerView?.measuredHeight!!)
                        if (ratio != null) {
                            val layoutParams = playerView?.layoutParams
                            if (ratio < aspectRatio) {
                                layoutParams?.height =
                                    (playerView?.measuredWidth?.div(aspectRatio))?.toInt()
                                playerView?.layoutParams = layoutParams
                            } else if (ratio > aspectRatio) {
                                layoutParams?.width =
                                    (playerView?.measuredHeight?.times(aspectRatio))?.toInt()
                                playerView?.layoutParams = layoutParams
                            }
                        }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        super.onPlayerError(error)
                        Log.e(TAG, "PlaybackException $error")
                        // 直播流中断多为签名过期或 CDN 断开，重新申请地址续播
                        refreshStream("error ${error.errorCodeName}")
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        super.onPlaybackStateChanged(playbackState)
                        if (playbackState == Player.STATE_ENDED) {
                            refreshStream("ended")
                        }
                    }

                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        super.onIsPlayingChanged(isPlaying)
                        if (isPlaying) {
                            // 正常起播后重置续流计数
                            refreshCount = 0
                            (activity as MainActivity).isPlaying()
                        }
                    }
                })
            }
        })
        (activity as MainActivity).fragmentReady("PlayerFragment")

        // 续流时新地址就绪后，直接切到新地址接着播
        Request.onUrlReady = { vm ->
            if (refreshing && vm === tvViewModel) {
                refreshing = false
                Log.w(TAG, "stream refreshed, resume")
                playerView?.player?.run {
                    setMediaItem(MediaItem.fromUri(vm.getVideoUrlCurrent()))
                    prepare()
                    play()
                }
            }
        }

        mainHandler.postDelayed(watchdog, 3000)
        return _binding!!.root
    }

    /**
     * 重新向凤凰申请播放地址，拿到后自动续播。
     */
    private fun refreshStream(reason: String) {
        val tvModel = tvViewModel ?: return
        val now = System.currentTimeMillis()
        if (now - lastRefreshAt < 3000) {
            return
        }
        if (now - lastRefreshAt > 30000) {
            refreshCount = 0
        }
        if (refreshCount >= 5) {
            Log.e(TAG, "refresh too many times")
            tvModel.setErrInfo("播放中断，请换台重试")
            return
        }
        refreshCount++
        lastRefreshAt = now
        refreshing = true
        Log.w(TAG, "refresh stream($reason) count=$refreshCount")
        Request.fetchData(tvModel)
    }

    fun play(tvViewModel: TVViewModel) {
        this.tvViewModel = tvViewModel
        playerView?.player?.run {
            setMediaItem(MediaItem.fromUri(tvViewModel.getVideoUrlCurrent()))
            prepare()
        }
    }

    override fun onStart() {
        Log.i(TAG, "onStart")
        super.onStart()
        if (playerView != null && playerView!!.player?.isPlaying == false) {
            Log.i(TAG, "replay")
            playerView!!.player?.prepare()
            playerView!!.player?.play()
        }
    }

    override fun onResume() {
        Log.i(TAG, "onResume")
        super.onResume()
    }

    override fun onPause() {
        super.onPause()
        if (playerView != null && playerView!!.player?.isPlaying == true) {
            playerView!!.player?.stop()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (playerView != null) {
            playerView!!.player?.release()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        mainHandler.removeCallbacks(watchdog)
        Request.onUrlReady = null
        _binding = null
    }

    companion object {
        private const val TAG = "PlaybackVideoFragment"
    }
}
