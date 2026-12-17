package com.oodova.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oodova.app.data.Lesson

private enum class LineStyle { POOL, PLACED }

@Composable
fun LessonScreen(
    lesson: Lesson,
    t: (String) -> String,
    onQuit: () -> Unit,
    onFinished: (earned: Int, correctCount: Int, failed: Boolean) -> Unit,
) {
    var taskIndex by remember { mutableIntStateOf(0) }
    var hearts by remember { mutableIntStateOf(5) }
    var earned by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var attempts by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<String?>(null) }
    var placed by remember { mutableStateOf(listOf<String>()) }
    var checked by remember { mutableStateOf(false) }
    var wasCorrect by remember { mutableStateOf(false) }

    val task = lesson.tasks[taskIndex]
    val pool = remember(taskIndex) { task.lines.shuffled() }

    fun resetTask() {
        selected = null
        placed = emptyList()
        checked = false
        wasCorrect = false
        attempts = 0
    }

    fun check() {
        val ok = when (task.type) {
            "fill_blank", "pick_output" -> selected != null && selected == task.answer
            "order_lines" -> placed == task.lines
            else -> false
        }
        checked = true
        wasCorrect = ok
        if (ok) {
            earned += if (attempts == 0) 10 else 5
            correctCount += 1
        } else {
            attempts += 1
            hearts -= 1
            if (hearts <= 0) {
                onFinished(earned, correctCount, true)
            }
        }
    }

    fun next() {
        if (taskIndex >= lesson.tasks.lastIndex) {
            onFinished(earned, correctCount, false)
        } else {
            taskIndex += 1
            resetTask()
        }
    }

    val canCheck = when (task.type) {
        "fill_blank", "pick_output" -> selected != null
        "order_lines" -> placed.size == task.lines.size
        else -> false
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Oo.White)
            .systemBarsPadding()
    ) {
        // Top bar: close, progress, hearts
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onQuit),
                contentAlignment = Alignment.Center,
            ) {
                Text("✕", color = Oo.Muted, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            }
            ChunkyProgress(
                progress = (taskIndex + if (checked && wasCorrect) 1 else 0).toFloat() / lesson.tasks.size,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp),
                color = Oo.Green,
                height = 14.dp,
            )
            HeartsRow(hearts)
        }

        // Question area
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            val promptKey = when (task.type) {
                "fill_blank" -> "fill_blank"
                "order_lines" -> "order_lines"
                else -> "pick_output"
            }
            Text(
                t(promptKey),
                color = Oo.Ink,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.height(16.dp))

            when (task.type) {
                "fill_blank" -> {
                    CodeBlock(task.code, replaceBlank = selected ?: "")
                    Spacer(Modifier.height(18.dp))
                    OptionList(task.options, selected) { opt ->
                        selected = if (selected == opt) null else opt
                    }
                }
                "pick_output" -> {
                    CodeBlock(task.code)
                    Spacer(Modifier.height(18.dp))
                    OptionList(task.options, selected) { opt ->
                        selected = if (selected == opt) null else opt
                    }
                }
                "order_lines" -> {
                    if (placed.isEmpty()) {
                        Text(
                            "1 → ${task.lines.size}",
                            color = Oo.Muted,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    for (line in placed) {
                        CodeLineCard(line = line, style = LineStyle.PLACED) {
                            placed = placed - line
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    if (placed.isNotEmpty()) Spacer(Modifier.height(10.dp))
                    for (line in pool.filter { it !in placed }) {
                        CodeLineCard(line = line, style = LineStyle.POOL) {
                            placed = placed + line
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        // Bottom bar: Check, or feedback after checking
        if (checked) {
            val ok = wasCorrect
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(if (ok) Oo.GreenLight else Oo.RedLight)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                if (ok) {
                    Text(
                        "🎉  ${t("correct")}",
                        color = Oo.GreenDark,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                } else {
                    Text(
                        "❌  ${t("wrong_answer")}",
                        color = Oo.RedDark,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(Modifier.height(4.dp))
                    val shownAnswer = if (task.type == "order_lines") {
                        task.lines.joinToString("  →  ")
                    } else {
                        task.answer
                    }
                    Text(
                        shownAnswer,
                        color = Oo.Ink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (task.explainKey.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        t(task.explainKey),
                        color = Oo.Ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                Spacer(Modifier.height(12.dp))
                ChunkyButton(
                    text = if (taskIndex >= lesson.tasks.lastIndex) t("finish") else t("next"),
                    onClick = { next() },
                    modifier = Modifier.fillMaxWidth(),
                    color = if (ok) Oo.Green else Oo.Blue,
                    shadow = if (ok) Oo.GreenDark else Oo.BlueDark,
                )
            }
        } else {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                ChunkyButton(
                    text = t("check"),
                    onClick = { check() },
                    enabled = canCheck,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun CodeBlock(code: String, replaceBlank: String? = null) {
    val shown = if (replaceBlank == null) {
        code
    } else {
        code.replace("___", replaceBlank.ifEmpty { "______" })
    }
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Oo.CodeBg)
            .padding(16.dp)
    ) {
        Text(
            shown,
            color = Oo.CodeText,
            fontFamily = FontFamily.Monospace,
            fontSize = 16.sp,
            lineHeight = 25.sp,
        )
    }
}

@Composable
private fun OptionList(options: List<String>, selected: String?, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        for (opt in options) {
            val isSelected = opt == selected
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSelected) Oo.BlueLight else Oo.White)
                    .border(2.dp, if (isSelected) Oo.Blue else Oo.Line, RoundedCornerShape(16.dp))
                    .clickable { onSelect(opt) }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    opt,
                    color = Oo.Ink,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun CodeLineCard(line: String, style: LineStyle, onClick: () -> Unit) {
    val placed = style == LineStyle.PLACED
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (placed) Oo.BlueLight else Oo.White)
            .border(2.dp, if (placed) Oo.Blue else Oo.Line, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(
            line,
            color = Oo.Ink,
            fontFamily = FontFamily.Monospace,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
