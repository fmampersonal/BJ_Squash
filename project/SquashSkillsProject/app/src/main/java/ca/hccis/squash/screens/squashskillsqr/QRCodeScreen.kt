/**
 * BusPassCard.kt
 *
 * Description: Enhanced the GetInformationForm with additional fields for address, city, preferred route,
 * rural route validity, length of pass, and start date, with error handling and validation for each.
 *
 * @Author: Anthony Odu
 * @Date: 2025-01-11
 */
package ca.hccis.squash.screens.squashskillsqr

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ca.hccis.squash.utility.Dimensions
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import ca.hccis.squash.entity.SkillsAssessmentSquashTechnical
import ca.hccis.squash.network.ApiConfig
import com.google.gson.Gson
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder


/**
 * Composable function to display qr codes
 *
 * @param paddingValues Optional padding values to be applied to the form.
 */
@Composable
fun QRCodeScreen(
    paddingValues: PaddingValues,
    assessment: SkillsAssessmentSquashTechnical? = null
) {

    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var qrBitmapUrl by remember { mutableStateOf<Bitmap?>(null) }

    Column( modifier = Modifier
        .padding(paddingValues)
        .fillMaxWidth()
        .padding(Dimensions.space16)
    ) {
        qrBitmap = assessment?.let { generateQRCode(it) }

        Spacer(modifier = Modifier.height(16.dp))

        qrBitmap?.let {
            Image(bitmap = it.asImageBitmap(), contentDescription = "Assessment QR Code")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (assessment != null) {
            qrBitmap = assessment.id.let { generateQRCode(it) }
        }

        Spacer(modifier = Modifier.height(16.dp))

        qrBitmap?.let {
            Image(bitmap = it.asImageBitmap(), contentDescription = "Squash Skills URL QR Code")
        }

    }
}

fun generateQRCode(assessment: SkillsAssessmentSquashTechnical): Bitmap? {
    return try {
        val gson = Gson()
        val assessmentJson = gson.toJson(assessment)
        val barcodeEncoder = BarcodeEncoder()
        barcodeEncoder.encodeBitmap(assessmentJson, BarcodeFormat.QR_CODE, 400, 400)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun generateQRCode(assessmentId: Int): Bitmap? {
    return try {
        val barcodeEncoder = BarcodeEncoder()
        barcodeEncoder.encodeBitmap(
            "${ApiConfig.BASE_SITE}/skillsassessmentsquashtechnical/edit/" + assessmentId,
            BarcodeFormat.QR_CODE,
            400,
            400
        )
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}


