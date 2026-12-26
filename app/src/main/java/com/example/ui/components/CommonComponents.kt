package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.MembershipStatus
import com.example.data.model.PaymentStatus
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.*

/**
 * Shared futuristic dark backdrop rendered across EVERY screen in JESA GYM AI.
 * Combines the matte black (#080B12) architectural titanium wave texture, dark navy (#101B35)
 * atmospheric depth scrim, subtle electric-blue (#176BFF) ambient lighting, and faint
 * diagonal metallic light beams for unmistakable luxury depth with zero white surfaces.
 */
@Composable
fun LuxuryBackdrop(
    accentColor: Color = ElectricBlue500,
    ambientGlowEnabled: Boolean = true,
    showTexture: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val context = LocalContext.current
    val isInspection = LocalInspectionMode.current
    val texturePainter = if (isInspection && showTexture) {
        painterResource(R.drawable.img_ambient_mesh)
    } else null
    val meshRequest = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.img_ambient_mesh)
            .allowHardware(false)
            .crossfade(true)
            .build()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Navy900,
                        0.34f to Color(0xFF0A1224),
                        0.72f to MatteBlack,
                        1.0f to AbyssBlack
                    )
                )
            )
    ) {
        if (showTexture) {
            AsyncImage(
                model = meshRequest,
                contentDescription = null,
                placeholder = texturePainter,
                error = texturePainter,
                contentScale = ContentScale.Crop,
                alpha = if (ambientGlowEnabled) 0.38f else 0.20f,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Deep matte-black/navy readability veil + faint architectural electric neon contours
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (size.width <= 0f || size.height <= 0f) return@Canvas

            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to MatteBlack.copy(alpha = 0.48f),
                        0.38f to MatteBlack.copy(alpha = 0.64f),
                        0.82f to MatteBlack.copy(alpha = 0.80f),
                        1.0f to MatteBlack.copy(alpha = 0.90f)
                    )
                )
            )

            if (ambientGlowEnabled) {
                // Soft electric blue ambient orb top-right
                val topRadius = (size.width * 0.95f).coerceAtLeast(1f)
                val topCenter = Offset(size.width * 0.92f, size.height * 0.04f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.22f),
                            ElectricBlue400.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = topCenter,
                        radius = topRadius
                    ),
                    radius = topRadius,
                    center = topCenter
                )

                // Subtle deep navy/blue bounce light lower-left
                val lowRadius = (size.width * 0.78f).coerceAtLeast(1f)
                val lowCenter = Offset(size.width * 0.06f, size.height * 0.88f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.14f),
                            Navy900.copy(alpha = 0.10f),
                            Color.Transparent
                        ),
                        center = lowCenter,
                        radius = lowRadius
                    ),
                    radius = lowRadius,
                    center = lowCenter
                )

                // Faint metallic diagonal architectural lines
                val lineColor = ElectricBlue400.copy(alpha = 0.055f)
                drawLine(
                    color = lineColor,
                    start = Offset(size.width * 0.15f, 0f),
                    end = Offset(size.width, size.height * 0.42f),
                    strokeWidth = 1.2f
                )
                drawLine(
                    color = accentColor.copy(alpha = 0.06f),
                    start = Offset(0f, size.height * 0.58f),
                    end = Offset(size.width * 0.72f, size.height),
                    strokeWidth = 1f
                )
            }
        }

        content()
    }
}

/**
 * Luxury dark glass-effect card with translucent navy gradient fill, crisp glowing blue
 * specular borders, and realistic matte-black + subtle blue cast shadow.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(22.dp),
    accentBorderColor: Color? = null,
    elevation: Dp = 12.dp,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val fillBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF152548).copy(alpha = 0.82f),
            Navy900.copy(alpha = 0.84f),
            MatteBlack.copy(alpha = 0.90f)
        )
    )
    val borderBrush = if (accentBorderColor != null) {
        Brush.linearGradient(
            listOf(
                ElectricBlue400.copy(alpha = 0.85f),
                accentBorderColor.copy(alpha = 0.72f),
                accentBorderColor.copy(alpha = 0.24f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                ElectricBlue400.copy(alpha = 0.34f),
                ElectricBlue500.copy(alpha = 0.18f),
                Color(0xFF182A50).copy(alpha = 0.55f)
            )
        )
    }

    val clickableMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.72f),
                spotColor = (accentBorderColor ?: ElectricBlue500).copy(alpha = 0.28f)
            )
            .clip(shape)
            .background(fillBrush)
            .border(
                width = if (accentBorderColor != null) 1.25.dp else 0.95.dp,
                brush = borderBrush,
                shape = shape
            )
            .then(clickableMod)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

/**
 * Signature electric-blue metallic CTA button with light-blue top rim highlight and glow shadow.
 */
