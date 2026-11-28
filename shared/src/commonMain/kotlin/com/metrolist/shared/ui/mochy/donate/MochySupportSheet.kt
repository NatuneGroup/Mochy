// Ported from Mochy Music by realidkroo. Licensed under GPL-3.0.
// Mochy's support sheet and its donate page, opened from About: the coffee girl under two rows of the app's name
// drifting past each other, a star for the repository, and the donation links once the project has any.

package com.metrolist.shared.ui.mochy.donate

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.app_name
import com.metrolist.shared.generated.resources.mochy_donate_character
import com.metrolist.shared.generated.resources.mochy_donate_dismiss
import com.metrolist.shared.generated.resources.mochy_donate_note
import com.metrolist.shared.generated.resources.mochy_donate_subtitle
import com.metrolist.shared.generated.resources.mochy_donate_thank_you_title
import com.metrolist.shared.generated.resources.mochy_support_body
import com.metrolist.shared.generated.resources.mochy_support_dismiss
import com.metrolist.shared.generated.resources.mochy_support_donate
import com.metrolist.shared.generated.resources.mochy_support_enjoying
import com.metrolist.shared.generated.resources.mochy_support_star
import com.metrolist.shared.generated.resources.mochy_support_title
import com.metrolist.shared.ui.components.ModalBottomSheet
import com.metrolist.shared.ui.mochy.pressBounce
import com.metrolist.shared.ui.theme.mochyInterFontFamily
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** A page the donate sheet links to. */
data class MochyDonationLink(
    val title: StringResource,
    val url: String,
)

/**
 * Where the donate page sends people. The project has no donation pages of its own yet; until one is added here
 * the support sheet leaves its donate button out.
 */
val MochyDonationLinks: List<MochyDonationLink> = emptyList()

// the art is 768 x 1013, solid down to 56% of her height and fading out below that
private const val CHARACTER_ASPECT = 1013f / 768f
private val CharacterTop = 24.dp

// the band ends around her chest, above where her fade starts, or the letters show through her
private const val BAND_ENDS_ON_CHARACTER = 0.53f

// the donate page's title tucks up over her faded bottom by this much
private val TitleOverlap = 18.dp

private val SheetSurface = Color(0xFF0B0B0C)
private val RowSurface = Color(0xFF161619)
private val SoftText = Color.White.copy(alpha = 0.72f)
private val MarqueeBlue = Color(0xFF9FC6E2)
private val MarqueeInk = Color(0xFFE6F0F7)

// the band is this many capital heights tall: two rows, the gap between them and a sliver under the bottom one
private const val BAND_IN_CAPS = 2.13f
private const val ROW_GAP_IN_CAPS = 0.1f
private const val TOP_TUCK_IN_CAPS = 0.04f
private const val WORD_GAP_IN_CAPS = 0.45f

// the bottom row starts this far through a word, so the two rows never line up
private const val BOTTOM_ROW_HEAD_START = 0.42f

// a long pause shouldn't make the words leap ahead when drawing resumes
private const val MAX_FRAME_STEP_NANOS = 50_000_000L
private val MarqueeSpeed = 34.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MochySupportSheet(
    visible: Boolean,
    repositoryUrl: String,
    onOpenUrl: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var donating by remember(visible) { mutableStateOf(false) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        isVisible = visible,
        containerColor = SheetSurface,
        contentColor = Color.White,
        dragHandle = null,
    ) {
        if (donating) {
            DonatePage(onOpenUrl = onOpenUrl, onDismiss = onDismiss)
        } else {
            SupportPage(
                onDonate = { donating = true }.takeIf { MochyDonationLinks.isNotEmpty() },
                onStar = { onOpenUrl(repositoryUrl) },
                onDismiss = onDismiss,
            )
        }
    }
}

