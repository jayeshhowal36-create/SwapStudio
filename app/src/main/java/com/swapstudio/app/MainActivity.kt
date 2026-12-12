package com.swapstudio.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Bitmap
import android.graphics.Typeface
import android.media.MediaMetadataRetriever
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.android.gms.tasks.Tasks
import java.util.concurrent.Executors

class MainActivity : Activity() {

    private lateinit var status: TextView
    private val IMAGE_REQUEST = 101
    private val VIDEO_REQUEST = 102
    private var selectedVideo: Uri? = null
    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(30, 30, 30, 30)

        val title = TextView(this)
        title.text = "SwapStudio"
        title.textSize = 30f
        title.typeface = Typeface.DEFAULT_BOLD
        title.gravity = Gravity.CENTER

        val subtitle = TextView(this)
        subtitle.text = "Offline Media Studio"
        subtitle.textSize = 17f
        subtitle.gravity = Gravity.CENTER

        status = TextView(this)
        status.text = "Select a photo or video"
        status.textSize = 16f
        status.gravity = Gravity.CENTER

        val photoButton = Button(this)
        photoButton.text = "Select Reference Photo"
        photoButton.setOnClickListener { selectImage() }

        val videoButton = Button(this)
        videoButton.text = "Select Video"
        videoButton.setOnClickListener { selectVideo() }

        val scanButton = Button(this)
        scanButton.text = "Scan Video Faces"
        scanButton.setOnClickListener { scanVideo() }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(photoButton)
        layout.addView(videoButton)
        layout.addView(scanButton)
        layout.addView(status)

        setContentView(layout)
    }

    private fun selectImage() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
        intent.type = "image/*"
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        startActivityForResult(intent, IMAGE_REQUEST)
    }

    private fun selectVideo() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
        intent.type = "video/*"
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        startActivityForResult(intent, VIDEO_REQUEST)
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != RESULT_OK) return
        val uri = data?.data ?: return

        when (requestCode) {
            IMAGE_REQUEST -> detectFaces(uri)
            VIDEO_REQUEST -> {
                selectedVideo = uri
                status.text = "Video selected. Tap Scan Video Faces."
                Toast.makeText(
                    this,
                    "Video selected successfully",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun detectFaces(uri: Uri) {
        status.text = "Checking photo..."

        try {
            val image = InputImage.fromFilePath(this, uri)

            val options = FaceDetectorOptions.Builder()
                .setPerformanceMode(
                    FaceDetectorOptions.PERFORMANCE_MODE_FAST
                )
                .build()

            val detector = FaceDetection.getClient(options)

            detector.process(image)
                .addOnSuccessListener { faces ->
                    status.text = "Photo checked. Faces detected: ${faces.size}"
                }
                .addOnFailureListener {
                    status.text = "Could not check photo"
                }
        } catch (e: Exception) {
            status.text = "Unable to open photo"
        }
    }

    private fun scanVideo() {
        val uri = selectedVideo

        if (uri == null) {
            status.text = "First select a video"
            return
        }

        status.text = "Scanning video frames..."

        executor.execute {
            var retriever: MediaMetadataRetriever? = null

            try {
                retriever = MediaMetadataRetriever()
                retriever.setDataSource(this, uri)

                val durationText = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_DURATION
                )

                val durationMs = durationText?.toLongOrNull() ?: 0L

                if (durationMs <= 0L) {
                    runOnUiThread {
                        status.text = "Could not read video duration"
                    }
                    return@execute
                }

                val detector = FaceDetection.getClient(
                    FaceDetectorOptions.Builder()
                        .setPerformanceMode(
                            FaceDetectorOptions.PERFORMANCE_MODE_FAST
                        )
                        .build()
                )

                var totalFaces = 0
                var framesChecked = 0

                val frameCount = 8

                for (i in 0 until frameCount) {
                    val timeMs = (durationMs * i) / frameCount
                    val bitmap: Bitmap? = retriever.getFrameAtTime(
                        timeMs * 1000,
                        MediaMetadataRetriever.OPTION_CLOSEST
                    )

                    if (bitmap != null) {
                        val image = InputImage.fromBitmap(bitmap, 0)
                        val faces = Tasks.await(detector.process(image))
                        totalFaces += faces.size
                        framesChecked++
                        bitmap.recycle()
                    }
                }

                detector.close()

                runOnUiThread {
                    status.text =
                        "Scan complete!\nFrames checked: $framesChecked\nFaces found across frames: $totalFaces"
                }

            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "Video scan failed. Try another video."
                }
            } finally {
                retriever?.release()
            }
        }
    }
}