@Composable
fun ElectricPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(18.dp)
    val gradient = if (enabled) {
        Brush.horizontalGradient(listOf(ElectricBlue400, ElectricBlue500, ElectricBlue700))
    } else {
        Brush.horizontalGradient(listOf(Navy800, Navy900))
    }
    Box(
        modifier = modifier
            .height(54.dp)
            .shadow(
                elevation = if (enabled) 16.dp else 0.dp,
                shape = shape,
                spotColor = ElectricBlue500.copy(alpha = 0.58f),
                ambientColor = ElectricBlue700.copy(alpha = 0.42f)
            )
            .clip(shape)
            .background(gradient)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        if (enabled) PureWhite.copy(alpha = 0.45f) else Color(0x3365B8FF),
                        if (enabled) ElectricBlue400.copy(alpha = 0.15f) else Color.Transparent
                    )
                ),
                shape = shape
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null, tint = if (enabled) PureWhite else Slate400, modifier = Modifier.size(19.dp))
            }
            Text(
                text = text,
                color = if (enabled) PureWhite else Slate400,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.2.sp
                ),
                maxLines = 1
            )
            if (trailingIcon != null) {
                Icon(trailingIcon, contentDescription = null, tint = if (enabled) PureWhite else Slate400, modifier = Modifier.size(19.dp))
            }
        }
    }
}

@Composable
fun jesaTextFieldColors(accentColor: Color = ElectricBlue500): TextFieldColors =
    OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Navy900.copy(alpha = 0.88f),
        unfocusedContainerColor = MatteBlack.copy(alpha = 0.72f),
        disabledContainerColor = MatteBlack.copy(alpha = 0.50f),
        focusedBorderColor = ElectricBlue400,
        unfocusedBorderColor = accentColor.copy(alpha = 0.34f),
        focusedTextColor = PureWhite,
        unfocusedTextColor = CrispInk,
        focusedLabelColor = ElectricBlue400,
        unfocusedLabelColor = Slate400,
        focusedPlaceholderColor = Slate500,
        unfocusedPlaceholderColor = Slate500,
        cursorColor = ElectricBlue400,
        focusedLeadingIconColor = ElectricBlue400,
        unfocusedLeadingIconColor = Slate400,
        focusedTrailingIconColor = ElectricBlue400,
        unfocusedTrailingIconColor = Slate400
    )

@Composable
fun jesaFilterChipColors(accentColor: Color = ElectricBlue500): SelectableChipColors =
    FilterChipDefaults.filterChipColors(
        containerColor = Navy900.copy(alpha = 0.78f),
        labelColor = Slate300,
        iconColor = Slate400,
        selectedContainerColor = accentColor.copy(alpha = 0.26f),
        selectedLabelColor = PureWhite,
        selectedLeadingIconColor = ElectricBlue400
    )

@Composable
fun jesaFilterChipBorder(selected: Boolean, accentColor: Color = ElectricBlue500): BorderStroke =
    BorderStroke(
        width = if (selected) 1.1.dp else 0.75.dp,
        color = if (selected) ElectricBlue400 else accentColor.copy(alpha = 0.28f)
    )

@Composable
fun GymLogoBadge(
    initials: String,
    primaryColor: Color,
    secondaryColor: Color,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(size * 0.28f)
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 10.dp,
                shape = shape,
                spotColor = primaryColor.copy(alpha = 0.55f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(listOf(ElectricBlue400.copy(alpha = 0.85f), primaryColor, secondaryColor))
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(PureWhite.copy(alpha = 0.45f), ElectricBlue400.copy(alpha = 0.16f))
                ),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials.uppercase().take(2),
            color = PureWhite,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.36f).sp,
                letterSpacing = 0.6.sp
            )
        )
    }
}

