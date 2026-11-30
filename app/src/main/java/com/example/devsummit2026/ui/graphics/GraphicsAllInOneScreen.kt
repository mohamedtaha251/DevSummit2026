package com.example.devsummit2026.ui.graphics

import android.graphics.Path as AndroidPath
import android.graphics.RuntimeColorFilter
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.MeshGradientPainter
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeColorFilter
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.graphics.blur.BlurStop
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.circle
import androidx.graphics.shapes.star
import androidx.graphics.shapes.toPath
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private const val GLASS_TINT_AGSL = """
    uniform float uTint;
    half4 main(half4 color) {
        half3 glass = mix(color.rgb, half3(0.92, 0.96, 1.0), uTint);
        return half4(glass, color.a);
    }
"""

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraphicsAllInOneScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val messages = remember {
        mutableStateListOf(
            *(1..24).map { index ->
                "Message #$index — Scroll up to see text blur as it enters the top bar."
            }.toTypedArray()
        )
    }
    var draftText by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val isScrolledFromTop by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 8
        }
    }
    val showJumpToRecent by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible < messages.lastIndex
        }
    }

    val topBlurRadius by animateDpAsState(
        targetValue = if (isScrolledFromTop) 18.dp else 0.dp,
        animationSpec = tween(durationMillis = 200),
        label = "top_blur"
    )

    val listBlurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && topBlurRadius > 0.dp) {
        Modifier.blur(
            radius = BlurRadiusSpec.verticalGradient(
                stops = listOf(
                    BlurStop(0f, topBlurRadius),
                    BlurStop(0.11f, topBlurRadius * 0.65f),
                    BlurStop(0.17f, 0.dp),
                    BlurStop(1f, 0.dp)
                )
            )
        )
    } else {
        Modifier
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        bottomBar = {
            BottomInputBar(
                text = draftText,
                onTextChange = { draftText = it },
                isRecording = isRecording,
                onToggleRecord = { isRecording = !isRecording },
                onSend = {
                    val trimmed = draftText.trim()
                    if (trimmed.isNotEmpty()) {
                        messages.add(trimmed)
                        draftText = ""
                        coroutineScope.launch {
                            listState.animateScrollToItem(messages.lastIndex)
                        }
                    }
                }
            )
        }
    ) { insets ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = insets.calculateBottomPadding())
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .then(listBlurModifier),
                contentPadding = PaddingValues(
                    top = insets.calculateTopPadding() + 72.dp,
                    start = 16.dp,
                    end = 16.dp,
                    bottom = 72.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    ) {
                        Text(
                            text = item,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            TopAppBar(
                title = {
                    Text(
                        text = "Graphics Chat",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(
                        alpha = if (isScrolledFromTop) 0.55f else 0.92f
                    ),
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )

            AnimatedVisibility(
                visible = showJumpToRecent,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            ) {
                GlassJumpToRecentButton(
                    onClick = {
                        coroutineScope.launch {
                            listState.animateScrollToItem(messages.lastIndex)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun GlassJumpToRecentButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "glass_mesh")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glass_phase"
    )

    val meshPainter = remember {
        MeshGradientPainter(rows = 1, columns = 2, hasBicubicColor = true) {
            val dx = 0.08f * cos(phase)
            val dy = 0.08f * sin(phase)
            setVertex(0, 0, Offset(0f, 0f), Color(0xD91E3A8A))
            setVertex(0, 1, Offset(0.5f + dx, 0f), Color(0xD90284C7))
            setVertex(0, 2, Offset(1f, 0f), Color(0xD96D28D9))
            setVertex(1, 0, Offset(0f, 1f), Color(0xD9312E81))
            setVertex(1, 1, Offset(0.5f - dx, 1f + dy), Color(0xD90EA5E9))
            setVertex(1, 2, Offset(1f, 1f), Color(0xD94F46E5))
        }
    }

    val glassColorFilter = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
            RuntimeColorFilter(GLASS_TINT_AGSL).apply {
                setFloatUniform("uTint", 0.18f)
            }.asComposeColorFilter()
        } else {
            null
        }
    }

    val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(10.dp)
    } else {
        Modifier
    }

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = CircleShape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
        shadowElevation = 8.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .clip(CircleShape)
                    .then(blurMod)
            ) {
                val paint = Paint().apply {
                    colorFilter = glassColorFilter
                }
                drawIntoCanvas { canvas ->
                    canvas.saveLayer(Rect(Offset.Zero, size), paint)
                    with(meshPainter) {
                        draw(size)
                    }
                    canvas.restore()
                }
            }
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowDownward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Jump to recent",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun BottomInputBar(
    text: String,
    onTextChange: (String) -> Unit,
    isRecording: Boolean,
    onToggleRecord: () -> Unit,
    onSend: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val morphProgress by animateFloatAsState(
        targetValue = if (isRecording) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "mic_morph"
    )
    val baseScale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.86f
            isRecording -> 1.18f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "mic_scale"
    )
    val badgeColor by animateColorAsState(
        targetValue = if (isRecording) Color(0xFFE11D48) else Color(0xFF4F46E5),
        animationSpec = tween(durationMillis = 280),
        label = "mic_color"
    )

    val recordTransition = rememberInfiniteTransition(label = "record_pulse")
    val pulseScale by recordTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.48f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by recordTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )
    val spinDegrees by recordTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_spin"
    )
    val haloVisibility by animateFloatAsState(
        targetValue = if (isRecording) 1f else 0f,
        animationSpec = tween(durationMillis = 240),
        label = "halo_visibility"
    )

    val morph = remember {
        val circle = RoundedPolygon.circle(numVertices = 10, radius = 1f)
        val star = RoundedPolygon.star(
            numVerticesPerRadius = 5,
            radius = 1f,
            innerRadius = 0.58f,
            rounding = CornerRounding(0.18f)
        )
        Morph(start = circle, end = star)
    }
    val androidPath = remember { AndroidPath() }

    Surface(
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(if (isRecording) "Recording..." else "Type a message")
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                trailingIcon = {
                    if (text.isNotBlank()) {
                        IconButton(onClick = onSend) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send"
                            )
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onToggleRecord
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    androidPath.reset()
                    morph.toPath(morphProgress, androidPath)
                    val composePath = androidPath.asComposePath()
                    val baseRadius = min(size.width, size.height) * 0.34f
                    val activeRotation = if (isRecording) spinDegrees else 0f

                    if (haloVisibility > 0.01f) {
                        drawCircle(
                            color = badgeColor.copy(alpha = pulseAlpha * haloVisibility),
                            radius = baseRadius * pulseScale
                        )
                    }

                    withTransform({
                        translate(left = size.width / 2f, top = size.height / 2f)
                        rotate(degrees = activeRotation, pivot = Offset.Zero)
                        scale(
                            scaleX = baseRadius * baseScale,
                            scaleY = baseRadius * baseScale,
                            pivot = Offset.Zero
                        )
                    }) {
                        drawPath(path = composePath, color = badgeColor)
                    }
                }
                Icon(
                    imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                    contentDescription = if (isRecording) "Stop recording" else "Record voice",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
