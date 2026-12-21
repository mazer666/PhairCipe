package com.phaircipe.pdf

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.phaircipe.core.domain.StepSegment
import java.util.Locale

/**
 * One piece of a step text in the PDF: plain text, or an ingredient, which is
 * printed in bold and in the accent colour.
 */
internal data class PdfToken(val text: String, val highlighted: Boolean)

/** The geometry and the colours of the PDF page. */
internal object PdfPage {
    /** A4 in PostScript points. */
    const val WIDTH = 595
    const val HEIGHT = 842

    /** The page margin in points (about 16 mm). */
    const val MARGIN = 46f

    /** The space the footer needs. */
    const val FOOTER = 46f

    /** The height of a line of body text. */
    const val LINE = 14f

    /** The aspect ratio of the photo (width divided by height). */
    const val PHOTO_ASPECT = 1.45f

    const val TEXT = 0xFF1C1C1F.toInt()
    const val MUTED = 0xFF6E6E73.toInt()
    const val FAINT = 0xFFADADB3.toInt()
    const val ACCENT = 0xFF0071E3.toInt()
    const val LINE_COLOR = 0xFFDDDDE3.toInt()
    const val TIP_BACKGROUND = 0xFFEDF2FC.toInt()
    const val STEP_BACKGROUND = 0xFFE6EDFC.toInt()
}

/**
 * The text helpers of the PDF writer: paints, line breaks and the pieces of a
 * step text.
 *
 * WHY here and not in the writer: breaking text is the part of the writer that
 * has rules of its own (a word that is wider than the column is broken between
 * characters), and keeping it apart keeps both files readable.
 */
internal object PdfText {
    private val REGULAR: Typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    private val BOLD: Typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)

    /** A piece of a step text: a word or a run of spaces. */
    private val PIECE = Regex("\\s+|\\S+")

    /** A paint for text of the given size, weight and colour. */
    fun paint(size: Float, bold: Boolean, color: Int): Paint = Paint().apply {
        isAntiAlias = true
        textSize = size
        typeface = if (bold) BOLD else REGULAR
        this.color = color
    }

    /** A paint that fills a shape with [color]. */
    fun fill(color: Int): Paint = Paint().apply {
        isAntiAlias = true
        this.color = color
        style = Paint.Style.FILL
    }

    /**
     * Breaks [text] into lines that are at most [maxWidth] wide. A word that
     * is wider than a line is broken between characters.
     */
    fun wrap(text: String, paint: Paint, maxWidth: Float): List<String> {
        val lines = mutableListOf<String>()
        for (paragraph in text.split('\n')) {
            val words = paragraph.split(Regex("\\s+")).filter { it.isNotEmpty() }
            if (words.isEmpty()) {
                lines.add("")
                continue
            }
            var current = ""
            for (word in words) {
                val candidate = if (current.isEmpty()) word else "$current $word"
                if (paint.measureText(candidate) <= maxWidth) {
                    current = candidate
                    continue
                }
                if (current.isNotEmpty()) lines.add(current)
                current = if (paint.measureText(word) > maxWidth) breakWord(word, paint, maxWidth, lines) else word
            }
            if (current.isNotEmpty()) lines.add(current)
        }
        return lines
    }

    /**
     * The pieces of a step as the writer prints them: every word keeps its
     * highlight, and the quantity of an ingredient follows the word it belongs
     * to in brackets.
     */
    fun tokenize(segments: List<StepSegment>): List<PdfToken> {
        val tokens = mutableListOf<PdfToken>()
        for (segment in segments) {
            for (match in PIECE.findAll(segment.text)) {
                val piece = match.value
                if (piece.isBlank()) {
                    if (tokens.isNotEmpty() && tokens.last().text != " ") tokens.add(PdfToken(" ", false))
                } else {
                    tokens.add(PdfToken(piece, segment.highlighted))
                }
            }
            val amount = segment.amount
            if (!amount.isNullOrEmpty()) tokens.add(PdfToken(" ($amount)", false))
        }
        return tokens
    }

    /** Breaks [tokens] into lines that are at most [maxWidth] wide. */
    fun wrapTokens(
        tokens: List<PdfToken>,
        regular: Paint,
        bold: Paint,
        maxWidth: Float,
    ): List<List<PdfToken>> {
        val lines = mutableListOf<List<PdfToken>>()
        var line = mutableListOf<PdfToken>()
        var width = 0f
        for (token in tokens) {
            val paint = if (token.highlighted) bold else regular
            val tokenWidth = paint.measureText(token.text)
            if (line.isNotEmpty() && width + tokenWidth > maxWidth) {
                lines.add(line)
                line = mutableListOf()
                width = 0f
                if (token.text == " ") continue
            }
            line.add(token)
            width += tokenWidth
        }
        if (line.isNotEmpty()) lines.add(line)
        return lines
    }

    /** Breaks a word that is wider than a line; the rest becomes the current line. */
    private fun breakWord(word: String, paint: Paint, maxWidth: Float, lines: MutableList<String>): String {
        var chunk = ""
        for (char in word) {
            if (chunk.isNotEmpty() && paint.measureText(chunk + char) > maxWidth) {
                lines.add(chunk)
                chunk = char.toString()
            } else {
                chunk += char
            }
        }
        return chunk
    }
}

