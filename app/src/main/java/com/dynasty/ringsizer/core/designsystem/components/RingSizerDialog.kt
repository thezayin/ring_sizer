package com.dynasty.ringsizer.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors

enum class DialogTone {
    DEFAULT,
    WARNING,
    DESTRUCTIVE
}

@Composable
fun RingSizerDialog(
    title: String,
    body: String,
    actions: List<DialogAction>,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    dismissOnOutside: Boolean = true,
    tone: DialogTone = DialogTone.DEFAULT,
    highlightText: String? = null,
    badgeContent: (@Composable (tint: Color) -> Unit)? = null
) {
    val extended = MaterialTheme.ringSizerColors
    val badgeBg = when (tone) {
        DialogTone.DEFAULT -> extended.goldSoft
        DialogTone.WARNING -> extended.amberSoft
        DialogTone.DESTRUCTIVE -> extended.coralSoft
    }
    val badgeTint = when (tone) {
        DialogTone.DEFAULT -> extended.goldDeep
        DialogTone.WARNING -> extended.amber
        DialogTone.DESTRUCTIVE -> extended.coral
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = dismissOnOutside,
            dismissOnClickOutside = dismissOnOutside
        )
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = extended.card,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shadowElevation = 10.dp,
            modifier = modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 18.dp)
            ) {
                if (badgeContent != null) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(badgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        badgeContent(badgeTint)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                Text(
                    text = title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 25.sp,
                    letterSpacing = (-0.3).sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = body,
                    fontSize = 15.sp,
                    lineHeight = 22.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                        .verticalScroll(rememberScrollState())
                )

                if (!highlightText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(badgeBg)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = highlightText,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeTint
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    actions.forEach { action ->
                        DialogActionButton(action = action)
                    }
                }
            }
        }
    }
}

enum class DialogActionStyle {
    /** Filled ink button — the safe or expected choice */
    Main,
    /** Muted text button */
    Text,
    /** Soft coral tinted button — destructive */
    Destructive
}

data class DialogAction(
    val label: String,
    val style: DialogActionStyle,
    val onClick: () -> Unit
)

@Composable
private fun DialogActionButton(action: DialogAction) {
    val extended = MaterialTheme.ringSizerColors
    when (action.style) {
        DialogActionStyle.Main -> {
            Button(
                onClick = action.onClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onBackground,
                    contentColor = MaterialTheme.colorScheme.background
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            ) {
                Text(
                    text = action.label,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        DialogActionStyle.Text -> {
            TextButton(
                onClick = action.onClick,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text(
                    text = action.label,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        DialogActionStyle.Destructive -> {
            Button(
                onClick = action.onClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = extended.coralSoft,
                    contentColor = extended.coral
                ),
                elevation = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text(
                    text = action.label,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}