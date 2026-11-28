package com.link184.babycamera.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** The honey pill at the bottom of a screen, such as "Start receiving". */
@Composable
internal fun PrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 62.dp,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(height),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = BabyColors.Primary,
            contentColor = BabyColors.OnPrimary,
            disabledContainerColor = BabyColors.SurfaceVariant,
            disabledContentColor = BabyColors.OnSurfaceVariant.copy(alpha = 0.6f),
        ),
        contentPadding = PaddingValues(horizontal = 24.dp),
    ) {
        PillContent(text, icon, iconSize = 20.dp, gap = 10, fontSize = 17)
    }
}

/** A quiet pill on a dark surface with a thin outline, such as "Add a parent unit". */
@Composable
internal fun OutlinedPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 52.dp,
    filled: Boolean = true,
    borderAlpha: Float = 0.16f,
    content: @Composable RowScope.() -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(height),
        shape = CircleShape,
        border = BorderStroke(if (filled) 1.dp else 1.5.dp, BabyColors.outline(borderAlpha)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (filled) BabyColors.Surface else Color.Transparent,
            contentColor = BabyColors.OnSurface,
        ),
        contentPadding = PaddingValues(horizontal = 12.dp),
        content = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        },
    )
}

/** Honey text on the raised indigo, such as "Add a parent unit" in the baby unit's card. */
@Composable
internal fun TonalPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(48.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = BabyColors.SurfaceVariant,
            contentColor = BabyColors.Primary,
            disabledContainerColor = BabyColors.Surface,
            disabledContentColor = BabyColors.OnSurfaceMuted,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        PillContent(text, icon, iconSize = 18.dp, gap = 8, fontSize = 15)
    }
}

@Composable
private fun RowScope.PillContent(text: String, icon: ImageVector?, iconSize: Dp, gap: Int, fontSize: Int) {
    if (icon != null) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(iconSize))
        Box(Modifier.size(gap.dp))
    }
    Text(text, fontSize = fontSize.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
}

/** A round 44dp icon button on a card-coloured disc, such as the link test at the top. */
@Composable
internal fun RoundIconButton(icon: ImageVector, contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = BabyColors.Surface,
        contentColor = BabyColors.OnSurfaceVariant,
        border = BorderStroke(1.dp, BabyColors.outline(0.14f)),
        modifier = modifier.size(44.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(20.dp))
        }
    }
}

/** The small honey number in a pill, such as how many parents are paired. */
@Composable
internal fun CountBadge(count: Int) {
    Surface(shape = CircleShape, color = BabyColors.SurfaceVariant, contentColor = BabyColors.Primary) {
        Box(Modifier.defaultMinSize(24.dp, 24.dp).padding(horizontal = 7.dp), contentAlignment = Alignment.Center) {
            Text("$count", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}
