package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.AppLanguage
import com.example.ui.components.ElectricPrimaryButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GymLogoBadge
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WelcomeScreen(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onGetStarted: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val isInspection = LocalInspectionMode.current
    val previewPainter = if (isInspection) {
        painterResource(R.drawable.img_welcome_studio)
    } else null
    val imageRequest = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.img_welcome_studio)
            .allowHardware(false)
            .crossfade(true)
            .build()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MatteBlack)
    ) {
        // Full-bleed luxury dark gym studio photography
        AsyncImage(
            model = imageRequest,
            contentDescription = "Luxury dark gym interior",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Architectural matte-black #080B12 vignette framing the futuristic electric-blue neon portal
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to MatteBlack.copy(alpha = 0.56f),
                            0.32f to MatteBlack.copy(alpha = 0.12f),
                            0.58f to Navy900.copy(alpha = 0.62f),
                            0.80f to MatteBlack.copy(alpha = 0.92f),
                            1.0f to MatteBlack
                        )
                    )
                )
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            val isCompactWidth = maxWidth < 380.dp
            val minScreenHeight = maxHeight

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minScreenHeight)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top bar: minimal brand chip + trilingual switcher (stacks cleanly on narrow screens)
                if (isCompactWidth) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        SaasOriginChip()
                        LanguageSelectorRow(
                            selected = selectedLanguage,
                            onSelect = onSelectLanguage,
                            onDarkSurface = true
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SaasOriginChip()
                        LanguageSelectorRow(
                            selected = selectedLanguage,
                            onSelect = onSelectLanguage,
                            onDarkSurface = true
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Bottom luxury typography lockup + glass feature chips + electric CTA
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 540.dp)
                        .align(Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        GymLogoBadge(
                            initials = "JG",
                            primaryColor = ElectricBlue500,
                            secondaryColor = ElectricBlue700,
                            size = 54.dp
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = strings.appTitle,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.5).sp
                                ),
                                color = PureWhite
                            )
                            Text(
                                text = strings.platformSubtitle.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = ElectricBlue400,
                                    letterSpacing = 1.1.sp
                                )
                            )
                        }
                    }

                    Text(
                        text = strings.welcomeTagline,
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 23.sp),
                        color = Color(0xFFD5E1F2)
                    )

                    // Restrained glassmorphism highlight strip
                    GlassCard(
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WelcomeFeaturePill(Icons.Rounded.Lock, "Tenant Isolated")
                            WelcomeFeaturePill(Icons.Rounded.Palette, "White-Label")
                            WelcomeFeaturePill(Icons.Rounded.QrCode2, "QR Access")
                        }
                    }

                    ElectricPrimaryButton(
                        text = strings.welcomeGetStarted,
                        onClick = onGetStarted,
                        trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("welcome_get_started_btn")
                    )

                    Text(
                        text = strings.welcomeFooter,
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate400.copy(alpha = 0.85f),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

@Composable
private fun SaasOriginChip() {
    Surface(
        color = Navy900.copy(alpha = 0.72f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(0.85.dp, ElectricBlue400.copy(alpha = 0.42f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(ElectricBlue400, RoundedCornerShape(50))
            )
            Text(
                text = "INDIA SaaS",
                color = PureWhite,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WelcomeFeaturePill(icon: ImageVector, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ElectricBlue400,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = CrispInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
