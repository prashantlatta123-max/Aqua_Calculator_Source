package com.sarotech.aquacalculator

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.*
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.*

class MainActivity : Activity() {
    private lateinit var water: LiquidWaterView
    private lateinit var expressionView: TextView
    private lateinit var resultView: TextView
    private lateinit var historyPanel: LinearLayout
    private lateinit var keypad: GridLayout
    private val expression = StringBuilder()
    private val history = mutableListOf<String>()
    private var justEvaluated = false
    private var accent = Color.rgb(74, 222, 226)
    private val accents = listOf(
        Color.rgb(74,222,226), Color.rgb(112,160,255), Color.rgb(183,130,255),
        Color.rgb(255,116,158), Color.rgb(255,170,82), Color.rgb(151,220,125),
        Color.rgb(255,220,105), Color.rgb(235,235,245)
    )
    private val bg = Color.rgb(15, 18, 22)
    private val white = Color.rgb(238, 247, 250)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
    }

    private fun buildUi() {
        val root = FrameLayout(this)
        water = LiquidWaterView(this)
        root.addView(water, FrameLayout.LayoutParams(-1, -1))
        val scroll = ScrollView(this).apply { isFillViewport = true; clipToPadding = false }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(20))
        }
        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = "AQUA CALCULATOR"
            textSize = 12f; letterSpacing = .12f
            setTextColor(accent); typeface = Typeface.DEFAULT_BOLD
        }
        top.addView(brand, LinearLayout.LayoutParams(0, dp(36), 1f))
        val historyBtn = smallAction("HISTORY") { showHistory() }
        top.addView(historyBtn)
        content.addView(top)

        val heading = TextView(this).apply {
            text = "Calculator"
            textSize = 30f; typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            setTextColor(white)
        }
        content.addView(heading)
        val sub = TextView(this).apply {
            text = "SAROTECH  •  LIQUID EDITION"
            textSize = 10f; letterSpacing = .16f
            setTextColor(0xFF8BA8B7.toInt())
        }
        content.addView(sub)

        val display = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.BOTTOM or Gravity.END
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = glassDrawable(0x442A3942, 24)
        }
        val displayParams = LinearLayout.LayoutParams(-1, dp(150))
        displayParams.topMargin = dp(22)
        content.addView(display, displayParams)

        expressionView = TextView(this).apply {
            text = ""; textSize = 20f; gravity = Gravity.RIGHT
            setTextColor(0xFFB7CDD5.toInt()); maxLines = 2
        }
        display.addView(expressionView, LinearLayout.LayoutParams(-1, 0, 1f))
        resultView = TextView(this).apply {
            text = "0"; textSize = 38f; gravity = Gravity.RIGHT
            setTextColor(white); typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            maxLines = 1
        }
        display.addView(resultView)

        val paletteTitle = TextView(this).apply {
            text = "ACCENT COLOUR"; textSize = 10f; letterSpacing = .14f
            setTextColor(0xFF9AB2BD.toInt())
        }
        val paletteParams = LinearLayout.LayoutParams(-1, dp(25))
        paletteParams.topMargin = dp(16)
        content.addView(paletteTitle, paletteParams)
        val palette = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        accents.forEachIndexed { index, color ->
            val dot = View(this).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(color)
                    if (color == accent) setStroke(dp(3), Color.WHITE)
                }
                contentDescription = "Accent colour ${index + 1}"
                setOnClickListener { setAccent(color, palette) }
            }
            val p = LinearLayout.LayoutParams(dp(27), dp(27))
            p.rightMargin = dp(12)
            palette.addView(dot, p)
        }
        content.addView(palette)

        keypad = GridLayout(this).apply {
            columnCount = 4
            useDefaultMargins = false
        }
        val keys = arrayOf(
            "AC","⌫","%","÷",
            "(",")","×","−",
            "7","8","9","+",
            "4","5","6","×",
            "1","2","3","−",
            "±","0",".","="
        )
        keys.forEach { key ->
            val button = Button(this).apply {
                text = key
                textSize = if (key.length > 1) 16f else 21f
                isAllCaps = false
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                setTextColor(when (key) {
                    "=" -> Color.WHITE
                    "÷","×","−","+","%","(",")" -> accent
                    "AC","⌫" -> 0xFFFFA9B8.toInt()
                    else -> white
                })
                background = glassDrawable(
                    if (key == "=") withAlpha(accent, 210)
                    else if (key in listOf("÷","×","−","+","%","(",")")) 0x554B9BAA
                    else 0x443B454D, 24
                )
                minHeight = 0; minimumHeight = 0
                setPadding(0, 0, 0, 0)
                setOnClickListener { onKey(key) }
                if (key == "()") {
                    setOnLongClickListener { toggleSign(); true }
                }
            }
            val lp = GridLayout.LayoutParams().apply {
                width = 0; height = dp(66)
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(4), dp(5), dp(4), dp(5))
            }
            keypad.addView(button, lp)
        }
        val keyParams = LinearLayout.LayoutParams(-1, dp(438))
        keyParams.topMargin = dp(12)
        content.addView(keypad, keyParams)

        val footer = TextView(this).apply {
            text = "SAROTECH  •  OFFLINE BY DESIGN"
            textSize = 9f; letterSpacing = .18f
            gravity = Gravity.CENTER
            setTextColor(0xFF7895A3.toInt())
        }
        val fp = LinearLayout.LayoutParams(-1, dp(34))
        fp.topMargin = dp(8)
        content.addView(footer, fp)

        historyPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = glassDrawable(0xEE102A39.toInt(), 22)
            visibility = View.GONE
        }
        val hp = FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM)
        root.addView(historyPanel, hp)
    }

    private fun onKey(key: String) {
        when (key) {
            "AC" -> { expression.clear(); justEvaluated = false; updateDisplay() }
            "⌫" -> {
                if (justEvaluated) { expression.clear(); justEvaluated = false }
                else if (expression.isNotEmpty()) expression.deleteCharAt(expression.length - 1)
                updateDisplay()
            }
            "=" -> calculate()
            "±" -> toggleSign()
            else -> {
                if (justEvaluated && (key.firstOrNull()?.isDigit() == true || key == ".")) expression.clear()
                justEvaluated = false
                val token = when (key) { "÷" -> "/"; "×" -> "*"; "−" -> "-"; else -> key }
                if (token == "." && currentNumberHasDot()) return
                if (token == "(") {
                    expression.append(token)
                } else if (token == ")") {
                    expression.append(token)
                } else if (token in listOf("+","-","*","/")) {
                    if (expression.isEmpty()) { if (token == "-") expression.append(token) }
                    else if (expression.last() in "+-*/") expression.setCharAt(expression.length - 1, token[0])
                    else expression.append(token)
                } else {
                    expression.append(token)
                }
                updateDisplay()
            }
        }
    }

    private fun currentNumberHasDot(): Boolean {
        val s = expression.toString()
        val lastOperator = maxOf(s.lastIndexOf('+'), s.lastIndexOf('-'), s.lastIndexOf('*'), s.lastIndexOf('/'))
        return s.substring(lastOperator + 1).contains(".")
    }

    private fun toggleSign() {
        val s = expression.toString()
        if (s.isEmpty()) expression.append("-")
        else {
            val start = maxOf(s.lastIndexOf('+'), s.lastIndexOf('-'), s.lastIndexOf('*'), s.lastIndexOf('/')) + 1
            if (start < s.length && s[start] == '-') expression.deleteCharAt(start)
            else expression.insert(start, "-")
        }
        justEvaluated = false
        updateDisplay()
    }

    private fun calculate() {
        if (expression.isEmpty()) return
        try {
            val raw = expression.toString().replace("%", "/100")
            val value = ExpressionParser(raw).parse()
            if (!value.isFinite()) throw ArithmeticException()
            val formatted = BigDecimal(value.toString()).round(MathContext(12, RoundingMode.HALF_UP))
                .stripTrailingZeros().toPlainString()
            history.add(0, "${expression} = $formatted")
            while (history.size > 30) history.removeAt(history.lastIndex)
            expressionView.text = expression.toString() + " ="
            resultView.text = formatted
            expression.clear()
            expression.append(formatted)
            justEvaluated = true
        } catch (_: Exception) {
            resultView.text = "Error"
            expressionView.text = "Invalid expression"
        }
    }

    private fun updateDisplay() {
        expressionView.text = expression.toString().replace("*","×").replace("/","÷").replace("-","−")
        resultView.text = if (expression.isEmpty()) "0" else preview()
    }

    private fun preview(): String {
        return try {
            if (expression.last() in "+-*/.") expression.toString()
            else {
                val v = ExpressionParser(expression.toString().replace("%", "/100")).parse()
                BigDecimal(v.toString()).round(MathContext(10, RoundingMode.HALF_UP))
                    .stripTrailingZeros().toPlainString()
            }
        } catch (_: Exception) { " " }
    }

    private fun showHistory() {
        historyPanel.removeAllViews()
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val title = TextView(this).apply { text = "Recent calculations"; textSize = 17f; setTextColor(white); typeface = Typeface.DEFAULT_BOLD }
        header.addView(title, LinearLayout.LayoutParams(0, dp(40), 1f))
        header.addView(smallAction("CLEAR") { history.clear(); showHistory() })
        header.addView(smallAction("CLOSE") { historyPanel.visibility = View.GONE })
        historyPanel.addView(header)
        if (history.isEmpty()) {
            historyPanel.addView(TextView(this).apply { text = "No calculations yet"; setTextColor(0xFF9AB2BD.toInt()) })
        } else history.take(8).forEach { item ->
            val row = TextView(this).apply {
                text = item; textSize = 14f; setTextColor(white); setPadding(0, dp(8), 0, dp(8))
                setOnClickListener {
                    val answer = item.substringAfter(" = ")
                    expression.clear(); expression.append(answer); justEvaluated = true
                    updateDisplay(); historyPanel.visibility = View.GONE
                }
                setOnLongClickListener {
                    val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("Calculation", item))
                    Toast.makeText(this@MainActivity, "Copied", Toast.LENGTH_SHORT).show()
                    true
                }
            }
            historyPanel.addView(row)
        }
        historyPanel.visibility = View.VISIBLE
    }

    private fun setAccent(color: Int, palette: LinearLayout) {
        accent = color
        water.setAccent(color)
        // Refresh all controls with selected accent.
        for (i in 0 until palette.childCount) {
            val v = palette.getChildAt(i)
            val c = accents[i]
            v.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL; setColor(c)
                if (c == color) setStroke(dp(3), Color.WHITE)
            }
        }
        // Re-colour operator keys and the equals key immediately.
        for (i in 0 until keypad.childCount) {
            val button = keypad.getChildAt(i) as? Button ?: continue
            val label = button.text.toString()
            button.setTextColor(when (label) {
                "=" -> Color.WHITE
                "÷","×","−","+","%" -> color
                "AC","⌫" -> 0xFFFFA9B8.toInt()
                else -> white
            })
            button.background = glassDrawable(
                if (label == "=") withAlpha(color, 210)
                else if (label in listOf("÷","×","−","+","%","(",")")) 0x554B9BAA
                else 0x443B454D, 24
            )
        }
        resultView.setTextColor(white)
        Toast.makeText(this, "Accent theme changed", Toast.LENGTH_SHORT).show()
    }

    private fun smallAction(label: String, action: () -> Unit) = TextView(this).apply {
        text = label; textSize = 10f; letterSpacing = .08f
        setTextColor(accent); setPadding(dp(9), dp(10), dp(9), dp(10))
        setOnClickListener { action() }
    }

    private fun glassDrawable(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(1), 0x33FFFFFF)
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        (color and 0x00FFFFFF) or ((alpha.coerceIn(0,255)) shl 24)

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    /** Recursive-descent parser: + - * /, unary signs, decimals and parentheses. */
    private class ExpressionParser(private val input: String) {
        private var pos = 0
        fun parse(): Double {
            val result = expression()
            skip()
            if (pos != input.length) error("Unexpected token")
            return result
        }
        private fun expression(): Double {
            var v = term()
            while (true) {
                skip()
                when (peek()) {
                    '+' -> { pos++; v += term() }
                    '-' -> { pos++; v -= term() }
                    else -> return v
                }
            }
        }
        private fun term(): Double {
            var v = factor()
            while (true) {
                skip()
                when (peek()) {
                    '*' -> { pos++; v *= factor() }
                    '/' -> { pos++; val d = factor(); if (d == 0.0) error("Divide by zero"); v /= d }
                    else -> return v
                }
            }
        }
        private fun factor(): Double {
            skip()
            when (peek()) {
                '+' -> { pos++; return factor() }
                '-' -> { pos++; return -factor() }
                '(' -> {
                    pos++
                    val v = expression()
                    skip()
                    if (peek() != ')') error("Missing )")
                    pos++
                    return v
                }
            }
            val start = pos
            var dots = 0
            while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) {
                if (input[pos] == '.') dots++
                if (dots > 1) error("Invalid decimal")
                pos++
            }
            if (start == pos) error("Number expected")
            return input.substring(start, pos).toDouble()
        }
        private fun peek(): Char? = if (pos < input.length) input[pos] else null
        private fun skip() { while (pos < input.length && input[pos].isWhitespace()) pos++ }
    }
}
