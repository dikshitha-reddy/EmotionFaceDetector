package com.example.emotionfacedetector

import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import kotlin.math.atan2

object LandmarkUtils {

    fun calculateYaw(landmarks: List<NormalizedLandmark>): Float {
        val leftEye = landmarks[33]
        val rightEye = landmarks[263]

        return atan2(
            rightEye.y() - leftEye.y(),
            rightEye.x() - leftEye.x()
        )
    }
}
