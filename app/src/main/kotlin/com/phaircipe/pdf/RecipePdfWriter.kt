package com.phaircipe.pdf

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import androidx.core.graphics.createBitmap
import com.phaircipe.core.domain.AmountFormatter
import com.phaircipe.core.domain.Sides
import com.phaircipe.core.domain.StepAnnotator
import com.phaircipe.core.model.Recipe
import com.phaircipe.data.RecipePhotos
import java.io.IOException
import java.io.OutputStream

/**
 * Writes a recipe as a PDF in A4.
 *
 * The layout follows the PDF of the Discophery web app: title block on the
 * left, photo on the right, ingredients in two balanced columns, numbered
 * steps with the ingredients emphasised, the side dishes when they are
 * switched on, and a footer with the address of the recipe.
 *
 * Two things are deliberately different from the web app: the quantities in
 * the steps are the ones of the app's annotator (the same rule as on screen),
 * and the address in the footer is text, because Android's PdfDocument cannot
 * add a link annotation.
 *
 * Usage: `RecipePdfWriter(photos).write(recipe, servings, url, true, labels, outputStream)`.
 */
class RecipePdfWriter(private val photos: RecipePhotos) {

    /**
     * Writes the PDF of [recipe] for [servings] portions into [output] and
     * returns the number of pages. Call this off the main thread.
     */
    fun write(
        recipe: Recipe,
        servings: Int,
        url: String,
        includeSides: Boolean,
        labels: PdfLabels,
        output: OutputStream,
    ): Int {
        val probe = PdfDocument()
        val probeBitmaps = mutableListOf<Bitmap>()
        val total = try {
            draw(probe, recipe, servings, url, includeSides, labels, totalPages = 0, bitmaps = probeBitmaps)
        } finally {
            probe.close()
            probeBitmaps.forEach { it.recycle() }
        }
        val document = PdfDocument()
        val bitmaps = mutableListOf<Bitmap>()
        try {
            draw(document, recipe, servings, url, includeSides, labels, totalPages = total, bitmaps = bitmaps)
            document.writeTo(output)
        } finally {
            document.close()
            bitmaps.forEach { it.recycle() }
        }
        return total
    }

    private fun draw(
        document: PdfDocument,
        recipe: Recipe,
        servings: Int,
        url: String,
        includeSides: Boolean,
        labels: PdfLabels,
        totalPages: Int,
        bitmaps: MutableList<Bitmap>,
    ): Int {
        val pages = PdfPages(document, url, totalPages, labels)
        val contentWidth = PdfPage.WIDTH - 2 * PdfPage.MARGIN
        val factor = AmountFormatter.servingsFactor(recipe, servings)

        drawHeader(pages, recipe, servings, contentWidth, bitmaps, labels)
        drawIngredients(pages, recipe, factor, contentWidth, labels)
        drawSteps(pages, recipe, servings, contentWidth, labels)
        if (includeSides) drawSides(pages, recipe, contentWidth, labels)
        pages.finish()
        return pages.count
    }

