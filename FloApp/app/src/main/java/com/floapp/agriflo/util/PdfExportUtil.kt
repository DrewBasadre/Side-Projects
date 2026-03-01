package com.floapp.agriflo.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.floapp.agriflo.ui.viewmodel.DigitalResiboModel
import com.itextpdf.kernel.colors.ColorConstants
import com.itextpdf.kernel.colors.DeviceRgb
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.layout.properties.UnitValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExportUtil {

    private val AgriGreen = DeviceRgb(27, 94, 32)
    private val AgriGold = DeviceRgb(255, 214, 0)
    private val AgriRowAlt = DeviceRgb(232, 245, 233)

    /**
     * Generates a PDF receipt and returns a content URI suitable for sharing.
     */
    suspend fun exportResiboToPdf(context: Context, resibo: DigitalResiboModel): Uri? = withContext(Dispatchers.IO) {
        try {
            val fileName = "Resibo_${resibo.receiptNo}.pdf"
            val file = File(context.cacheDir, fileName)
            
            val writer = PdfWriter(file)
            val pdf = PdfDocument(writer)
            val document = Document(pdf)

            // Header
            document.add(
                Paragraph("AGRI.PH")
                    .setFontColor(AgriGreen)
                    .setFontSize(24f)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER)
            )
            document.add(
                Paragraph("Harvest Without Barriers.")
                    .setFontColor(AgriGreen)
                    .setItalic()
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(10f)
            )

            document.add(
                Paragraph("DIGITAL RESIBO")
                    .setFontColor(AgriGreen)
                    .setFontSize(16f)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER)
            )

            // Info Row
            val infoTable = Table(UnitValue.createPercentArray(floatArrayOf(1f, 1f))).useAllAvailableWidth()
            infoTable.addCell(Cell().add(Paragraph("RECEIPT NO.:\n${resibo.receiptNo}").setBold()).setBorder(null))
            infoTable.addCell(Cell().add(Paragraph("DATE ISSUED:\n${resibo.dateIssued}").setBold()).setTextAlignment(TextAlignment.RIGHT).setBorder(null))
            document.add(infoTable.setMarginBottom(10f))

            // Section 1
            document.add(createSectionHeader("SECTION 1 — FARMER INFORMATION"))
            val farmerTable = Table(UnitValue.createPercentArray(floatArrayOf(1f, 1f))).useAllAvailableWidth()
            farmerTable.addCell(createLabelValCell("Crop Info:", resibo.cropName))
            farmerTable.addCell(createLabelValCell("Farm Area:", "${resibo.landAreaHa} ha"))
            document.add(farmerTable.setMarginBottom(15f))

            // Section 2
            document.add(createSectionHeader("SECTION 2 — FARM INPUT DETAILS"))
            val inputsTable = Table(UnitValue.createPercentArray(floatArrayOf(3f, 2f, 1.5f, 2f, 2f, 1.5f))).useAllAvailableWidth()
            
            // Table Header
            val headers = listOf("Product Name", "Type", "Qty", "Unit Cost", "Total", "Gov't Apprv?")
            for (header in headers) {
                inputsTable.addHeaderCell(
                    Cell().add(Paragraph(header).setFontColor(ColorConstants.WHITE).setBold())
                        .setBackgroundColor(AgriGreen)
                        .setTextAlignment(TextAlignment.CENTER)
                )
            }

            // Table Body
            resibo.farmInputs.forEachIndexed { index, row ->
                val bg = if (index % 2 == 1) AgriRowAlt else ColorConstants.WHITE
                val dateStr = SimpleDateFormat("M/d/yy", Locale.getDefault()).format(Date(row.date))
                
                inputsTable.addCell(createTableCell("${row.productName}\n($dateStr)", bg))
                inputsTable.addCell(createTableCell(row.type, bg))
                inputsTable.addCell(createTableCell(String.format("%.1f %s", row.quantity, row.unit), bg))
                inputsTable.addCell(createTableCell(String.format("PHP %.0f", row.unitCostPhp), bg))
                inputsTable.addCell(createTableCell(String.format("PHP %.0f", row.totalPhp), bg))
                inputsTable.addCell(createTableCell(if (row.govtApproved) "Yes" else "No", bg))
            }
            document.add(inputsTable)

            // Total Amount
            val totalTable = Table(UnitValue.createPercentArray(floatArrayOf(1f, 1f))).useAllAvailableWidth()
            totalTable.addCell(
                Cell().add(Paragraph("TOTAL AMOUNT:").setBold().setFontColor(ColorConstants.WHITE))
                    .setBackgroundColor(AgriGreen).setBorder(null)
            )
            totalTable.addCell(
                Cell().add(Paragraph(String.format("PHP %.2f", resibo.totalAmount)).setBold().setFontColor(AgriGold))
                    .setBackgroundColor(AgriGreen).setTextAlignment(TextAlignment.RIGHT).setBorder(null)
            )
            document.add(totalTable.setMarginBottom(20f))

            // Section 3
            document.add(createSectionHeader("SECTION 3 — COMPLIANCE & VERIFICATION"))
            document.add(Paragraph("[ ] Products verified against FPA registered list"))
            document.add(Paragraph("[ ] PhilGAP documentation requirements met"))
            document.add(Paragraph("[ ] PCIC crop insurance claim attached"))
            document.add(Paragraph("[ ] DA extension officer endorsed"))
            document.add(Paragraph("\nREMARKS / NOTES:").setBold().setFontColor(AgriGreen))
            document.add(Paragraph(if (resibo.remarks.isNotBlank()) resibo.remarks else "None"))

            document.close()

            // Return content URI using FileProvider
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun createSectionHeader(title: String): Paragraph {
        return Paragraph(title)
            .setBackgroundColor(AgriGreen)
            .setFontColor(ColorConstants.WHITE)
            .setBold()
            .setPadding(4f)
            .setMarginBottom(5f)
    }

    private fun createLabelValCell(label: String, value: String): Cell {
        return Cell().add(
            Paragraph(label).setBold().setFontColor(AgriGreen)
        ).add(
            Paragraph(value)
        ).setBorder(null)
    }

    private fun createTableCell(text: String, bg: com.itextpdf.kernel.colors.Color): Cell {
        return Cell().add(Paragraph(text).setFontSize(10f))
            .setBackgroundColor(bg)
            .setTextAlignment(TextAlignment.CENTER)
    }
}
