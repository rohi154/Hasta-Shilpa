package com.hastashilpa.artisan.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import com.hastashilpa.artisan.data.local.DesignEntity
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

object PdfGenerator {
    fun generateBlueprintPdf(context: Context, design: DesignEntity): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
        val page = pdfDocument.startPage(pageInfo)

        val canvas: Canvas = page.canvas
        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 24f
            isFakeBoldText = true
        }
        val textPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 14f
        }

        var yPos = 50f
        canvas.drawText("Hasta-Shilpa - Blueprint", 50f, yPos, titlePaint)
        yPos += 40f
        
        canvas.drawText("Product: ${design.name}", 50f, yPos, textPaint)
        yPos += 30f
        canvas.drawText("Category: ${design.category}", 50f, yPos, textPaint)
        yPos += 30f
        canvas.drawText("Material: ${design.material}", 50f, yPos, textPaint)
        yPos += 30f
        canvas.drawText("Dimensions: ${design.dimensions}", 50f, yPos, textPaint)
        yPos += 50f
        
        canvas.drawText("Steps:", 50f, yPos, titlePaint)
        yPos += 30f
        
        val stepsList = design.steps.split("\n")
        for (step in stepsList) {
            canvas.drawText(step, 50f, yPos, textPaint)
            yPos += 25f
        }

        pdfDocument.finishPage(page)

        val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Blueprints")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        
        val file = File(dir, "${design.name.replace(" ", "_")}_Blueprint.pdf")
        
        try {
            pdfDocument.writeTo(FileOutputStream(file))
            return file
        } catch (e: IOException) {
            e.printStackTrace()
            return null
        } finally {
            pdfDocument.close()
        }
    }
}
