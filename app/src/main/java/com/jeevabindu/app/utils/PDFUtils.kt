package com.jeevabindu.app.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.jeevabindu.app.data.local.EmergencyRequestEntity
import java.io.File
import java.io.FileOutputStream

object PDFUtils {

    fun generateEmergencyReport(context: Context, requests: List<EmergencyRequestEntity>): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        val paint = Paint()

        paint.textSize = 24f
        paint.isFakeBoldText = true
        canvas.drawText("Jeeva-Bindu Emergency Blood Report", 50f, 50f, paint)

        paint.textSize = 14f
        paint.isFakeBoldText = false
        var yPos = 100f

        for (request in requests) {
            canvas.drawText("Hospital: ${request.hospitalName}", 50f, yPos, paint)
            yPos += 20f
            canvas.drawText("Blood Needed: ${request.requiredBloodGroup} (${request.urgencyLevel})", 50f, yPos, paint)
            yPos += 20f
            canvas.drawText("Contact: ${request.contactNumber}", 50f, yPos, paint)
            yPos += 20f
            canvas.drawText("Location: ${request.village}, ${request.taluka}", 50f, yPos, paint)
            yPos += 40f
            
            if (yPos > 800) break // Simple page limit for demo
        }

        pdfDocument.finishPage(page)

        val file = File(context.getExternalFilesDir(null), "EmergencyReport.pdf")
        return try {
            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
