package com.example.firebase

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.annotation.DrawableRes
import com.example.R
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Shared codec & fallback resolver for real-time game images managed by Admin in Cloud Firestore.
 * Supports both https:// image URLs and compact resized Base64 data URIs (<= 180 KB).
 */
object GameImageCodec {

    private const val MAX_BASE64_RAW_BYTES = 180 * 1024 // ~240 KB Base64 text, well under 350 KB rule cap

    fun resolveModel(imageUrl: String?, @DrawableRes fallbackRes: Int): Any {
        val clean = imageUrl?.trim().orEmpty()
        if (clean.isEmpty()) return fallbackRes
        if (clean.startsWith("data:image/", ignoreCase = true)) {
            return decodeDataUri(clean) ?: fallbackRes
        }
        return clean
    }

    fun decodeDataUri(dataUri: String): ByteArray? {
        return try {
            val commaIndex = dataUri.indexOf(',')
            if (commaIndex == -1) return null
            val base64Part = dataUri.substring(commaIndex + 1)
            Base64.decode(base64Part, Base64.DEFAULT)
        } catch (_: Exception) {
            null
        }
    }

    fun encodePickedImageToDataUri(
        context: Context,
        uri: Uri,
        maxDimensionPx: Int = 360,
    ): Result<String> {
        return try {
            val resolver = context.contentResolver
            val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return Result.failure(IllegalStateException("Unable to read selected image."))

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return Result.failure(IllegalArgumentException("Selected file is not a valid image."))
            }

            var sampleSize = 1
            while (max(bounds.outWidth / sampleSize, bounds.outHeight / sampleSize) > maxDimensionPx * 2) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
                ?: return Result.failure(IllegalStateException("Could not decode image."))

            var activeBitmap = scaleDownIfNeeded(decoded, maxDimensionPx)
            if (activeBitmap !== decoded) decoded.recycle()

            var jpegBytes = ByteArray(0)
            val out = ByteArrayOutputStream()
            var currentMaxDim = max(activeBitmap.width, activeBitmap.height)

            while (true) {
                var quality = 82
                do {
                    out.reset()
                    activeBitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
                    jpegBytes = out.toByteArray()
                    quality -= 12
                } while (jpegBytes.size > MAX_BASE64_RAW_BYTES && quality >= 30)

                if (jpegBytes.size <= MAX_BASE64_RAW_BYTES || currentMaxDim <= 240) {
                    break
                }
                val nextDim = (currentMaxDim * 0.72f).roundToInt().coerceAtLeast(240)
                val smaller = scaleDownIfNeeded(activeBitmap, nextDim)
                if (smaller === activeBitmap) break
                activeBitmap.recycle()
                activeBitmap = smaller
                currentMaxDim = max(activeBitmap.width, activeBitmap.height)
            }
            activeBitmap.recycle()

            if (jpegBytes.size > MAX_BASE64_RAW_BYTES) {
                return Result.failure(
                    IllegalArgumentException("Image is too large even after compression. Try a smaller photo or URL."),
                )
            }

            val encoded = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
            Result.success("data:image/jpeg;base64,$encoded")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val targetW = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
        val targetH = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    fun isAviatorGame(rawId: String, title: String = ""): Boolean {
        val idNorm = rawId.trim().lowercase()
        val titleNorm = title.trim().lowercase()
        val combined = "$idNorm $titleNorm"
        return "aviator" in combined ||
            "avtear" in combined ||
            "aviater" in combined ||
            "avitor" in combined ||
            "avietor" in combined
    }

    fun isPukarOrDiamond777Game(rawId: String, title: String = ""): Boolean {
        if (isAndarBaharGame(rawId, title) ||
            isLotteryGame(rawId, title) ||
            isColorGame(rawId, title) ||
            isTeenPattiGame(rawId, title) ||
            isAviatorGame(rawId, title)
        ) {
            return false
        }
        val idNorm = rawId.trim().lowercase()
        val titleNorm = title.trim().lowercase()
        val combined = "$idNorm $titleNorm"
        return "pukar" in combined ||
            "pukaar" in combined ||
            "pookar" in combined ||
            "poker" in combined ||
            "slots_777" in combined ||
            "diamond" in combined ||
            "777" in combined
    }

    fun isTeenPattiGame(rawId: String, title: String = ""): Boolean {
        if (isAndarBaharGame(rawId, title) || isLotteryGame(rawId, title)) return false
        val idNorm = rawId.trim().lowercase()
        val titleNorm = title.trim().lowercase()
        val combined = "$idNorm $titleNorm"
        return "teen patti" in combined ||
            "teen_patti" in combined ||
            "teenpatti" in combined ||
            "tin patti" in combined ||
            "3 patti" in combined
    }

    fun isColorGame(rawId: String, title: String = ""): Boolean {
        if (isAndarBaharGame(rawId, title) || isLotteryGame(rawId, title)) return false
        val idNorm = rawId.trim().lowercase()
        val titleNorm = title.trim().lowercase()
        val combined = "$idNorm $titleNorm"
        return "color" in combined ||
            "colour" in combined ||
            "colorgame" in combined ||
            "color_game" in combined
    }

    fun isAndarBaharGame(rawId: String, title: String = ""): Boolean {
        val idNorm = rawId.trim().lowercase()
        val titleNorm = title.trim().lowercase()
        val combined = "$idNorm $titleNorm"
        return "andar" in combined ||
            "andhar" in combined ||
            "ander" in combined ||
            "adhar" in combined ||
            "adhaar" in combined ||
            "bahar" in combined ||
            "baher" in combined ||
            "bahr" in combined ||
            "bhahar" in combined ||
            "अंदर" in combined ||
            "बाहर" in combined
    }

    private val LOTTERY_WORD_REGEX = Regex("\\bl[oa]t{1,2}[aeio]{0,2}r[aeioy]{0,3}\\b")

    fun isLotteryGame(rawId: String, title: String = "", category: String = ""): Boolean {
        if (isAndarBaharGame(rawId, title)) return false
        val idNorm = rawId.trim().lowercase().replace('_', ' ').replace('-', ' ')
        val titleNorm = title.trim().lowercase().replace('_', ' ').replace('-', ' ')
        val catNorm = category.trim().lowercase()
        val combined = "$idNorm $titleNorm"
        return "lottery" in combined ||
            "lottarey" in combined ||
            "lotarey" in combined ||
            "lotterey" in combined ||
            "lottorey" in combined ||
            "lotorey" in combined ||
            "lotto" in combined ||
            "lottary" in combined ||
            "lottrey" in combined ||
            "lottry" in combined ||
            "lotery" in combined ||
            "loteri" in combined ||
            "loteery" in combined ||
            "lattery" in combined ||
            "latry" in combined ||
            "lotry" in combined ||
            "lotri" in combined ||
            "lottri" in combined ||
            "lotari" in combined ||
            "lottari" in combined ||
            "lottar" in combined ||
            "lucky draw" in combined ||
            "luckydraw" in combined ||
            "लॉटरी" in combined ||
            "लोटरी" in combined ||
            "लोट्टरी" in combined ||
            "লটারি" in combined ||
            "লটরি" in combined ||
            "লটারী" in combined ||
            "lotto" in catNorm ||
            "lottery" in catNorm ||
            "lottarey" in catNorm ||
            "lottary" in catNorm ||
            "lottry" in catNorm ||
            LOTTERY_WORD_REGEX.containsMatchIn(combined)
    }

    @DrawableRes
    fun defaultDrawableForGame(gameId: String, title: String = "", category: String = ""): Int {
        if (isAndarBaharGame(gameId, title)) return R.drawable.bg_andar_bahar
        if (isLotteryGame(gameId, title, category)) return R.drawable.img_game_lottery
        if (isAviatorGame(gameId, title)) return R.drawable.img_aviator_banner
        if (isTeenPattiGame(gameId, title)) return R.drawable.img_game_teen_patti
        if (isColorGame(gameId, title)) return R.drawable.img_game_lotus
        if (isPukarOrDiamond777Game(gameId, title)) return R.drawable.img_game_777
        return when (gameId) {
            "spin_game" -> R.drawable.img_game_spin
            "lottery_game" -> R.drawable.img_game_lottery
            "teen_patti", "teen_patti_game" -> R.drawable.img_game_teen_patti
            "slots_777", "slots_777_game" -> R.drawable.img_game_777
            "lotus_game" -> R.drawable.img_game_lotus
            "andar_bahar", "andar_bahar_game" -> R.drawable.bg_andar_bahar
            "aviator", "aviator_game" -> R.drawable.img_aviator_banner
            "jono_jammer" -> R.drawable.img_jono_jammer
            "cappadocia" -> R.drawable.img_cappadocia_balloons
            "jackpot_lotto" -> R.drawable.img_jackpot_machine
            else -> R.drawable.img_game_spin
        }
    }

    fun canonicalGameId(rawId: String): String {
        val clean = rawId.trim()
        val lower = clean.lowercase()
        if (isAndarBaharGame(clean, "")) {
            return "andar_bahar"
        }
        if (isLotteryGame(clean, "")) {
            return "lottery_game"
        }
        if (lower.startsWith("aviator") || lower.startsWith("avtear")) {
            return "aviator"
        }
        return when (clean) {
            "teen_patti_game" -> "teen_patti"
            "slots_777_game" -> "slots_777"
            "aviator_game" -> "aviator"
            "color_game_id" -> "color_game"
            "andar_bahar_game", "adhar_bahar" -> "andar_bahar"
            else -> clean
        }
    }
}
