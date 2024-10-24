package com.example.festival.verify

import android.graphics.Bitmap
import com.facesdk.facerecognitionsdk.kit.DetectedFace
import com.facesdk.facerecognitionsdk.kit.FaceDetectionParam
import com.facesdk.facerecognitionsdk.kit.FaceDetector
import com.facesdk.facerecognitionsdk.kit.FaceEngine

/** 1:1 check for one guest. Call from a background thread. */
object Verifier {
    sealed interface Result {
        data class Pass(val similarity: Float, val liveness: Float) : Result
        data class Fail(val reason: String) : Result
    }

    private class Read(val face: DetectedFace, val template: ByteArray)

    fun verify(reference: Bitmap, live: Bitmap): Result {
        if (!FaceEngine.isReady()) return Result.Fail("engine not ready: ${FaceEngine.stateMessage()}")

        val ref = read(reference) ?: return Result.Fail("need exactly one clear face in the reference photo")
        val now = read(live) ?: return Result.Fail("need exactly one clear face in the live photo")

        // liveness first: a spoof should never get as far as a similarity score
        val liveness = now.face.livenessScore
        if (!Policy.limits.isLive(liveness)) {
            return Result.Fail("liveness %.2f is under %.2f".format(liveness, Policy.LIVENESS))
        }

        val similarity = FaceDetector.similarity(ref.template, now.template)
        return if (Policy.limits.matches(similarity)) {
            Result.Pass(similarity, liveness)
        } else {
            Result.Fail("similarity %.2f is under %.2f".format(similarity, Policy.MATCH))
        }
    }

    private fun read(bitmap: Bitmap): Read? {
        val face = FaceDetector.detect(bitmap, FaceDetectionParam.allAttributes()).singleOrNull() ?: return null
        val template = FaceDetector.template(bitmap, face) ?: return null
        return Read(face, template)
    }
}
