package com.example.festival.verify

import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.facesdk.facerecognitionsdk.kit.FaceEngine
import com.facesdk.facerecognitionsdk.kit.ImageUtils

class MainActivity : AppCompatActivity() {
    private var reference: Bitmap? = null
    private var live: Bitmap? = null
    private val status by lazy { label("Pick a reference photo and a live photo.") }

    private val pickReference = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { reference = ImageUtils.decodeUri(this, it); runIfReady() }
    }
    private val pickLive = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { live = ImageUtils.decodeUri(this, it); runIfReady() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(
            screen(
                label("Festival wristband"),
                button("Reference photo") { pickReference.launch("image/*") },
                button("Live photo") { pickLive.launch("image/*") },
                status,
            )
        )
    }

    private fun runIfReady() {
        val a = reference ?: return
        val b = live ?: return
        status.text = "Checking..."
        FaceEngine.worker.execute {
            val text = when (val r = Verifier.verify(a, b)) {
                is Verifier.Result.Pass -> "PASS  match %.2f  liveness %.2f".format(r.similarity, r.liveness)
                is Verifier.Result.Fail -> "FAIL  ${r.reason}"
            }
            runOnUiThread { status.text = text }
        }
    }
}