@Composable
private fun SupportPage(
    onDonate: (() -> Unit)?,
    onStar: () -> Unit,
    onDismiss: () -> Unit,
) {
    val scroll = rememberScrollState()
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val characterWidth = characterWidth(maxWidth, maxHeight)
        val bandHeight = CharacterTop + characterWidth * CHARACTER_ASPECT * BAND_ENDS_ON_CHARACTER
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().verticalScroll(scroll),
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                NameMarquee(Modifier.fillMaxWidth().height(bandHeight))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(CharacterTop))
                    DonateCharacter(characterWidth)
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp),
            ) {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = stringResource(Res.string.mochy_support_enjoying),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SoftText,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(Res.string.mochy_support_title),
                    fontSize = 32.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1).sp,
                    textAlign = TextAlign.Center,
                    color = Color.White,
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = stringResource(Res.string.mochy_support_body),
                    fontSize = 13.5.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = SoftText,
                )
                Spacer(Modifier.height(20.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (onDonate != null) {
                            PillButton(stringResource(Res.string.mochy_support_donate), onDonate, Modifier.weight(1f))
                        }
                        PillButton(stringResource(Res.string.mochy_support_star), onStar, Modifier.weight(1f))
                    }
                    PillButton(stringResource(Res.string.mochy_support_dismiss), onDismiss, quiet = true)
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DonatePage(
    onOpenUrl: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val scroll = rememberScrollState()
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val characterWidth = characterWidth(maxWidth, maxHeight)
        Column(Modifier.fillMaxWidth().verticalScroll(scroll).padding(horizontal = 26.dp)) {
            Spacer(Modifier.height(CharacterTop))
            DonateCharacter(characterWidth, overlapBelow = TitleOverlap, modifier = Modifier.align(Alignment.CenterHorizontally))
            Text(
                text = stringResource(Res.string.mochy_donate_thank_you_title),
                fontSize = 36.sp,
                lineHeight = 40.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.2).sp,
                color = Color.White,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.mochy_donate_subtitle),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                color = SoftText,
            )
            Spacer(Modifier.height(24.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MochyDonationLinks.forEach { link ->
                    DonateLinkRow(stringResource(link.title)) { onOpenUrl(link.url) }
                }
            }
            Spacer(Modifier.height(22.dp))
            Text(
                text = stringResource(Res.string.mochy_donate_note),
                fontSize = 14.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                color = SoftText,
            )
            Spacer(Modifier.height(20.dp))
            PillButton(stringResource(Res.string.mochy_donate_dismiss), onDismiss, quiet = true)
            Spacer(Modifier.height(16.dp))
        }
    }
}

/** about half the sheet wide, but small enough on a short or sideways screen that the words still fit */
private fun characterWidth(
    maxWidth: Dp,
    maxHeight: Dp,
): Dp = minOf(maxWidth * 0.46f, maxHeight * 0.44f / CHARACTER_ASPECT).coerceIn(120.dp, 250.dp)

@Composable
private fun DonateCharacter(
    width: Dp,
    modifier: Modifier = Modifier,
    overlapBelow: Dp = 0.dp,
) {
    val height = width * CHARACTER_ASPECT
    // takes up less room than she's tall, so whatever comes next can sit over her faded bottom
    Box(modifier.size(width, height - overlapBelow), contentAlignment = Alignment.TopCenter) {
        Image(
            painter = painterResource(Res.drawable.mochy_donate_character),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(width, height),
        )
    }
}

@Composable
private fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    quiet: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            modifier
                .pressBounce(interaction, pressedScale = 0.97f)
                .fillMaxWidth()
                .height(48.dp)
                .clip(CircleShape)
                .background(RowSurface)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
            color = if (quiet) Color.White.copy(alpha = 0.38f) else Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DonateLinkRow(
    title: String,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .pressBounce(interaction, pressedScale = 0.97f)
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(RowSurface)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick)
                .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.3).sp,
            color = Color.White.copy(alpha = 0.88f),
        )
    }
}

/** two rows of the app's name on the blue band, the top one drifting right and the bottom one left */
@Composable
private fun NameMarquee(modifier: Modifier) {
    val name = stringResource(Res.string.app_name).uppercase()
    val measurer = rememberTextMeasurer()
    val font = mochyInterFontFamily()
    val speedPx = with(LocalDensity.current) { MarqueeSpeed.toPx() }
    val elapsedNanos = remember { mutableLongStateOf(0L) }
    // frame clock driven, so it stops with the sheet and while the app is away
    LaunchedEffect(Unit) {
        var last = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                elapsedNanos.longValue += (now - last).coerceAtMost(MAX_FRAME_STEP_NANOS)
                last = now
            }
        }
    }
    Box(
        modifier
            .clipToBounds()
            .drawWithCache {
                // the words are laid out once per size; each frame only slides them
                val cap = size.height / BAND_IN_CAPS
                val layout =
                    measurer.measure(
                        name,
                        TextStyle(
                            fontFamily = font,
                            fontWeight = FontWeight.Bold,
                            // the font's capital is about 0.73 of its size, so this sets the capital height
                            fontSize = (cap / 0.73f).toSp(),
                            letterSpacing = (-0.03).em,
                            color = MarqueeInk,
                        ),
                    )
                val ascentGap = layout.firstBaseline - cap
                val unit = layout.size.width + cap * WORD_GAP_IN_CAPS

                fun DrawScope.row(
                    startX: Float,
                    capTop: Float,
                ) {
                    var x = startX
                    while (x < size.width) {
                        drawText(layout, topLeft = Offset(x, capTop - ascentGap))
                        x += unit
                    }
                }
                onDrawBehind {
                    drawRect(MarqueeBlue)
                    val travelled = elapsedNanos.longValue / 1_000_000_000.0 * speedPx
                    row((travelled % unit).toFloat() - unit, -cap * TOP_TUCK_IN_CAPS)
                    row(-((travelled + unit * BOTTOM_ROW_HEAD_START) % unit).toFloat(), cap * (1f - TOP_TUCK_IN_CAPS + ROW_GAP_IN_CAPS))
                }
            },
    )
}
