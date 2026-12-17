package com.oodova.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oodova.app.data.Catalog
import com.oodova.app.data.Progress

@Composable
fun SettingsScreen(
    catalog: Catalog,
    progress: Progress,
    t: (String) -> String,
    onBack: () -> Unit,
    onLanguage: (String) -> Unit,
    onReset: () -> Unit,
) {
    var showReset by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Oo.White)
            .systemBarsPadding()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Oo.Surface)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Text("←", color = Oo.Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.width(12.dp))
            Text(t("settings"), color = Oo.Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(6.dp))
            Text(t("language"), color = Oo.Ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(10.dp))
            for (lang in catalog.languages) {
                val selected = lang.code == progress.language
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) Oo.GreenLight else Oo.White)
                        .border(2.dp, if (selected) Oo.Green else Oo.Line, RoundedCornerShape(14.dp))
                        .clickable { onLanguage(lang.code) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(lang.native, color = Oo.Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Text(lang.english, color = Oo.Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    if (selected) {
                        Text("✓", color = Oo.GreenDark, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(t("about"), color = Oo.Ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(8.dp))
            OoCard(Modifier.fillMaxWidth(), bg = Oo.Surface, borderColor = Oo.Surface) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Mascot(Modifier.size(44.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Oodova", color = Oo.Green, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(t("app_tagline"), color = Oo.Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(t("version"), color = Oo.Muted, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
            Spacer(Modifier.height(16.dp))
            ChunkyButton(
                text = t("reset_progress"),
                onClick = { showReset = true },
                color = Oo.Red,
                shadow = Oo.RedDark,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showReset) {
        AlertDialog(
            onDismissRequest = { showReset = false },
            containerColor = Oo.White,
            title = { Text(t("reset_progress"), fontWeight = FontWeight.ExtraBold) },
            text = { Text(t("reset_confirm")) },
            confirmButton = {
                TextButton(onClick = {
                    showReset = false
                    onReset()
                }) {
                    Text(t("reset"), color = Oo.Red, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReset = false }) {
                    Text(t("cancel"), color = Oo.Muted, fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}
