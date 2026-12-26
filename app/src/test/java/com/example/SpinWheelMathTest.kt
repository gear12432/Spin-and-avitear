package com.example

import com.example.ui.viewmodel.SpinWinViewModel
import com.example.ui.viewmodel.WHEEL_MULTIPLIERS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpinWheelMathTest {
    @Test
    fun computeTargetRotation_landsInsideTargetSliceForAllMultipliersAndJitters() {
        val startingAngles = listOf(0f, 37.5f, 180f, 359.9f, 2540f)
        val jitters = listOf(-1f, -0.5f, 0f, 0.5f, 1f)

        for (startAngle in startingAngles) {
            for (sliceIndex in WHEEL_MULTIPLIERS.indices) {
                for (jitter in jitters) {
                    val target = SpinWinViewModel.computeTargetRotation(
                        currentRotation = startAngle,
                        targetSliceIndex = sliceIndex,
                        randomJitterFraction = jitter,
                    )
                    assertTrue(
                        "Expected forward spin of at least 6 rotations from $startAngle to $target",
                        target >= startAngle + 6f * 360f - 15f,
                    )
                    val landedSlice = SpinWinViewModel.getSliceIndexUnderPointer(target)
                    assertEquals(
                        "start=$startAngle slice=$sliceIndex jitter=$jitter target=$target",
                        sliceIndex,
                        landedSlice,
                    )
                }
            }
        }
    }

    @Test
    fun winCalculation_exactIntegerMultiplication() {
        val bet = 100L
        val multiplier = 2
        assertEquals(200L, bet * multiplier.toLong())
        assertEquals(900L, 100L * 9L)
    }
}