    /** The title block on the left, the photo on the right, and the rule below. */
    private fun drawHeader(
        pages: PdfPages,
        recipe: Recipe,
        servings: Int,
        contentWidth: Float,
        bitmaps: MutableList<Bitmap>,
        labels: PdfLabels,
    ) {
        val headerLeftWidth = 296f
        val headerGap = 26f
        val headerRightWidth = contentWidth - headerLeftWidth - headerGap
        val headerRightX = PdfPage.MARGIN + headerLeftWidth + headerGap
        var leftY = pages.y
        var rightY = pages.y

        pages.canvas.drawRect(
            RectF(PdfPage.MARGIN, leftY, PdfPage.MARGIN + ACCENT_BAR_WIDTH, leftY + ACCENT_BAR_HEIGHT),
            PdfText.fill(PdfPage.ACCENT),
        )
        leftY += 22f

        val titlePaint = PdfText.paint(21f, bold = true, color = PdfPage.TEXT)
        for (line in PdfText.wrap(recipe.title, titlePaint, headerLeftWidth)) {
            pages.canvas.drawText(line, PdfPage.MARGIN, leftY, titlePaint)
            leftY += 25f
        }

        val subtitlePaint = PdfText.paint(10f, bold = false, color = PdfPage.MUTED)
        val subtitle = listOfNotNull(
            recipe.region.takeIf { it.isNotEmpty() },
            recipe.category?.takeIf { it.isNotEmpty() },
            labels.portions(servings),
        ).joinToString("  ·  ")
        for (line in PdfText.wrap(subtitle, subtitlePaint, headerLeftWidth)) {
            pages.canvas.drawText(line, PdfPage.MARGIN, leftY, subtitlePaint)
            leftY += 13f
        }
        leftY += 6f

        val description = recipe.description
        if (!description.isNullOrEmpty()) {
            val paint = PdfText.paint(11f, bold = false, color = PdfPage.MUTED)
            for (line in PdfText.wrap(description, paint, headerLeftWidth)) {
                pages.canvas.drawText(line, PdfPage.MARGIN, leftY, paint)
                leftY += 15f
            }
            leftY += 6f
        }

        val tip = recipe.tip
        if (!tip.isNullOrEmpty()) {
            val textPaint = PdfText.paint(10f, bold = false, color = PdfPage.TEXT)
            val lines = PdfText.wrap(tip, textPaint, headerLeftWidth - 28f)
            val boxHeight = lines.size * PdfPage.LINE + 28f
            val boxTop = leftY
            pages.canvas.drawRoundRect(
                RectF(PdfPage.MARGIN, boxTop, PdfPage.MARGIN + headerLeftWidth, boxTop + boxHeight),
                TIP_RADIUS,
                TIP_RADIUS,
                PdfText.fill(PdfPage.TIP_BACKGROUND),
            )
            val labelPaint = PdfText.paint(8.5f, bold = true, color = PdfPage.ACCENT)
            pages.canvas.drawText(labels.tip, PdfPage.MARGIN + 14f, boxTop + 16f, labelPaint)
            var tipY = boxTop + 29f
            for (line in lines) {
                pages.canvas.drawText(line, PdfPage.MARGIN + 14f, tipY, textPaint)
                tipY += PdfPage.LINE
            }
            leftY = boxTop + boxHeight
        }

        val photoHeight = headerRightWidth / PdfPage.PHOTO_ASPECT
        val photo = croppedPhoto(recipe, headerRightWidth, photoHeight, bitmaps)
        if (photo != null) {
            val target = RectF(headerRightX, rightY, headerRightX + headerRightWidth, rightY + photoHeight)
            pages.canvas.drawRoundRect(target, PHOTO_RADIUS, PHOTO_RADIUS, PdfText.fill(0xFFFFFFFF.toInt()))
            // The photo is clipped to the same rounded corners as the frame
            // behind it; without the clip its square corners would show.
            val clip = Path().apply {
                addRoundRect(target, FloatArray(8) { PHOTO_RADIUS }, Path.Direction.CW)
            }
            pages.canvas.save()
            pages.canvas.clipPath(clip)
            pages.canvas.drawBitmap(photo, null, target, null)
            pages.canvas.restore()
            rightY += photoHeight + 14f
            val captionPaint = PdfText.paint(8f, bold = false, color = PdfPage.FAINT)
            val caption = labels.photoNote
            val captionWidth = captionPaint.measureText(caption)
            pages.canvas.drawText(caption, headerRightX + headerRightWidth - captionWidth, rightY, captionPaint)
            rightY += 10f
        }

        pages.y = maxOf(leftY, rightY) + 6f
        pages.canvas.drawLine(
            PdfPage.MARGIN,
            pages.y,
            PdfPage.WIDTH - PdfPage.MARGIN,
            pages.y,
            PdfText.fill(PdfPage.LINE_COLOR),
        )
        pages.move(16f)
    }

    /** The ingredients in two columns that are filled to about the same height. */
    private fun drawIngredients(
        pages: PdfPages,
        recipe: Recipe,
        factor: Double,
        contentWidth: Float,
        labels: PdfLabels,
    ) {
        pages.need(34f)
        heading(pages, labels.ingredients)

        val columnGap = 28f
        val columnWidth = (contentWidth - columnGap) / 2f
        val paint = PdfText.paint(10.5f, bold = false, color = PdfPage.TEXT)
        val bullet = PdfText.fill(PdfPage.ACCENT)
        val items = recipe.ingredients.map { ingredient ->
            val lines = PdfText.wrap(AmountFormatter.ingredientText(ingredient, factor), paint, columnWidth - 16f)
            Item(lines, lines.size * PdfPage.LINE + 5f)
        }
        val target = items.fold(0f) { sum, item -> sum + item.height } / 2f
        val bottom = PdfPage.HEIGHT - PdfPage.MARGIN - PdfPage.FOOTER

        var column = 0
        var blockTop = pages.y
        var cursor = pages.y
        var used = 0f
        for (item in items) {
            if (column == 0 && used > 0f && used + item.height > target) {
                column = 1
                cursor = blockTop
                used = 0f
            }
            if (cursor + item.height > bottom) {
                pages.y = cursor
                pages.need(item.height + 40f)
                column = 0
                blockTop = pages.y
                cursor = pages.y
                used = 0f
            }
            val x = PdfPage.MARGIN + column * (columnWidth + columnGap)
            pages.canvas.drawCircle(x + 2.5f, cursor - 3.2f, BULLET_RADIUS, bullet)
            var lineY = cursor
            for (line in item.lines) {
                pages.canvas.drawText(line, x + 14f, lineY, paint)
                lineY += PdfPage.LINE
            }
            cursor += item.height
            used += item.height
        }
        pages.y = cursor + 14f
    }

