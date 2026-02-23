package com.sonicflow.ui.player

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sonicflow.ui.player.components.AnimatedWaveformDisk
import com.sonicflow.ui.player.components.AnimatedWaveformView
import com.sonicflow.ui.player.components.PlayerControls
import com.sonicflow.ui.player.components.SeekBar
import com.sonicflow.ui.theme.VioletPrimary
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    trackId: Long,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlayerViewModel = hiltViewModel()
) {
    val currentTrack by viewModel.currentTrack.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val currentPosition by viewModel.currentPosition.collectAsState()
    val duration by viewModel.duration.collectAsState()
    val waveformData by viewModel.waveformData.collectAsState()

    LaunchedEffect(trackId) {
        viewModel.loadTrack(trackId)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .padding(top = 16.dp)
        ) {
            // Top bar with back button
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            // Album Art avec waveform circulaire animé
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                AnimatedWaveformDisk(
                    albumArtUri = currentTrack?.albumArtUri,
                    isPlaying = isPlaying,
                    waveformData = waveformData,
                    modifier = Modifier
                )
            }

            // Track info avec texte défilant lent et fluide
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Titre défilant très lent
                SmoothScrollingText(
                    text = currentTrack?.title ?: "Unknown Track",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    isPlaying = isPlaying,
                    speed = 0.1f // Très lent
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Artiste défilant très lent
                SmoothScrollingText(
                    text = currentTrack?.artist ?: "Unknown Artist",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray,
                    isPlaying = isPlaying,
                    speed = 0.1f, // Très lent
                    delay = 500
                )
            }

            // Waveform visualization animé
            AnimatedWaveformView(
                amplitudes = waveformData,
                progress = if (duration > 0) currentPosition.toFloat() / duration.toFloat() else 0f,
                isPlaying = isPlaying,
                onSeek = { progress ->
                    viewModel.seekTo((progress * duration).toLong())
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Seek bar
            SeekBar(
                currentPosition = currentPosition,
                duration = duration,
                onSeek = { position -> viewModel.seekTo(position) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Player controls
            PlayerControls(
                isPlaying = isPlaying,
                onPlayPause = { viewModel.togglePlayPause() },
                onPrevious = { viewModel.skipToPrevious() },
                onNext = { viewModel.skipToNext() },
                onShuffle = { /* TODO: Implement shuffle */ },
                onRepeat = { /* TODO: Implement repeat */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            )
        }
    }
}

@Composable
fun SmoothScrollingText(
    text: String,
    style: TextStyle,
    color: Color,
    isPlaying: Boolean,
    speed: Float = 0.5f,
    delay: Int = 0
) {
    val textLength = text.length

    // Ne pas défiler si le texte est court
    if (textLength < 15) {
        Text(
            text = text,
            style = style,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        return
    }

    val textMeasurer = rememberTextMeasurer()

    // Mesurer la largeur réelle du texte
    val textWidth = remember(text, style) {
        val measured = textMeasurer.measure(
            text = "$text   •   ",
            style = style
        )
        measured.size.width.toFloat()
    }

    // Calculer la durée en fonction de la longueur du texte et de la vitesse
    val baseDuration = (15000 / speed).toInt()
    val textDuration = (baseDuration * (textLength / 20f)).toInt()
    val scrollDuration = textDuration.coerceIn(12000, 30000)

    // Animation de défilement - l'offset va de 0 à -textWidth
    val infiniteTransition = rememberInfiniteTransition()
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -textWidth,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = scrollDuration,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart,
            initialStartOffset = StartOffset(delay)
        ),
        label = "smooth_scrolling_text"
    )

    // Texte répété pour transition fluide
    val repeatedText = "$text   •   $text   •   $text   •   $text"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clipToBounds()
    ) {
        Text(
            text = repeatedText,
            style = style,
            color = color,
            maxLines = 1,
            modifier = Modifier
                .offset(x = offset.dp)
                .align(Alignment.CenterStart)
        )
    }
}