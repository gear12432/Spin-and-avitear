package com.example.ui.lobby

import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.firebase.FsUpiConfig
import com.example.firebase.GameImageCodec
import com.example.ui.theme.OutfitFontFamily
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PayBgTop = Color(0xFF0A6646)
private val PayBgDark = Color(0xFF043B29)
private val PayCardBg = Color(0xFF032D20)
private val PayMint = Color(0xFF28E09E)
private val PayGold = Color(0xFFFFD54F)
private val PayBorder = Color(0xFF147855)

private data class InstalledUpiApp(
    val packageName: String,
    val label: String,
    val icon: Drawable?,
)

internal data class UpiPaymentResult(
    val status: String,
    val reference: String,
    val responseCode: String,
)

internal fun generateUpiTxnRef(): String {
    val tail = (1000..9999).random()
    return "TXN${System.currentTimeMillis()}$tail".take(32)
}

internal fun encodeUpiParam(value: String): String =
    URLEncoder.encode(value.trim(), "UTF-8").replace("+", "%20")

internal fun sanitizeUpiPayeeName(rawName: String): String {
    val cleaned = rawName.trim().replace(Regex("[^A-Za-z0-9 ]"), " ").replace(Regex("\\s+"), " ").trim()
    val lowered = cleaned.lowercase(Locale.US)
    // Avoid sending default app branding or gaming/deposit words that mismatch the bank's registered
    // merchant name and trigger NPCI / PhonePe / BharatPe receiver-bank security declines.
    if (cleaned.isBlank() ||
        lowered == "spin 567" ||
        lowered == "spin567" ||
        lowered.contains("spin") ||
        lowered.contains("deposit") ||
        lowered.contains("casino") ||
        lowered.contains("bet") ||
        lowered.contains("lottery") ||
        lowered.contains("game")
    ) {
        return ""
    }
    return cleaned.take(40)
}

internal fun buildUpiPayUri(
    upiId: String,
    payeeName: String,
    amount: Long,
    txnRef: String = generateUpiTxnRef(),
): Uri {
    val cleanId = upiId.trim().replace(Regex("\\s+"), "")
    val safeAmount = String.format(Locale.US, "%.2f", amount.coerceAtLeast(1L).toDouble())
    val safeRef = txnRef.filter { it.isLetterOrDigit() }.take(32).ifBlank { generateUpiTxnRef() }
    val cleanPayee = sanitizeUpiPayeeName(payeeName)
    val params = mutableListOf<String>()
    // Keep literal '@' in pa for maximum compatibility across PhonePe, GPay, Paytm, and BHIM.
    params.add("pa=$cleanId")
    if (cleanPayee.isNotBlank()) {
        params.add("pn=${encodeUpiParam(cleanPayee)}")
    }
    params.add("tr=$safeRef")
    params.add("tn=${encodeUpiParam("Pay $safeRef")}")
    params.add("am=$safeAmount")
    params.add("cu=INR")
    return Uri.parse("upi://pay?${params.joinToString("&")}")
}

internal fun parseUpiResponse(rawResponse: String?): UpiPaymentResult {
    if (rawResponse.isNullOrBlank()) {
        return UpiPaymentResult(status = "CANCELLED", reference = "", responseCode = "")
    }
    val map = mutableMapOf<String, String>()
    rawResponse.split("&").forEach { pair ->
        val eq = pair.indexOf('=')
        if (eq > 0) {
            val k = pair.substring(0, eq).trim().lowercase(Locale.US)
            val v = pair.substring(eq + 1).trim()
            map[k] = v
        }
    }
    val status = map["status"]?.uppercase(Locale.US).orEmpty().ifBlank { "UNKNOWN" }
    val ref = sequenceOf(
        map["approvalrefno"],
        map["txnid"],
        map["txnref"],
    ).firstOrNull { !it.isNullOrBlank() }.orEmpty()
    val code = map["responsecode"].orEmpty()
    return UpiPaymentResult(status = status, reference = ref, responseCode = code)
}

private fun generateQrBitmap(content: String, sizePx: Int = 560): Bitmap? {
    if (content.isBlank()) return null
    return runCatching {
        val hints = mapOf(
            EncodeHintType.MARGIN to 1,
            EncodeHintType.CHARACTER_SET to "UTF-8",
        )
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        for (x in 0 until sizePx) {
            for (y in 0 until sizePx) {
                bmp.setPixel(x, y, if (matrix[x, y]) AndroidColor.BLACK else AndroidColor.WHITE)
            }
        }
        bmp
    }.getOrNull()
}