    /** The numbered steps; an ingredient is printed in bold and in the accent colour. */
    private fun drawSteps(
        pages: PdfPages,
        recipe: Recipe,
        servings: Int,
        contentWidth: Float,
        labels: PdfLabels,
    ) {
        pages.need(34f)
        heading(pages, labels.steps)

        val regular = PdfText.paint(10.5f, bold = false, color = PdfPage.TEXT)
        val bold = PdfText.paint(10.5f, bold = true, color = PdfPage.ACCENT)
        val numberPaint = PdfText.paint(9f, bold = true, color = PdfPage.ACCENT)
        val circle = PdfText.fill(PdfPage.STEP_BACKGROUND)
        val annotated = StepAnnotator.annotateSteps(recipe, servings)

        annotated.forEachIndexed { index, segments ->
            val tokens = PdfText.tokenize(segments)
            val lines = PdfText.wrapTokens(tokens, regular, bold, contentWidth - 34f)
            val blockHeight = lines.size * PdfPage.LINE + 8f
            pages.need(blockHeight)
            val top = pages.y
            pages.canvas.drawCircle(PdfPage.MARGIN + 9f, top + STEP_CIRCLE_OFFSET, STEP_CIRCLE_RADIUS, circle)
            val number = (index + 1).toString()
            val numberWidth = numberPaint.measureText(number)
            pages.canvas.drawText(number, PdfPage.MARGIN + 9f - numberWidth / 2f, top + STEP_NUMBER_OFFSET, numberPaint)
            var stepY = top
            for (line in lines) {
                var x = PdfPage.MARGIN + 28f
                for (token in line) {
                    val paint = if (token.highlighted) bold else regular
                    pages.canvas.drawText(token.text, x, stepY, paint)
                    x += paint.measureText(token.text)
                }
                stepY += PdfPage.LINE
            }
            pages.move(blockHeight)
        }
    }

    /** The side dishes and sauces of the recipe. */
    private fun drawSides(pages: PdfPages, recipe: Recipe, contentWidth: Float, labels: PdfLabels) {
        val entries = Sides.sideItems(recipe)
        if (entries.isEmpty()) return
        pages.need(34f)
        heading(pages, labels.sides)

        val paint = PdfText.paint(10.5f, bold = false, color = PdfPage.TEXT)
        val bullet = PdfText.fill(PdfPage.ACCENT)
        for (entry in entries) {
            val lines = PdfText.wrap(entry, paint, contentWidth - 34f)
            val blockHeight = lines.size * PdfPage.LINE + 6f
            pages.need(blockHeight)
            val top = pages.y
            pages.canvas.drawCircle(PdfPage.MARGIN + 2.5f, top - 3.2f, BULLET_RADIUS, bullet)
            var lineY = top
            for (line in lines) {
                pages.canvas.drawText(line, PdfPage.MARGIN + 14f, lineY, paint)
                lineY += PdfPage.LINE
            }
            pages.move(blockHeight)
        }
    }

    private fun heading(pages: PdfPages, label: String) {
        val paint = PdfText.paint(11f, bold = true, color = PdfPage.ACCENT)
        pages.canvas.drawText(label, PdfPage.MARGIN, pages.y, paint)
        pages.move(20f)
    }

    /**
     * The photo of the recipe, cut to the aspect ratio of the PDF and scaled
     * to twice the printed size, or null when the photo cannot be decoded.
     */
    private fun croppedPhoto(
        recipe: Recipe,
        width: Float,
        height: Float,
        bitmaps: MutableList<Bitmap>,
    ): Bitmap? {
        val source = try {
            photos.decode(recipe)
        } catch (error: IOException) {
            return null
        }
        val targetWidth = (width * PHOTO_SCALE).toInt()
        val targetHeight = (height * PHOTO_SCALE).toInt()
        val scale = maxOf(targetWidth.toFloat() / source.width, targetHeight.toFloat() / source.height)
        val scaledWidth = source.width * scale
        val scaledHeight = source.height * scale
        val left = (scaledWidth - targetWidth) / 2f
        val top = (scaledHeight - targetHeight) / 2f
        val target = createBitmap(targetWidth, targetHeight)
        Canvas(target).drawBitmap(
            source,
            null,
            RectF(-left, -top, -left + scaledWidth, -top + scaledHeight),
            Paint(Paint.FILTER_BITMAP_FLAG),
        )
        source.recycle()
        // The page is written long after this call, so the bitmap has to stay
        // alive until the document has been written; [write] recycles it.
        bitmaps += target
        return target
    }

    /** One ingredient of the two-column list, already broken into lines. */
    private class Item(val lines: List<String>, val height: Float)

    /** The measurements of the header that are used in one place. */
    private companion object {
        const val ACCENT_BAR_WIDTH = 44f
        const val ACCENT_BAR_HEIGHT = 4f
        const val TIP_RADIUS = 8f
        const val PHOTO_RADIUS = 9f

        /**
         * The circle behind the number of a step: the web app draws a circle of
         * 9 points diameter, 8 points below the first line of the step, and
         * sets the number 11.5 points below it. The y axis of the Android
         * canvas points down, so "below" is a larger value here.
         */
        const val STEP_CIRCLE_RADIUS = 4.5f
        const val STEP_CIRCLE_OFFSET = 8f
        const val STEP_NUMBER_OFFSET = 11.5f

        /** The bullet in front of an ingredient or a side dish: 2.6 points across. */
        const val BULLET_RADIUS = 1.3f

        /** The photo is rendered at twice its printed size to stay sharp. */
        const val PHOTO_SCALE = 2f
    }
}
