package com.example.emotionfacedetector
import android.content.Context
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.*

class FaceAnalyzer(
    private val context: Context,
    private val onEmotionDetected: (String, Int) -> Unit   // 🔹 UPDATED
) : ImageAnalysis.Analyzer {

    private val detector: FaceDetector

    init {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .build()

        detector = FaceDetection.getClient(options)
    }

    @ExperimentalGetImage
    override fun analyze(imageProxy: ImageProxy) {

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val image = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        detector.process(image)
            .addOnSuccessListener { faces ->
                if (faces.isNotEmpty()) {
                    processFace(faces[0])
                }
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

    private fun processFace(face: Face) {

        val smile = face.smilingProbability ?: 0f
        val leftEye = face.leftEyeOpenProbability ?: 0f
        val rightEye = face.rightEyeOpenProbability ?: 0f
        val eyeOpenAvg = (leftEye + rightEye) / 2f

        val headPitch = face.headEulerAngleX

        val emotion = when {

            // 😄 HAPPY
            smile > 0.65 ->
                "Happy 😊"

            // 😲 SURPRISED
            eyeOpenAvg > 0.75 &&
                    smile < 0.80 &&
                    kotlin.math.abs(headPitch) < 8 ->
                "Surprised 😲"

            // 😠 ANGRY (WORKING)
            smile < 0.20 &&
                    eyeOpenAvg in 0.30..0.55 &&
                    headPitch < -6 ->
                "Angry 😠"

            // 😐 NEUTRAL
            else ->
                "Neutral 😐"
        }

        val confidence = calculateConfidence(
            emotion,
            smile,
            eyeOpenAvg,
            headPitch
        )

        onEmotionDetected(emotion, confidence)   // 🔹 UPDATED
    }

    // 🔹 NEW FUNCTION
    private fun calculateConfidence(
        emotion: String,
        smile: Float,
        eyeOpen: Float,
        headPitch: Float
    ): Int {

        return when (emotion) {

            "Happy 😊" ->
                (smile * 100).toInt().coerceIn(0, 100)

            "Surprised 😲" ->
                (((eyeOpen - 0.75f) / 0.25f) * 100)
                    .toInt()
                    .coerceIn(0, 100)

            "Angry 😠" ->
                (((0.55f - eyeOpen) / 0.30f) * 100)
                    .toInt()
                    .coerceIn(0, 100)

            else -> 50   // Neutral
        }
    }
}