/**
 * The pages of the PDF while it is being written.
 *
 * The PdfDocument of Android allows one open page at a time, so the footer has
 * to be drawn before a page is closed. The writer therefore renders the
 * document twice: once to learn the number of pages, once to write it.
 *
 * The number of pages is known only after the first pass, so it is given to
 * the constructor: the first pass passes 0 and draws no footer at all, the
 * second pass passes the total and every page shows "Seite i von n" — not only
 * the last one.
 *
 * Usage: `val pages = PdfPages(document, url, totalPages, labels); pages.need(34f)`.
 */
internal class PdfPages(
    private val document: PdfDocument,
    private val url: String,
    private val totalPages: Int,
    private val labels: PdfLabels,
) {
    private var page: PdfDocument.Page = document.startPage(pageInfo(1))

    /** The canvas of the page that is currently open. */
    var canvas: Canvas = page.canvas
        private set

    /** The distance from the top of the page to the current text line. */
    var y: Float = PdfPage.MARGIN

    /** The number of pages that have been started. */
    var count: Int = 1
        private set

    /** Starts a new page when [space] does not fit on the current one. */
    fun need(space: Float) {
        if (y + space <= PdfPage.HEIGHT - PdfPage.MARGIN - PdfPage.FOOTER) return
        closePage()
        count += 1
        page = document.startPage(pageInfo(count))
        canvas = page.canvas
        y = PdfPage.MARGIN
    }

    /** Moves the text line down by [distance]. */
    fun move(distance: Float) {
        y += distance
    }

    /** Draws the footer of the last page and closes it. */
    fun finish() {
        closePage()
    }

    private fun closePage() {
        if (totalPages > 0) drawFooter()
        document.finishPage(page)
    }

    /**
     * The footer of the current page: the link to the recipe in the Discophery
     * web app and the page number.
     *
     * The address is printed as text. Android's PdfDocument cannot add a link
     * annotation, so the address is not clickable — see docs/acceptance.
     */
    private fun drawFooter() {
        val baseline = PdfPage.HEIGHT - PdfPage.MARGIN - PdfPage.FOOTER + 22f
        val line = PdfText.fill(PdfPage.LINE_COLOR)
        canvas.drawLine(PdfPage.MARGIN, baseline - 14f, PdfPage.WIDTH - PdfPage.MARGIN, baseline - 14f, line)
        val labelPaint = PdfText.paint(8.5f, false, PdfPage.ACCENT)
        canvas.drawText("Discophery  ·  $url", PdfPage.MARGIN, baseline, labelPaint)
        val pagePaint = PdfText.paint(8.5f, false, PdfPage.FAINT)
        val pageLabel = String.format(Locale.ROOT, labels.page, count, totalPages)
        val width = pagePaint.measureText(pageLabel)
        canvas.drawText(pageLabel, PdfPage.WIDTH - PdfPage.MARGIN - width, baseline, pagePaint)
    }

    private fun pageInfo(number: Int): PdfDocument.PageInfo =
        PdfDocument.PageInfo.Builder(PdfPage.WIDTH, PdfPage.HEIGHT, number).create()
}
