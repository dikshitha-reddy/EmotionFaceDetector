package com.example.emotionfacedetector

import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import kotlin.math.abs

object EmotionUtils {

    fun detectEmotion(lm: List<NormalizedLandmark>): String {

        val eyeOpen = eyeOpenness(lm)
        val mouthOpen = mouthOpenness(lm)
        val browRaise = eyebrowRaise(lm)

        return when {
            mouthOpen > 0.06 && eyeOpen > 0.045 ->
                "Surprised 😲"

            mouthOpen > 0.035 && browRaise > 0.025 ->
                "Happy 😊"

            browRaise < 0.012 ->
                "Angry 😠"

            else ->
                "Neutral 😐"
        }
    }

    private fun eyeOpenness(lm: List<NormalizedLandmark>): Float {
        return abs(lm[159].y() - lm[145].y())
    }

    private fun mouthOpenness(lm: List<NormalizedLandmark>): Float {
        return abs(lm[13].y() - lm[14].y())
    }

    private fun eyebrowRaise(lm: List<NormalizedLandmark>): Float {
        return abs(lm[105].y() - lm[159].y())
    }
}
