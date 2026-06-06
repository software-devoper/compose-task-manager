package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.drawBehind

/**
 * A beautiful ambient background drawing dynamic real-time neon/glowing gradients
 * behind the app's components to achieve authentic Glassmorphism depth and blur effects.
 */
@Composable
fun GlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = com.example.ui.theme.LocalIsDark.current
    val bgStart = if (isDark) Color(0xFF0F172A) else Color(0xFFEEF2FF)
    val bgEnd = if (isDark) Color(0xFF080D1A) else Color(0xFFE0E7FF)
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                // Main subtle gradient base
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(bgStart, bgEnd)
                    )
                )
                
                // Outer glow light leaks (Glassmorphism spheres)
                if (isDark) {
                    // Holographic purple glow in top right
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF8B5CF6).copy(alpha = 0.22f), Color.Transparent),
                            radius = size.width * 0.9f
                        ),
                        center = Offset(size.width * 0.9f, size.height * 0.15f),
                        radius = size.width * 0.9f
                    )
                    // Holographic cyan/neon blue glow in mid/bottom left
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF06B6D4).copy(alpha = 0.18f), Color.Transparent),
                            radius = size.width * 1.0f
                        ),
                        center = Offset(size.width * 0.05f, size.height * 0.6f),
                        radius = size.width * 1.0f
                    )
                    // Subtler secondary indigo glow in bottom right
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF4F46E5).copy(alpha = 0.18f), Color.Transparent),
                            radius = size.width * 0.8f
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.9f),
                        radius = size.width * 0.8f
                    )
                } else {
                    // Soft light-theme organic gradients (Blue/Lavender/Cyan)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF818CF8).copy(alpha = 0.35f), Color.Transparent),
                            radius = size.width * 0.9f
                        ),
                        center = Offset(size.width * 0.1f, size.height * 0.1f),
                        radius = size.width * 0.9f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.35f), Color.Transparent),
                            radius = size.width * 0.9f
                        ),
                        center = Offset(size.width * 0.9f, size.height * 0.85f),
                        radius = size.width * 0.9f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFC084FC).copy(alpha = 0.25f), Color.Transparent),
                            radius = size.width * 0.8f
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.4f),
                        radius = size.width * 0.8f
                    )
                }
            }
    ) {
        content()
    }
}

/**
 * A frosted glass container with a subtle white border, customizable elevation and alpha.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    borderColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = com.example.ui.theme.LocalIsDark.current
    val glassBg = if (isDark) {
        Color(0xFF1E293B).copy(alpha = 0.45f) // Deep glass cards with transparency
    } else {
        Color.White.copy(alpha = 0.55f) // Frosted glass light mode cards
    }
    
    val borderCol = borderColor ?: if (isDark) {
        Color.White.copy(alpha = 0.11f) // Ultra fine glow margin
    } else {
        Color.White.copy(alpha = 0.8f) // White glowing edge
    }

    val cardModifier = modifier
        .fillMaxWidth()
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .background(
            color = glassBg,
            shape = RoundedCornerShape(24.dp)
        )
        .border(
            width = 1.dp,
            color = borderCol,
            shape = RoundedCornerShape(24.dp)
        )
    
    Column(
        modifier = cardModifier.padding(20.dp),
        content = content
    )
}

/**
 * Redesigned TaskButton utilizing active blue-to-purple gradient transitions,
 * glowing underlay soft shadows, and rounded profiles for light and dark modes.
 */
@Composable
fun TaskButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    enabled: Boolean = true
) {
    val isDark = com.example.ui.theme.LocalIsDark.current
    // Neon blue to purple accent gradient
    val startColor = if (isDark) Color(0xFF06B6D4) else Color(0xFF2563EB)
    val endColor = if (isDark) Color(0xFF8B5CF6) else Color(0xFF7C3AED)
    
    val buttonBrush = Brush.horizontalGradient(
        colors = listOf(startColor, endColor)
    )

    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .drawBehind {
                if (isDark && enabled && !isLoading) {
                    // Soft glowing underlay shadow matching accent gradient
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(startColor.copy(alpha = 0.35f), Color.Transparent),
                            radius = size.width * 0.6f
                        ),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(28.dp.toPx(), 28.dp.toPx()),
                        alpha = 0.85f
                    )
                }
            }
            .background(brush = buttonBrush, shape = RoundedCornerShape(20.dp))
            .testTag("button_$text"),
        enabled = enabled && !isLoading,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContainerColor = Color.Gray.copy(alpha = 0.2f),
            disabledContentColor = Color.White.copy(alpha = 0.4f)
        ),
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues()
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 3.dp
                )
            } else {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

/**
 * Premium glassmorphic styled text field with faint transparent inputs,
 * dynamic glowing boundaries when focused, and modern spacing.
 */
@Composable
fun TaskTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    val isDark = com.example.ui.theme.LocalIsDark.current
    
    val containerColor = if (isDark) {
        Color(0xFF1E293B).copy(alpha = 0.32f)
    } else {
        Color.White.copy(alpha = 0.5f)
    }

    val outlineColor = if (isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color.White.copy(alpha = 0.7f) // White glass edge glow
    }

    val focusedOutlineColor = if (isDark) {
        Color(0xFF06B6D4).copy(alpha = 0.8f) // Neon glow
    } else {
        Color(0xFF2563EB).copy(alpha = 0.8f) // Gradient start
    }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.bodyMedium) },
        modifier = modifier
            .fillMaxWidth()
            .testTag("input_$label"),
        leadingIcon = leadingIcon?.let { { Icon(it, contentDescription = null, tint = if (isDark) Color(0xFF06B6D4) else Color(0xFF2563EB)) } },
        isError = isError,
        shape = RoundedCornerShape(20.dp),
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        textStyle = MaterialTheme.typography.bodyLarge,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = focusedOutlineColor,
            unfocusedBorderColor = outlineColor,
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            focusedLabelColor = if (isDark) Color(0xFF06B6D4) else Color(0xFF2563EB),
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            errorContainerColor = containerColor
        )
    )
}