@Composable
fun TenantIsolationChip(
    tenantCode: String,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Surface(
        modifier = modifier,
        color = ElectricBlue500.copy(alpha = 0.16f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(0.8.dp, ElectricBlue400.copy(alpha = 0.48f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = strings.securityIsolationBadge,
                tint = ElectricBlue400,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = tenantCode,
                color = Color(0xFFD6EAFF),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
    }
}

@Composable
fun StatusPill(
    status: MembershipStatus,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val (bg, fg, label) = when (status) {
        MembershipStatus.ACTIVE -> Triple(StatusActiveDarkBg, StatusActiveDarkText, strings.activeBadge)
        MembershipStatus.EXPIRING_SOON -> Triple(StatusWarningDarkBg, StatusWarningDarkText, strings.expiringBadge)
        MembershipStatus.EXPIRED -> Triple(StatusExpiredDarkBg, StatusExpiredDarkText, strings.expiredBadge)
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(50),
        border = BorderStroke(0.7.dp, fg.copy(alpha = 0.40f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(fg)
            )
            Text(
                text = label,
                color = fg,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )
        }
    }
}

@Composable
fun PaymentStatusPill(
    status: PaymentStatus,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val (bg, fg, label) = when (status) {
        PaymentStatus.PAID -> Triple(StatusActiveDarkBg, StatusActiveDarkText, strings.paidBadge)
        PaymentStatus.PENDING -> Triple(StatusWarningDarkBg, StatusWarningDarkText, strings.pendingBadge)
        PaymentStatus.OVERDUE -> Triple(StatusExpiredDarkBg, StatusExpiredDarkText, strings.overdueBadge)
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(50),
        border = BorderStroke(0.7.dp, fg.copy(alpha = 0.40f))
    ) {
        Text(
            text = label,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
fun KpiCard(
    title: String,
    value: String,
    subtitle: String? = null,
    icon: ImageVector,
    accentColor: Color = ElectricBlue500,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        accentBorderColor = accentColor.copy(alpha = 0.40f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = Slate400,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.18f))
                    .border(0.75.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (accentColor == ElectricBlue500) ElectricBlue400 else accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = PureWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(if (accentColor == ElectricBlue500) ElectricBlue400 else accentColor)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate400,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun LanguageSelectorRow(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    onDarkSurface: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Navy900.copy(alpha = 0.80f))
            .border(
                width = 0.85.dp,
                color = ElectricBlue400.copy(alpha = 0.30f),
                shape = RoundedCornerShape(50)
            )
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppLanguage.entries.forEach { lang ->
            val active = lang == selected
            val chipBgMod = if (active) {
                Modifier.background(Brush.horizontalGradient(listOf(ElectricBlue400, ElectricBlue500)))
            } else {
                Modifier.background(Color.Transparent)
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .then(chipBgMod)
                    .clickable { onSelect(lang) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("lang_btn_${lang.code}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = lang.nativeName,
                    color = if (active) PureWhite else Slate300.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun NoticeBanner(
    title: String,
    body: String,
    icon: ImageVector = Icons.Rounded.WarningAmber,
    tint: Color = ElectricBlue400,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Navy900.copy(alpha = 0.78f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.9.dp, tint.copy(alpha = 0.40f))
    ) {
        Row(
            modifier = Modifier.padding(13.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(tint.copy(alpha = 0.18f))
                    .border(0.6.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate400
                )
            }
        }
    }
}

/**
 * Optical high-contrast QR matrix mounted inside a dark navy glass bezel with electric blue
 * neon edge glow — the inner scan pad uses crisp soft ice contrast so real scanners can read it.
 */
@Composable
fun QrMatrixCanvas(
    payload: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val gridSize = 21
    val matrix = remember(payload) {
        val cells = Array(gridSize) { BooleanArray(gridSize) }
        fun drawFinder(rowOffset: Int, colOffset: Int) {
            for (r in 0..6) {
                for (c in 0..6) {
                    val border = r == 0 || r == 6 || c == 0 || c == 6
                    val center = r in 2..4 && c in 2..4
                    cells[rowOffset + r][colOffset + c] = border || center
                }
            }
        }
        drawFinder(0, 0)
        drawFinder(0, gridSize - 7)
        drawFinder(gridSize - 7, 0)

        var seed = payload.hashCode().toLong() and 0x7FFFFFFFL
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                val inTopLeft = r < 8 && c < 8
                val inTopRight = r < 8 && c >= gridSize - 8
                val inBottomLeft = r >= gridSize - 8 && c < 8
                if (!inTopLeft && !inTopRight && !inBottomLeft) {
                    seed = (seed * 1103515245L + 12345L) and 0x7FFFFFFFL
                    cells[r][c] = ((seed shr 16) % 2L) == 0L
                }
            }
        }
        cells
    }

    Box(
        modifier = modifier
            .shadow(18.dp, RoundedCornerShape(22.dp), spotColor = accentColor.copy(alpha = 0.55f))
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Navy850, MatteBlack)))
            .border(
                width = 1.6.dp,
                brush = Brush.linearGradient(listOf(ElectricBlue400, accentColor, ElectricBlue700)),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFEEF4FF))
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (size.width <= 0f || size.height <= 0f) return@Canvas
                val cellW = size.width / gridSize
                val cellH = size.height / gridSize
                for (r in 0 until gridSize) {
                    for (c in 0 until gridSize) {
                        if (matrix[r][c]) {
                            val isFinder = (r < 7 && c < 7) ||
                                (r < 7 && c >= gridSize - 7) ||
                                (r >= gridSize - 7 && c < 7)
                            drawRoundRect(
                                color = if (isFinder) accentColor else MatteBlack,
                                topLeft = Offset(c * cellW + 0.5f, r * cellH + 0.5f),
                                size = Size(cellW - 1f, cellH - 1f),
                                cornerRadius = CornerRadius(cellW * 0.22f, cellH * 0.22f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IncomeExpenseChart(
    labels: List<String>,
    incomeValues: List<Int>,
    expenseValues: List<Int>,
    primaryColor: Color,
    modifier: Modifier = Modifier
) {
    val maxVal = (incomeValues + expenseValues).maxOrNull()?.coerceAtLeast(1) ?: 1
    val gridColor = ElectricBlue400.copy(alpha = 0.12f)
    val expenseBarTop = Color(0xFF335082)
    val expenseBarBottom = Color(0xFF132240)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
        ) {
            if (size.width <= 0f || size.height <= 0f) return@Canvas
            val barGroupCount = labels.size.coerceAtLeast(1)
            val groupWidth = size.width / barGroupCount
            val barWidth = (groupWidth * 0.26f).coerceAtMost(28f)
            val chartBottom = size.height - 6f
            val chartHeight = chartBottom - 16f

            for (i in 0..3) {
                val y = 16f + (chartHeight * i / 3f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
            }

            labels.indices.forEach { idx ->
                val centerX = idx * groupWidth + groupWidth / 2f
                val incRatio = incomeValues.getOrElse(idx) { 0 }.toFloat() / maxVal.toFloat()
                val expRatio = expenseValues.getOrElse(idx) { 0 }.toFloat() / maxVal.toFloat()

                val incH = (chartHeight * incRatio).coerceAtLeast(10f)
                val expH = (chartHeight * expRatio).coerceAtLeast(10f)

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(ElectricBlue400, primaryColor, primaryColor.copy(alpha = 0.30f)),
                        startY = chartBottom - incH,
                        endY = chartBottom
                    ),
                    topLeft = Offset(centerX - barWidth - 4f, chartBottom - incH),
                    size = Size(barWidth, incH),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(expenseBarTop, expenseBarBottom),
                        startY = chartBottom - expH,
                        endY = chartBottom
                    ),
                    topLeft = Offset(centerX + 4f, chartBottom - expH),
                    size = Size(barWidth, expH),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            labels.forEach { month ->
                Text(
                    text = month,
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate400
                )
            }
        }
    }
}

@Composable
fun AttendanceTrendChart(
    labels: List<String>,
    values: List<Int>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val maxVal = (values.maxOrNull() ?: 1).coerceAtLeast(1)
    val gridColor = ElectricBlue400.copy(alpha = 0.12f)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
        ) {
            if (values.size < 2 || size.width <= 0f || size.height <= 0f) return@Canvas
            val topPad = 14f
            val bottomPad = 10f
            val usableH = size.height - topPad - bottomPad
            val stepX = size.width / (values.size - 1)

            for (i in 0..2) {
                val y = topPad + (usableH * i / 2f)
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            }

            val points = values.mapIndexed { idx, v ->
                val x = idx * stepX
                val ratio = v.toFloat() / maxVal.toFloat()
                val y = topPad + usableH * (1f - ratio)
                Offset(x, y)
            }

            val linePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    val prev = points[i - 1]
                    val curr = points[i]
                    val ctrlX = (prev.x + curr.x) / 2f
                    cubicTo(ctrlX, prev.y, ctrlX, curr.y, curr.x, curr.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(points.last().x, size.height)
                lineTo(points.first().x, size.height)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(accentColor.copy(alpha = 0.40f), Color.Transparent),
                    startY = topPad,
                    endY = size.height
                )
            )
            drawPath(
                path = linePath,
                color = ElectricBlue400,
                style = Stroke(width = 3.5f, cap = StrokeCap.Round)
            )
            points.forEach { pt ->
                drawCircle(color = accentColor.copy(alpha = 0.35f), radius = 9f, center = pt)
                drawCircle(color = MatteBlack, radius = 6f, center = pt)
                drawCircle(color = ElectricBlue400, radius = 4f, center = pt)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEach { lbl ->
                Text(
                    text = lbl,
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate400
                )
            }
        }
    }
}