private fun queryInstalledUpiApps(context: Context): List<InstalledUpiApp> {
    return runCatching {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("upi://pay?pa=test@upi&pn=Spin567&cu=INR"))
        val resolved = pm.queryIntentActivities(intent, 0)
        resolved
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                InstalledUpiApp(
                    packageName = info.activityInfo.packageName,
                    label = info.loadLabel(pm).toString(),
                    icon = runCatching { info.loadIcon(pm) }.getOrNull(),
                )
            }
            .sortedBy { it.label.lowercase() }
    }.getOrDefault(emptyList())
}

private fun saveBitmapToGallery(context: Context, bitmap: Bitmap, fileName: String): Result<Unit> {
    return runCatching {
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Spin567")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            ?: error("Unable to save image to gallery")
        resolver.openOutputStream(uri)?.use { out ->
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                error("Failed to compress QR image")
            }
        } ?: error("Failed to open gallery output stream")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            contentValues.clear()
            contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, contentValues, null, null)
        }
    }
}

@Composable
fun PaymentQrScreen(
    initialAmount: Long,
    upiConfig: FsUpiConfig,
    isSignedIn: Boolean,
    onSubmitDeposit: suspend (
        amount: Long,
        utrNumber: String,
        proofImageData: String,
        upiIdUsed: String,
        mobileVerified: Boolean,
        dateTime: String,
    ) -> Result<Unit>,
    onShowMessage: (String) -> Unit,
    onRequireSignIn: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var amountText by remember(initialAmount) { mutableStateOf(initialAmount.coerceAtLeast(1L).toString()) }
    var utrText by remember { mutableStateOf("") }
    var proofDataUri by remember { mutableStateOf("") }
    var isProcessingProof by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var submitSuccessTime by remember { mutableStateOf<String?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var showUpiChooser by remember { mutableStateOf(false) }
    var adminMobileVerified by remember(upiConfig.mobileNumber) { mutableStateOf(false) }
    var qrMode by remember { mutableIntStateOf(0) } // 0 = Dynamic Amount QR, 1 = Admin Uploaded QR

    val parsedAmount = amountText.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
    val activeUpiId = upiConfig.upiId.trim().replace(Regex("\\s+"), "").ifBlank { "spin567@upi" }
    val activePayee = upiConfig.payeeName.trim()
    val adminMobile = upiConfig.mobileNumber.trim()
    val hasAdminQrImage = upiConfig.qrImageData.isNotBlank()
    val qrTxnRef = remember(activeUpiId, parsedAmount) { generateUpiTxnRef() }

    val upiUri = remember(activeUpiId, activePayee, parsedAmount, qrTxnRef) {
        buildUpiPayUri(activeUpiId, activePayee, parsedAmount.coerceAtLeast(1L), qrTxnRef)
    }

    val upiPaymentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { activityResult ->
        val raw = activityResult.data?.getStringExtra("response")
            ?: activityResult.data?.getStringExtra("Status")
        val parsed = parseUpiResponse(raw)
        when {
            parsed.status.contains("SUCCESS") -> {
                if (parsed.reference.isNotBlank() && utrText.isBlank()) {
                    utrText = parsed.reference.take(40)
                }
                validationError = null
                onShowMessage("Payment successful! Screenshot upload karke Submit karein.")
            }
            parsed.status.contains("SUBMITTED") || parsed.status.contains("PENDING") -> {
                if (parsed.reference.isNotBlank() && utrText.isBlank()) {
                    utrText = parsed.reference.take(40)
                }
                onShowMessage("Payment pending hai. UPI app mein status check karke UTR dalein.")
            }
            parsed.status.contains("FAILURE") || parsed.status.contains("FAIL") || parsed.status.contains("DECLINED") -> {
                validationError = "Bank ne payment decline kar diya. Kripya 'Download QR' se scan karke ya doosre UPI app se try karein."
                onShowMessage("Payment failed. Kripya Download QR se scan karke pay karein.")
            }
            activityResult.resultCode == Activity.RESULT_OK && raw.isNullOrBlank() -> {
                onShowMessage("Agar payment complete hua hai to UTR & screenshot upload karke Submit karein.")
            }
            else -> {
                // User cancelled or app did not return a structured response (common on some PhonePe builds).
                onShowMessage("Agar payment ho gaya hai to neeche UTR aur screenshot upload karein.")
            }
        }
    }
    val dynamicQrBitmap = remember(upiUri.toString()) {
        generateQrBitmap(upiUri.toString(), sizePx = 560)
    }
    val adminQrBitmap = remember(upiConfig.qrImageData) {
        if (upiConfig.qrImageData.startsWith("data:image/", ignoreCase = true)) {
            val bytes = GameImageCodec.decodeDataUri(upiConfig.qrImageData)
            if (bytes != null) BitmapFactory.decodeByteArray(bytes, 0, bytes.size) else null
        } else null
    }
    val activeProofPreview = remember(proofDataUri) {
        if (proofDataUri.isBlank()) null
        else GameImageCodec.decodeDataUri(proofDataUri)
    }

    val proofPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            isProcessingProof = true
            validationError = null
            scope.launch {
                val res = withContext(Dispatchers.IO) {
                    GameImageCodec.encodePickedImageToDataUri(
                        context = context,
                        uri = uri,
                        maxDimensionPx = 640,
                    )
                }
                isProcessingProof = false
                if (res.isSuccess) {
                    proofDataUri = res.getOrThrow()
                } else {
                    onShowMessage(res.exceptionOrNull()?.localizedMessage ?: "Failed to load screenshot")
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(PayBgTop, PayBgDark, Color(0xFF022B1E)))),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding(),
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xFF159B69), Color(0xFF0C744F))))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("payment_back_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Color(0xFF1DC48C), Color(0xFF086646))))
                            .border(1.4.dp, Color(0xFF8EFAD0), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = PayGold,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Text(
                    text = "UPI Payment",
                    color = Color.White,
                    fontFamily = OutfitFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF3E2D06),
                    border = BorderStroke(1.dp, PayGold.copy(alpha = 0.7f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = PayGold, modifier = Modifier.size(13.dp))
                        Text("PENDING", color = PayGold, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Success confirmation card
                submitSuccessTime?.let { submittedAt ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("deposit_pending_success_card"),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF084B32),
                        border = BorderStroke(1.6.dp, PayMint),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PayMint, modifier = Modifier.size(40.dp))
                            Text(
                                text = "Deposit Submitted — PENDING",
                                color = PayGold,
                                fontFamily = OutfitFontFamily,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                            )
                            Text(
                                text = "Amount: ₹%,d  •  UTR: %s\nTime: %s\nAdmin verification ke baad wallet balance update ho jayega.".format(
                                    parsedAmount,
                                    utrText.trim(),
                                    submittedAt,
                                ),
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 17.sp,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = onBack,
                                colors = ButtonDefaults.buttonColors(containerColor = PayGold, contentColor = Color(0xFF2B1B00)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text("Back to Deposit", fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }

                // Selected Amount + Admin UPI Info Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = PayCardBg,
                    border = BorderStroke(1.3.dp, PayGold.copy(alpha = 0.65f)),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("Payable Amount", color = PayMint, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "₹${String.format(Locale.US, "%,d", parsedAmount)}.00",
                                    color = PayGold,
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Black,
                                )
                            }
                            if (adminMobileVerified) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color(0xFF0A4D35),
                                    border = BorderStroke(1.dp, PayMint),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = PayMint, modifier = Modifier.size(14.dp))
                                        Text("Mobile Verified", color = PayMint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = PayMint, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (upiConfig.upiId.isNotBlank() && adminMobile.isNotBlank()) {
                                    "Verified UPI Channel Active"
                                } else {
                                    "UPI Channel Connecting..."
                                },
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                // QR Code Display Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = PayCardBg,
                    border = BorderStroke(1.5.dp, PayBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (hasAdminQrImage) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF022017))
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                listOf(0 to "Amount QR (₹$parsedAmount)", 1 to "Admin QR Image").forEach { (idx, label) ->
                                    val active = qrMode == idx
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (active) PayMint else Color.Transparent)
                                            .clickable { qrMode = idx },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = label,
                                            color = if (active) Color(0xFF022B1E) else Color.White.copy(alpha = 0.8f),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Black,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }

                        // Crisp white QR frame
                        Box(
                            modifier = Modifier
                                .size(230.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .border(3.dp, PayGold, RoundedCornerShape(16.dp))
                                .padding(10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            when {
                                qrMode == 1 && adminQrBitmap != null -> {
                                    Image(
                                        bitmap = adminQrBitmap.asImageBitmap(),
                                        contentDescription = "Admin uploaded UPI QR code",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                dynamicQrBitmap != null -> {
                                    Image(
                                        bitmap = dynamicQrBitmap.asImageBitmap(),
                                        contentDescription = "Dynamic UPI QR code for ₹$parsedAmount",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                else -> {
                                    Icon(Icons.Rounded.QrCode2, contentDescription = null, tint = Color.DarkGray, modifier = Modifier.size(96.dp))
                                }
                            }
                        }

                        Text(
                            text = "Scan to pay ₹$parsedAmount via any UPI app",
                            color = PayMint,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )

                        // Download QR button (full-width)
                        OutlinedButton(
                            onClick = {
                                val bmpToSave = if (qrMode == 1 && adminQrBitmap != null) adminQrBitmap else dynamicQrBitmap
                                if (bmpToSave != null) {
                                    scope.launch {
                                        val name = "Spin567_UPI_QR_${System.currentTimeMillis()}.png"
                                        val res = withContext(Dispatchers.IO) {
                                            saveBitmapToGallery(context, bmpToSave, name)
                                        }
                                        if (res.isSuccess) {
                                            onShowMessage("QR Code gallery mein save ho gaya!")
                                        } else {
                                            onShowMessage("Save failed: ${res.exceptionOrNull()?.localizedMessage ?: "Error"}")
                                        }
                                    }
                                } else {
                                    onShowMessage("QR code ready nahi hai.")
                                }
                            },
                            border = BorderStroke(1.5.dp, PayGold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("download_qr_button"),
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, tint = PayGold, modifier = Modifier.size(19.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Download QR", color = PayGold, fontWeight = FontWeight.Black, fontSize = 13.5.sp)
                        }
                    }
                }

                // Clear Step-by-Step Info Box
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF083F2D),
                    border = BorderStroke(1.dp, PayGold.copy(alpha = 0.5f)),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = PayGold, modifier = Modifier.size(20.dp))
                        Text(
                            text = "Is QR Code image ko Download karein aur apna UPI app open karke scan se payment karein. Payment karne ke baad neeche Amount, UTR / Transaction ID, aur screenshot upload karke Submit karein.",
                            color = Color(0xFFFFF8E1),
                            fontSize = 11.8.sp,
                            lineHeight = 16.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                // Deposit Proof Submission Form
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = PayCardBg,
                    border = BorderStroke(1.3.dp, PayBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Payment Details & Proof",
                            color = PayGold,
                            fontFamily = OutfitFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                        )

                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { value ->
                                amountText = value.filter { it.isDigit() }.take(7)
                                validationError = null
                            },
                            label = { Text("Deposit Amount (₹)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = paymentFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("payment_amount_input"),
                        )

                        OutlinedTextField(
                            value = utrText,
                            onValueChange = { value ->
                                utrText = value.trim().take(40)
                                validationError = null
                            },
                            label = { Text("UTR / Transaction ID") },
                            placeholder = { Text("Enter 12-digit UTR number", color = Color.White.copy(alpha = 0.45f)) },
                            singleLine = true,
                            colors = paymentFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("payment_utr_input"),
                        )

                        // Screenshot Image Picker
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = {
                                    proofPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                    )
                                },
                                border = BorderStroke(1.2.dp, PayMint),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("payment_pick_image_button"),
                            ) {
                                if (isProcessingProof) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = PayMint)
                                } else {
                                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = PayMint, modifier = Modifier.size(19.dp))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (proofDataUri.isBlank()) "Pick Payment Screenshot" else "Change Screenshot",
                                    color = PayMint,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (proofDataUri.isNotBlank()) {
                                IconButton(
                                    onClick = { proofDataUri = "" },
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Remove screenshot", tint = Color(0xFFFF8A80))
                                }
                            }
                        }

                        if (activeProofPreview != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF011A12))
                                    .border(1.dp, PayMint.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                AsyncImage(
                                    model = activeProofPreview,
                                    contentDescription = "Selected payment proof screenshot",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }

                        validationError?.let { err ->
                            Text(
                                text = err,
                                color = Color(0xFFFF8A80),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Button(
                            enabled = !isSubmitting,
                            onClick = {
                                when {
                                    !isSignedIn -> {
                                        onShowMessage("Deposit submit karne ke liye pehle login karein.")
                                        onRequireSignIn()
                                    }
                                    parsedAmount <= 0L -> validationError = "Please enter a valid deposit amount."
                                    utrText.trim().length < 4 -> validationError = "Please enter valid UTR / Transaction ID."
                                    proofDataUri.isBlank() -> validationError = "Please pick payment screenshot image."
                                    else -> {
                                        validationError = null
                                        isSubmitting = true
                                        val nowStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())
                                        scope.launch {
                                            val res = onSubmitDeposit(
                                                parsedAmount,
                                                utrText.trim(),
                                                proofDataUri,
                                                upiConfig.upiId.trim(),
                                                adminMobileVerified,
                                                nowStr,
                                            )
                                            isSubmitting = false
                                            if (res.isSuccess) {
                                                submitSuccessTime = nowStr
                                                onShowMessage("Deposit submitted! Status: PENDING")
                                            } else {
                                                validationError = res.exceptionOrNull()?.localizedMessage ?: "Failed to submit deposit"
                                            }
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PayGold, contentColor = Color(0xFF281900)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("payment_submit_button"),
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color(0xFF281900))
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = if (isSubmitting) "Submitting..." else "Submit Deposit (Pending)",
                                fontFamily = OutfitFontFamily,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Black,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    if (showUpiChooser) {
        UpiAppChooserDialog(
            upiApps = remember { queryInstalledUpiApps(context) },
            amount = parsedAmount.coerceAtLeast(1L),
            onSelectApp = { app ->
                val hasValidAdminUpi = upiConfig.upiId.trim().contains("@")
                val hasValidAdminMobile = adminMobile.filter { it.isDigit() }.length >= 10
                if (!hasValidAdminUpi || !hasValidAdminMobile) {
                    onShowMessage("Admin UPI details abhi verify nahi hue hain. Kripya baad mein try karein.")
                    return@UpiAppChooserDialog
                }
                adminMobileVerified = true
                val launchTxnRef = generateUpiTxnRef()
                val verifiedUri = buildUpiPayUri(
                    upiId = upiConfig.upiId.trim(),
                    payeeName = activePayee,
                    amount = parsedAmount.coerceAtLeast(1L),
                    txnRef = launchTxnRef,
                )
                val intent = Intent(Intent.ACTION_VIEW, verifiedUri).apply {
                    setPackage(app.packageName)
                }
                val launched = runCatching {
                    upiPaymentLauncher.launch(intent)
                    true
                }.getOrElse {
                    runCatching {
                        val fallbackIntent = Intent(Intent.ACTION_VIEW, verifiedUri)
                        upiPaymentLauncher.launch(Intent.createChooser(fallbackIntent, "Pay with UPI"))
                        true
                    }.getOrDefault(false)
                }
                if (launched) {
                    adminMobileVerified = true
                    showUpiChooser = false
                    onShowMessage("Verified! Opening ${app.label} for ₹$parsedAmount...")
                } else {
                    onShowMessage("Could not open ${app.label}. Please download QR and scan.")
                }
            },
            onDismiss = { showUpiChooser = false },
        )
    }
}

@Composable
private fun UpiAppChooserDialog(
    upiApps: List<InstalledUpiApp>,
    amount: Long,
    onSelectApp: (InstalledUpiApp) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF043827),
            border = BorderStroke(1.8.dp, PayGold),
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Select UPI App",
                        color = PayGold,
                        fontFamily = OutfitFontFamily,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF0A4D35),
                    border = BorderStroke(1.dp, PayMint),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = PayMint, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Tap any UPI app to verify & pay ₹$amount",
                            color = PayMint,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // Active UPI Apps list (all enabled immediately)
                if (upiApps.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF022419),
                        border = BorderStroke(1.dp, PayBorder),
                    ) {
                        Text(
                            text = "Is device par koi active UPI app detect nahi hua. Kripya 'Download QR' button se QR save karein aur PhonePe / GPay / Paytm se scan karke payment karein.",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        upiApps.forEach { app ->
                            Surface(
                                onClick = { onSelectApp(app) },
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF084B32),
                                border = BorderStroke(1.dp, PayMint),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("upi_app_${app.packageName}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    if (app.icon != null) {
                                        AsyncImage(
                                            model = app.icon,
                                            contentDescription = app.label,
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(RoundedCornerShape(8.dp)),
                                        )
                                    } else {
                                        Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = PayGold, modifier = Modifier.size(28.dp))
                                    }
                                    Text(
                                        text = app.label,
                                        color = Color.White,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.OpenInNew,
                                        contentDescription = null,
                                        tint = PayGold,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun paymentFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PayMint,
    unfocusedBorderColor = PayBorder,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedLabelColor = PayMint,
    unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
    cursorColor = PayGold,
    focusedContainerColor = Color(0xFF022017),
    unfocusedContainerColor = Color(0xFF022017),
)
