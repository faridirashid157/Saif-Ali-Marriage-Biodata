package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.BiodataProfileData
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object BiodataPdfGenerator {
  private const val PAGE_WIDTH = 595
  private const val PAGE_HEIGHT = 842
  private const val PDF_FILE_NAME = "Mohammad-Saif-Ali-Biodata.pdf"

  fun writePdfToOutputStream(
    context: Context,
    photoBitmap: Bitmap?,
    outputStream: OutputStream,
  ) {
    val document = buildPdfDocument(context, photoBitmap)
    try {
      document.writeTo(outputStream)
    } finally {
      document.close()
    }
  }

  fun createShareablePdfUri(context: Context, photoBitmap: Bitmap?): Uri {
    val dir = File(context.cacheDir, "biodata").apply { mkdirs() }
    val outFile = File(dir, PDF_FILE_NAME)
    FileOutputStream(outFile).use { fos ->
      writePdfToOutputStream(context, photoBitmap, fos)
    }
    return FileProvider.getUriForFile(
      context,
      "${context.packageName}.fileprovider",
      outFile,
    )
  }

  private fun buildPdfDocument(context: Context, photoBitmap: Bitmap?): PdfDocument {
    val document = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
    val page = document.startPage(pageInfo)
    val canvas = page.canvas

    val emerald = Color.parseColor("#064E3B")
    val deepEmerald = Color.parseColor("#043D30")
    val gold = Color.parseColor("#C9A44C")
    val ivory = Color.parseColor("#FAF9F4")
    val ink = Color.parseColor("#26332E")
    val soft = Color.parseColor("#6B7570")

    // Background
    val bgPaint = Paint().apply { color = ivory }
    canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)

    // Outer emerald & inner gold borders
    val outerBorderPaint =
      Paint().apply {
        color = emerald
        style = Paint.Style.STROKE
        strokeWidth = 3f
      }
    canvas.drawRect(22f, 22f, PAGE_WIDTH - 22f, PAGE_HEIGHT - 22f, outerBorderPaint)

    val innerBorderPaint =
      Paint().apply {
        color = gold
        style = Paint.Style.STROKE
        strokeWidth = 1.2f
      }
    canvas.drawRect(30f, 30f, PAGE_WIDTH - 30f, PAGE_HEIGHT - 30f, innerBorderPaint)

    // Header Banner
    val headerRect = RectF(30f, 30f, PAGE_WIDTH - 30f, 168f)
    val headerPaint = Paint().apply { color = deepEmerald }
    canvas.drawRect(headerRect, headerPaint)

    val goldLinePaint =
      Paint().apply {
        color = gold
        strokeWidth = 1.5f
      }
    canvas.drawLine(30f, 168f, PAGE_WIDTH - 30f, 168f, goldLinePaint)

    val textAreaRight = if (photoBitmap != null) PAGE_WIDTH - 148f else PAGE_WIDTH - 48f
    val headerCenterX = (48f + textAreaRight) / 2f

    val bismillahPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = gold
        textSize = 14f
        textAlign = Paint.Align.CENTER
      }
    canvas.drawText(context.getString(R.string.bismillah_greeting), headerCenterX, 64f, bismillahPaint)

    val namePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ivory
        textSize = 24f
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
      }
    canvas.drawText(context.getString(R.string.hero_name_upper), headerCenterX, 102f, namePaint)

    val subtitlePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = gold
        textSize = 11f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        letterSpacing = 0.22f
        textAlign = Paint.Align.CENTER
      }
    canvas.drawText(
      context.getString(R.string.hero_subtitle).uppercase(),
      headerCenterX,
      126f,
      subtitlePaint,
    )

    val taglinePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E8E4D5")
        textSize = 10f
        typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        textAlign = Paint.Align.CENTER
      }
    canvas.drawText(context.getString(R.string.hero_tagline), headerCenterX, 148f, taglinePaint)

    // Optional Groom Portrait in Header
    if (photoBitmap != null) {
      val photoBox = RectF(PAGE_WIDTH - 134f, 46f, PAGE_WIDTH - 46f, 152f)
      val photoBgPaint = Paint().apply { color = emerald }
      canvas.drawRoundRect(photoBox, 12f, 12f, photoBgPaint)
      drawBitmapCenterCropped(canvas, photoBitmap, photoBox)
      val photoFramePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = gold
          style = Paint.Style.STROKE
          strokeWidth = 2f
        }
      canvas.drawRoundRect(photoBox, 12f, 12f, photoFramePaint)
    }

    var cursorY = 194f
    val leftMargin = 48f
    val contentWidth = PAGE_WIDTH - 96f

    // About Section
    cursorY = drawSectionTitle(canvas, context.getString(R.string.section_about_title), leftMargin, cursorY, emerald, gold)
    val bioPaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ink
        textSize = 10.5f
      }
    val bioLayout =
      StaticLayout.Builder.obtain(
          context.getString(R.string.about_bio_text),
          0,
          context.getString(R.string.about_bio_text).length,
          bioPaint,
          contentWidth.toInt(),
        )
        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
        .setLineSpacing(3f, 1f)
        .build()
    canvas.save()
    canvas.translate(leftMargin, cursorY)
    bioLayout.draw(canvas)
    canvas.restore()
    cursorY += bioLayout.height + 16f

    // Personal Info Section (2 columns)
    cursorY =
      drawSectionTitle(
        canvas,
        context.getString(R.string.section_personal_title),
        leftMargin,
        cursorY,
        emerald,
        gold,
      )
    cursorY =
      drawTwoColumnPairs(
        canvas,
        BiodataProfileData.personalItems.map {
          context.getString(it.labelRes) to context.getString(it.valueRes)
        },
        leftMargin,
        contentWidth,
        cursorY,
        soft,
        ink,
      )
    cursorY += 10f

    // Education & Profession
    cursorY =
      drawSectionTitle(
        canvas,
        context.getString(R.string.section_education_title),
        leftMargin,
        cursorY,
        emerald,
        gold,
      )
    cursorY =
      drawTwoColumnPairs(
        canvas,
        (BiodataProfileData.educationItems + BiodataProfileData.professionItems).map {
          context.getString(it.labelRes) to context.getString(it.valueRes)
        },
        leftMargin,
        contentWidth,
        cursorY,
        soft,
        ink,
      )
    cursorY += 10f

    // My Family
    cursorY =
      drawSectionTitle(
        canvas,
        context.getString(R.string.section_family_title),
        leftMargin,
        cursorY,
        emerald,
        gold,
      )
    cursorY =
      drawTwoColumnPairs(
        canvas,
        BiodataProfileData.familyItems.map {
          context.getString(it.labelRes) to context.getString(it.valueRes)
        },
        leftMargin,
        contentWidth,
        cursorY,
        soft,
        ink,
      )
    cursorY += 10f

    // Residential Address & Contact side by side
    val halfWidth = (contentWidth - 20f) / 2f
    val addressY =
      drawSectionTitle(
        canvas,
        context.getString(R.string.section_address_title),
        leftMargin,
        cursorY,
        emerald,
        gold,
        width = halfWidth,
      )
    val contactY =
      drawSectionTitle(
        canvas,
        context.getString(R.string.section_contact_title),
        leftMargin + halfWidth + 20f,
        cursorY,
        emerald,
        gold,
        width = halfWidth,
      )

    val valuePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ink
        textSize = 11f
      }
    val addressLines = BiodataProfileData.buildFullAddress(context).split("\n")
    var addrCursor = addressY
    addressLines.forEach { line ->
      canvas.drawText(line, leftMargin, addrCursor, valuePaint)
      addrCursor += 15f
    }

    val mobileLabelPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = soft
        textSize = 9.5f
      }
    val mobileValuePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = emerald
        textSize = 14f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
      }
    canvas.drawText(
      context.getString(R.string.label_mobile_number),
      leftMargin + halfWidth + 20f,
      contactY,
      mobileLabelPaint,
    )
    canvas.drawText(
      BiodataProfileData.MOBILE_NUMBER,
      leftMargin + halfWidth + 20f,
      contactY + 18f,
      mobileValuePaint,
    )

    // Footer
    val footerPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = emerald
        textSize = 10f
        typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        textAlign = Paint.Align.CENTER
      }
    canvas.drawLine(48f, PAGE_HEIGHT - 64f, PAGE_WIDTH - 48f, PAGE_HEIGHT - 64f, goldLinePaint)
    canvas.drawText(
      context.getString(R.string.footer_closing),
      PAGE_WIDTH / 2f,
      PAGE_HEIGHT - 44f,
      footerPaint,
    )

    document.finishPage(page)
    return document
  }

  private fun drawSectionTitle(
    canvas: Canvas,
    title: String,
    x: Float,
    y: Float,
    emerald: Int,
    gold: Int,
    width: Float = PAGE_WIDTH - 96f,
  ): Float {
    val paint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = emerald
        textSize = 13.5f
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
      }
    canvas.drawText(title, x, y, paint)
    val linePaint =
      Paint().apply {
        color = gold
        strokeWidth = 1f
      }
    canvas.drawLine(x, y + 5f, x + width, y + 5f, linePaint)
    return y + 22f
  }

  private fun drawTwoColumnPairs(
    canvas: Canvas,
    items: List<Pair<String, String>>,
    x: Float,
    totalWidth: Float,
    startY: Float,
    labelColor: Int,
    valueColor: Int,
  ): Float {
    val labelPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = labelColor
        textSize = 9f
      }
    val valuePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = valueColor
        textSize = 11f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
      }
    val colWidth = totalWidth / 2f
    var y = startY
    items.chunked(2).forEach { rowItems ->
      rowItems.forEachIndexed { colIndex, (label, value) ->
        val colX = x + colIndex * colWidth
        canvas.drawText(label.uppercase(), colX, y, labelPaint)
        canvas.drawText(value, colX, y + 14f, valuePaint)
      }
      y += 32f
    }
    return y
  }

  private fun drawBitmapCenterCropped(canvas: Canvas, bitmap: Bitmap, target: RectF) {
    val srcRatio = bitmap.width.toFloat() / bitmap.height.toFloat().coerceAtLeast(1f)
    val dstRatio = target.width() / target.height().coerceAtLeast(1f)
    val srcRect =
      if (srcRatio > dstRatio) {
        val cropW = (bitmap.height * dstRatio).toInt()
        val left = (bitmap.width - cropW) / 2
        android.graphics.Rect(left, 0, left + cropW, bitmap.height)
      } else {
        val cropH = (bitmap.width / dstRatio).toInt()
        val top = (bitmap.height - cropH) / 2
        android.graphics.Rect(0, top, bitmap.width, top + cropH)
      }
    val clipPath =
      android.graphics.Path().apply {
        addRoundRect(target, 12f, 12f, android.graphics.Path.Direction.CW)
      }
    canvas.save()
    canvas.clipPath(clipPath)
    canvas.drawBitmap(bitmap, srcRect, target, Paint(Paint.FILTER_BITMAP_FLAG))
    canvas.restore()
  }
}
