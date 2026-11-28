package com.example.ui.player

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.MediaPlayer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.TextView
import android.widget.VideoView
import com.example.R
import com.example.model.MediaItem
import java.util.Locale

@SuppressLint("ViewConstructor")
class CustomVideoPlayerView(
  context: Context,
  private val mediaItem: MediaItem,
  private val startPositionMs: Int = 0,
  private val onCloseRequested: () -> Unit,
  private val onProgressUpdate: (Int) -> Unit = {},
) : FrameLayout(context) {

  private val videoView = VideoView(context)
  private val controlsOverlay = FrameLayout(context)
  private val loadingSpinner = ProgressBar(context)
  private val playPauseButton = ImageView(context)
  private val seekBar = SeekBar(context)
  private val currentTimeView = TextView(context)
  private val totalTimeView = TextView(context)

  private val handler = Handler(Looper.getMainLooper())
  private var isControlsVisible = true
  private var isSeeking = false

  private val hideControlsRunnable = Runnable {
    if (videoView.isPlaying) {
      setControlsVisibility(false)
    }
  }

  private val updateProgressRunnable = object : Runnable {
    override fun run() {
      if (!isSeeking && videoView.isPlaying) {
        val current = videoView.currentPosition
        val total = videoView.duration
        if (total > 0) {
          seekBar.max = total
          seekBar.progress = current
          currentTimeView.text = formatTime(current)
          totalTimeView.text = formatTime(total)
          onProgressUpdate(current)
        }
      }
      handler.postDelayed(this, 1000)
    }
  }

  init {
    setBackgroundColor(Color.BLACK)
    layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
    setupVideoView()
    setupLoadingSpinner()
    setupControlsOverlay()

    addView(videoView)
    addView(loadingSpinner)
    addView(controlsOverlay)

    startLoadingVideo()
  }

  @SuppressLint("ClickableViewAccessibility")
  private fun setupVideoView() {
    videoView.layoutParams =
      LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, Gravity.CENTER)

    videoView.setOnPreparedListener { mp ->
      mp.isLooping = false
      loadingSpinner.visibility = GONE
      if (startPositionMs > 0 && startPositionMs < mp.duration) {
        videoView.seekTo(startPositionMs)
      }
      videoView.start()
      updatePlayPauseIcon()
      resetControlsTimeout()
      handler.post(updateProgressRunnable)
    }

    videoView.setOnCompletionListener {
      updatePlayPauseIcon()
      setControlsVisibility(true)
    }

    videoView.setOnErrorListener { _, _, _ ->
      loadingSpinner.visibility = GONE
      true
    }

    setOnTouchListener { _, event ->
      if (event.action == MotionEvent.ACTION_UP) {
        toggleControls()
      }
      true
    }
  }

  private fun setupLoadingSpinner() {
    loadingSpinner.layoutParams =
      LayoutParams(dp(48), dp(48), Gravity.CENTER)
    loadingSpinner.visibility = VISIBLE
  }

  private fun setupControlsOverlay() {
    controlsOverlay.layoutParams =
      LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
    controlsOverlay.setBackgroundColor(0x77000000.toInt())

    // Top Bar (Close button, Title, Quality badge)
    val topBar = LinearLayout(context).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER_VERTICAL
      setPadding(dp(16), dp(24), dp(16), dp(12))
      background = GradientDrawable(
        GradientDrawable.Orientation.TOP_BOTTOM,
        intArrayOf(0xCC000000.toInt(), 0x00000000)
      )
      layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.TOP)
    }

    val closeButton = ImageView(context).apply {
      setImageResource(R.drawable.ic_close)
      contentDescription = "Fermer le lecteur"
      setPadding(dp(8), dp(8), dp(8), dp(8))
      layoutParams = LinearLayout.LayoutParams(dp(44), dp(44))
      setOnClickListener {
        onCloseRequested()
      }
    }

    val titleInfoLayout = LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
      layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f).apply {
        marginStart = dp(12)
      }
    }

    val titleView = TextView(context).apply {
      text = mediaItem.title
      setTextColor(Color.WHITE)
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
      typeface = Typeface.DEFAULT_BOLD
      maxLines = 1
    }

    val badgeView = TextView(context).apply {
      text = if (mediaItem.isLive) "🔴 EN DIRECT" else "${mediaItem.badge} • ${mediaItem.durationOrSeasons}"
      setTextColor(if (mediaItem.isLive) 0xFFFF4444.toInt() else 0xFFA0A7B8.toInt())
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
    }

    titleInfoLayout.addView(titleView)
    titleInfoLayout.addView(badgeView)

    topBar.addView(closeButton)
    topBar.addView(titleInfoLayout)

    // Center Controls (Rewind 10s, Play/Pause, Forward 10s)
    val centerLayout = LinearLayout(context).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER
      layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER)
    }

    val rewindButton = ImageView(context).apply {
      setImageResource(R.drawable.ic_replay_10)
      contentDescription = "Reculer de 10 secondes"
      setPadding(dp(10), dp(10), dp(10), dp(10))
      layoutParams = LinearLayout.LayoutParams(dp(56), dp(56))
      setOnClickListener {
        val newPos = (videoView.currentPosition - 10000).coerceAtLeast(0)
        videoView.seekTo(newPos)
        resetControlsTimeout()
      }
    }

    playPauseButton.apply {
      setImageResource(R.drawable.ic_pause)
      contentDescription = "Lecture / Pause"
      background = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(0xE6E50914.toInt())
      }
      setPadding(dp(16), dp(16), dp(16), dp(16))
      layoutParams = LinearLayout.LayoutParams(dp(72), dp(72)).apply {
        marginStart = dp(32)
        marginEnd = dp(32)
      }
      setOnClickListener {
        if (videoView.isPlaying) {
          videoView.pause()
        } else {
          videoView.start()
        }
        updatePlayPauseIcon()
        resetControlsTimeout()
      }
    }

    val forwardButton = ImageView(context).apply {
      setImageResource(R.drawable.ic_forward_10)
      contentDescription = "Avancer de 10 secondes"
      setPadding(dp(10), dp(10), dp(10), dp(10))
      layoutParams = LinearLayout.LayoutParams(dp(56), dp(56))
      setOnClickListener {
        val newPos = (videoView.currentPosition + 10000).coerceAtMost(videoView.duration)
        videoView.seekTo(newPos)
        resetControlsTimeout()
      }
    }

    centerLayout.addView(rewindButton)
    centerLayout.addView(playPauseButton)
    centerLayout.addView(forwardButton)

    // Bottom Bar (Current time, SeekBar, Total time, Fullscreen icon)
    val bottomBar = LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
      background = GradientDrawable(
        GradientDrawable.Orientation.BOTTOM_TOP,
        intArrayOf(0xDD000000.toInt(), 0x00000000)
      )
      setPadding(dp(16), dp(16), dp(16), dp(20))
      layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM)
    }

    val progressRow = LinearLayout(context).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER_VERTICAL
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }

    currentTimeView.apply {
      text = "00:00"
      setTextColor(0xFFCCCCCC.toInt())
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
      layoutParams = LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
    }

    seekBar.apply {
      layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f).apply {
        marginStart = dp(8)
        marginEnd = dp(8)
      }
      setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
          if (fromUser) {
            currentTimeView.text = formatTime(progress)
          }
        }

        override fun onStartTrackingTouch(sb: SeekBar?) {
          isSeeking = true
          handler.removeCallbacks(hideControlsRunnable)
        }

        override fun onStopTrackingTouch(sb: SeekBar?) {
          sb?.let {
            videoView.seekTo(it.progress)
          }
          isSeeking = false
          resetControlsTimeout()
        }
      })
    }

    totalTimeView.apply {
      text = if (mediaItem.isLive) "LIVE" else "00:00"
      setTextColor(0xFFCCCCCC.toInt())
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
      layoutParams = LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
    }

    progressRow.addView(currentTimeView)
    progressRow.addView(seekBar)
    progressRow.addView(totalTimeView)

    bottomBar.addView(progressRow)

    controlsOverlay.addView(topBar)
    controlsOverlay.addView(centerLayout)
    controlsOverlay.addView(bottomBar)
  }

  private fun startLoadingVideo() {
    videoView.setVideoURI(Uri.parse(mediaItem.videoUrl))
    videoView.requestFocus()
  }

  private fun updatePlayPauseIcon() {
    if (videoView.isPlaying) {
      playPauseButton.setImageResource(R.drawable.ic_pause)
    } else {
      playPauseButton.setImageResource(R.drawable.ic_play)
    }
  }

  private fun toggleControls() {
    setControlsVisibility(!isControlsVisible)
  }

  private fun setControlsVisibility(visible: Boolean) {
    isControlsVisible = visible
    controlsOverlay.visibility = if (visible) VISIBLE else GONE
    if (visible) {
      resetControlsTimeout()
    } else {
      handler.removeCallbacks(hideControlsRunnable)
    }
  }

  private fun resetControlsTimeout() {
    handler.removeCallbacks(hideControlsRunnable)
    handler.postDelayed(hideControlsRunnable, 4000)
  }

  private fun formatTime(ms: Int): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
  }

  fun pause() {
    if (videoView.isPlaying) {
      videoView.pause()
      updatePlayPauseIcon()
    }
  }

  fun resume() {
    if (!videoView.isPlaying && videoView.currentPosition > 0) {
      videoView.start()
      updatePlayPauseIcon()
    }
  }

  fun release() {
    handler.removeCallbacksAndMessages(null)
    onProgressUpdate(videoView.currentPosition)
    videoView.stopPlayback()
  }

  private fun dp(value: Int): Int =
    TypedValue.applyDimension(
      TypedValue.COMPLEX_UNIT_DIP,
      value.toFloat(),
      resources.displayMetrics
    ).toInt()
}
