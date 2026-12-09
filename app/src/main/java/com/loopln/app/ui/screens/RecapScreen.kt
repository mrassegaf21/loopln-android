package com.loopln.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val RayoBaseCream = Color(0xFFF6EFE2)
private val RayoCardIvory = Color(0xFFFCF7EE)
private val RayoTerracotta = Color(0xFFC84635)
private val RayoMustard = Color(0xFFF5B73E)
private val RayoBlushPink = Color(0xFFF7B7C4)
private val RayoSkyBlue = Color(0xFFB4CFE0)
private val RayoEspresso = Color(0xFF231F1E)
private val RayoTaupe = Color(0xFF6E615A)

private fun Modifier.raisedCardSurface(
    baseColor: Color,
    highlightColor: Color = Color.White,
    shape: Shape = RoundedCornerShape(28.dp),
    elevation: Dp = 10.dp
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        clip = false,
        ambientColor = RayoEspresso.copy(alpha = 0.12f),
        spotColor = RayoEspresso.copy(alpha = 0.20f)
    )
    .clip(shape)
    .background(
        brush = Brush.verticalGradient(
            0.0f to highlightColor.copy(alpha = 0.72f),
            0.16f to baseColor,
            1.0f to baseColor
        )
    )

@Composable
private fun RecapBanner(
    title: String = "Recap",
    subtitle: String = "Ringkasan rencana, patungan, dan kenangan bareng teman"
) {
    val bannerShape = RoundedCornerShape(28.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .raisedCardSurface(
                baseColor = RayoTerracotta,
                highlightColor = Color(0xFFE56A58),
                shape = bannerShape,
                elevation = 12.dp
            )
    ) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 30.dp, y = (-30).dp)
                .size(120.dp)
                .background(RayoMustard.copy(alpha = 0.9f), CircleShape)
        )
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-48).dp, y = 28.dp)
                .size(72.dp)
                .background(RayoBlushPink.copy(alpha = 0.55f), CircleShape)
        )
        Column(
            Modifier.padding(start = 24.dp, end = 64.dp, top = 28.dp, bottom = 28.dp)
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun RecapScreen(
    hangoutCount: Int = 0,
    totalBill: String = "Rp 0",
    memoryCount: Int = 0
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RayoBaseCream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { RecapBanner() }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(RayoBlushPink.copy(alpha = 0.65f))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = hangoutCount.toString(),
                        color = RayoEspresso,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Rencana",
                        color = RayoTaupe,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(RayoSkyBlue.copy(alpha = 0.55f))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = memoryCount.toString(),
                        color = RayoEspresso,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Kenangan",
                        color = RayoTaupe,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(RayoCardIvory)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Total Patungan",
                    color = RayoTaupe,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = totalBill,
                    color = RayoEspresso,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}