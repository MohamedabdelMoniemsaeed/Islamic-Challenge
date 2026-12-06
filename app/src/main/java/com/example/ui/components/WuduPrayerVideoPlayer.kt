package com.example.ui.components

import android.speech.tts.TextToSpeech
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.learning.LearningStep
import com.example.core.learning.LearningTopic
import com.example.core.learning.StepMotionType
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

@Composable
fun WuduPrayerVideoPlayer(
  step: LearningStep,
  totalSteps: Int,
  isArabic: Boolean,
  isPlaying: Boolean,
  voiceEnabled: Boolean,
  onTogglePlay: () -> Unit,
  onToggleVoice: () -> Unit,
  onPreviousStep: () -> Unit,
  onNextStep: () -> Unit,
  onAutoAdvanceStep: () -> Unit,
  onStepCompleted: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var ttsReady by remember { mutableStateOf(false) }
  var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }

  DisposableEffect(context) {
    var localTts: TextToSpeech? = null
    try {
      localTts = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
          ttsReady = true
        }
      }
      ttsEngine = localTts
    } catch (_: Throwable) {
      ttsReady = false
    }
    onDispose {
      try {
        localTts?.stop()
        localTts?.shutdown()
      } catch (_: Throwable) {}
      ttsEngine = null
    }
  }

  var replayTrigger by remember { mutableStateOf(0) }
  var stepProgress by remember(step.id, replayTrigger) { mutableFloatStateOf(0f) }

  // Speak step narration via TextToSpeech whenever step starts playing or voice turns on
  LaunchedEffect(step.id, isPlaying, voiceEnabled, ttsReady, isArabic, replayTrigger) {
    val engine = ttsEngine
    if (!isPlaying || !voiceEnabled) {
      try {
        engine?.stop()
      } catch (_: Throwable) {}
      return@LaunchedEffect
    }
    if (ttsReady && engine != null) {
      try {
        val targetLocale = if (isArabic) Locale("ar") else Locale.US
        val langResult = engine.setLanguage(targetLocale)
        if (langResult != TextToSpeech.LANG_MISSING_DATA && langResult != TextToSpeech.LANG_NOT_SUPPORTED) {
          engine.setSpeechRate(if (isArabic) 0.92f else 0.96f)
          val textToSpeak = if (isArabic) {
            "${step.titleAr}. ${step.instructionAr}"
          } else {
            "${step.titleEn}. ${step.instructionEn}"
          }
          engine.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "step_${step.id}_$replayTrigger")
        }
      } catch (_: Throwable) {}
    }
  }

  // Smooth playback timer advancing step progress bar and moving cleanly to the next step
  LaunchedEffect(step.id, isPlaying, replayTrigger) {
    if (!isPlaying) return@LaunchedEffect
    val totalMs = step.durationSeconds * 1000L
    val tickMs = 50L
    var elapsed = (stepProgress * totalMs).toLong()
    while (elapsed < totalMs && isPlaying) {
      delay(tickMs)
      elapsed += tickMs
      stepProgress = (elapsed.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
    }
    if (elapsed >= totalMs && isPlaying) {
      onStepCompleted(step.id)
      onAutoAdvanceStep()
    }
  }

  Card(
    shape = RoundedCornerShape(22.dp),
    border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.65f)),
    colors = CardDefaults.cardColors(containerColor = Color(0xFF021A15)),
    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
    modifier = modifier
      .fillMaxWidth()
      .testTag("wudu_prayer_video_player")
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // 16:9 Cinema Stage
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(16f / 9.4f)
          .background(
            Brush.radialGradient(
              colors = listOf(
                Color(0xFF0B4F41),
                Color(0xFF042B23),
                Color(0xFF021612)
              )
            )
          )
      ) {
        Image(
          painter = painterResource(
            id = if (step.topic == LearningTopic.WUDU) {
              R.drawable.img_wudu_guide_1796280701566
            } else {
              R.drawable.img_prayer_guide_1796280701857
            }
          ),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          alpha = 0.22f,
          modifier = Modifier.fillMaxSize()
        )
        // Animated visual demonstration canvas
        AnimatedContent(
          targetState = step,
          transitionSpec = { fadeIn(tween(350)) togetherWith fadeOut(tween(250)) },
          label = "video_stage_transition",
          modifier = Modifier.fillMaxSize()
        ) { activeStep ->
          if (activeStep.topic == LearningTopic.PRAYER) {
            PrayerPostureVideoCanvas(
              motionType = activeStep.motionType,
              isPlaying = isPlaying,
              modifier = Modifier.fillMaxSize()
            )
          } else {
            WuduMotionVideoCanvas(
              motionType = activeStep.motionType,
              isPlaying = isPlaying,
              modifier = Modifier.fillMaxSize()
            )
          }
        }

        // Top Player Status Overlay
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.TopCenter)
            .padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Surface(
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(8.dp)
                  .clip(CircleShape)
                  .background(if (isPlaying) Color(0xFF34D399) else GoldAccent)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (isArabic) {
                  "فيديو تفاعلي • ${step.stepNumber} / $totalSteps"
                } else {
                  "Guided Video • ${step.stepNumber} / $totalSteps"
                },
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
              )
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            if (step.repeatCount > 1) {
              Surface(
                shape = RoundedCornerShape(50),
                color = GoldAccent
              ) {
                Text(
                  text = if (isArabic) "${step.repeatCount} مرات" else "${step.repeatCount}×",
                  color = EmeraldDeep,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
              }
            }

            Surface(
              shape = CircleShape,
              color = Color.Black.copy(alpha = 0.45f),
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .clickable(onClick = onToggleVoice)
                .testTag("video_player_voice_toggle")
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = if (voiceEnabled) {
                    Icons.AutoMirrored.Filled.VolumeUp
                  } else {
                    Icons.AutoMirrored.Filled.VolumeOff
                  },
                  contentDescription = if (isArabic) "الصوت التعليمي" else "Voice Narration",
                  tint = if (voiceEnabled) GoldLight else Color.White.copy(alpha = 0.65f),
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }
        }

        // Subtle Bottom Title Caption Overlay
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.BottomCenter)
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
              )
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            Text(
              text = if (isArabic) step.titleAr else step.titleEn,
              color = GoldLight,
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = if (isArabic) step.dhikrAr else step.dhikrEn,
              color = Color.White.copy(alpha = 0.92f),
              fontFamily = if (isArabic) AmiriFontFamily else MaterialTheme.typography.bodySmall.fontFamily,
              fontSize = 12.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }

      // Timeline Progress Bar
      LinearProgressIndicator(
        progress = { stepProgress },
        modifier = Modifier
          .fillMaxWidth()
          .height(4.dp),
        color = GoldAccent,
        trackColor = Color(0xFF0E3B31)
      )

      // Video Player Controls Row
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(Color(0xFF03211B))
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = formatElapsedLabel(
            elapsedSec = (stepProgress * step.durationSeconds).toInt(),
            totalSec = step.durationSeconds
          ),
          color = Color.White.copy(alpha = 0.78f),
          fontSize = 11.sp,
          fontWeight = FontWeight.Medium
        )

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          IconButton(
            onClick = {
              stepProgress = 0f
              onPreviousStep()
            },
            enabled = step.stepNumber > 1,
            modifier = Modifier
              .size(48.dp)
              .testTag("video_player_prev_btn")
          ) {
            Icon(
              imageVector = Icons.Filled.SkipPrevious,
              contentDescription = if (isArabic) "الخطوة السابقة" else "Previous step",
              tint = if (step.stepNumber > 1) Color.White else Color.White.copy(alpha = 0.35f)
            )
          }

          Surface(
            shape = CircleShape,
            color = GoldAccent,
            modifier = Modifier
              .size(48.dp)
              .clip(CircleShape)
              .clickable(onClick = onTogglePlay)
              .testTag("video_player_play_pause_btn")
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (isPlaying) {
                  if (isArabic) "إيقاف مؤقت" else "Pause"
                } else {
                  if (isArabic) "تشغيل" else "Play"
                },
                tint = EmeraldDeep,
                modifier = Modifier.size(26.dp)
              )
            }
          }

          IconButton(
            onClick = {
              stepProgress = 0f
              replayTrigger += 1
            },
            modifier = Modifier
              .size(48.dp)
              .testTag("video_player_replay_btn")
          ) {
            Icon(
              imageVector = Icons.Filled.Replay,
              contentDescription = if (isArabic) "إعادة الخطوة" else "Replay step",
              tint = GoldLight
            )
          }

          IconButton(
            onClick = {
              stepProgress = 0f
              onNextStep()
            },
            enabled = step.stepNumber < totalSteps,
            modifier = Modifier
              .size(48.dp)
              .testTag("video_player_next_btn")
          ) {
            Icon(
              imageVector = Icons.Filled.SkipNext,
              contentDescription = if (isArabic) "الخطوة التالية" else "Next step",
              tint = if (step.stepNumber < totalSteps) Color.White else Color.White.copy(alpha = 0.35f)
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = Color(0xFF0A3D32)
        ) {
          Text(
            text = if (isArabic) step.badgeAr else step.badgeEn,
            color = GoldLight,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }
    }
  }
}

private fun formatElapsedLabel(elapsedSec: Int, totalSec: Int): String {
  val e = elapsedSec.coerceIn(0, totalSec)
  return String.format(Locale.US, "0:%02d / 0:%02d", e, totalSec)
}

/**
 * Animated articulated silhouette demonstrator for Salah postures on an Emerald & Gold prayer rug.
 */
@Composable
private fun PrayerPostureVideoCanvas(
  motionType: StepMotionType,
  isPlaying: Boolean,
  modifier: Modifier = Modifier
) {
  val infiniteTransition = rememberInfiniteTransition(label = "prayer_motion_loop")
  val pulse by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(1600, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulse"
  )

  // Target articulated parameters per posture
  val targetTorsoDeg = when (motionType) {
    StepMotionType.RUKU -> 88f
    StepMotionType.SUJUD -> 118f
    StepMotionType.JALSA, StepMotionType.TASHAHHUD, StepMotionType.SALAM -> 4f
    else -> 0f
  }
  val targetArmRaise = when (motionType) {
    StepMotionType.TAKBIR -> 1f
    StepMotionType.ITIDAL -> if (isPlaying && pulse > 0.5f) 0.55f else 0.15f
    StepMotionType.QIYAM_HANDS_FOLDED -> 0.42f
    StepMotionType.RUKU -> 0.25f
    StepMotionType.SUJUD -> 0.65f
    else -> 0f
  }
  val targetHipDrop = when (motionType) {
    StepMotionType.SUJUD -> 0.72f
    StepMotionType.JALSA, StepMotionType.TASHAHHUD, StepMotionType.SALAM -> 0.54f
    else -> 0f
  }

  val animSpec = tween<Float>(durationMillis = 650, easing = FastOutSlowInEasing)
  val torsoDeg by animateFloatAsState(targetTorsoDeg, animSpec, label = "torso_deg")
  val armRaise by animateFloatAsState(targetArmRaise, animSpec, label = "arm_raise")
  val hipDrop by animateFloatAsState(targetHipDrop, animSpec, label = "hip_drop")

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height

    // Soft decorative mosque arch frame in background
    drawPrayerStageBackground(w, h, pulse)

    val groundY = h * 0.78f

    // Emerald & Gold Prayer Rug (Sajjada)
    val rugLeft = w * 0.20f
    val rugRight = w * 0.80f
    drawRoundRect(
      brush = Brush.horizontalGradient(
        colors = listOf(Color(0xFF0A664C), Color(0xFF0E8060), Color(0xFF0A664C))
      ),
      topLeft = Offset(rugLeft, groundY - h * 0.03f),
      size = Size(rugRight - rugLeft, h * 0.055f),
      cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(
      color = GoldAccent.copy(alpha = 0.85f),
      topLeft = Offset(rugLeft + 6f, groundY - h * 0.024f),
      size = Size((rugRight - rugLeft) - 12f, h * 0.042f),
      cornerRadius = CornerRadius(10f, 10f),
      style = Stroke(width = 2.5f)
    )

    // Qiblah direction glow marker on the right side of the rug
    val qiblahX = w * 0.74f
    drawCircle(
      color = GoldAccent.copy(alpha = 0.25f + 0.2f * pulse),
      radius = h * 0.06f,
      center = Offset(qiblahX, groundY - h * 0.01f)
    )

    // Articulated figure oriented facing right (towards Qiblah)
    val scale = h * 0.0052f
    val feetX = w * 0.42f
    val standingHipY = groundY - 46f * scale

    val isSeatedOrSujud = hipDrop > 0.2f
    val hipX = if (isSeatedOrSujud) feetX - 10f * scale else feetX
    val hipY = standingHipY + hipDrop * 34f * scale

    val bodyColor = Color(0xFFF3FBF8)
    val robeAccent = GoldLight
    val outlineStroke = Stroke(width = 10f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Legs drawing
    if (isSeatedOrSujud) {
      val kneeX = feetX + 26f * scale
      val kneeY = groundY - 5f * scale
      // Bent legs resting on rug (knee -> ankle -> hip)
      drawLine(bodyColor, Offset(hipX - 10f * scale, groundY - 4f * scale), Offset(kneeX, kneeY), strokeWidth = 10.5f * scale, cap = StrokeCap.Round)
      drawLine(bodyColor, Offset(hipX, hipY), Offset(kneeX, kneeY), strokeWidth = 11f * scale, cap = StrokeCap.Round)
    } else {
      // Standing straight legs
      drawLine(bodyColor, Offset(feetX, groundY - 2f * scale), Offset(hipX, hipY), strokeWidth = 11f * scale, cap = StrokeCap.Round)
    }

    // Torso vector rotated forward by torsoDeg (0° = upright, 90° = flat Ruku, 118° = Sujud)
    val torsoLen = 36f * scale
    val rad = (torsoDeg - 90f) * (PI / 180.0)
    val shoulderX = hipX + (torsoLen * cos(rad)).toFloat()
    val shoulderY = hipY + (torsoLen * sin(rad)).toFloat()

    drawLine(
      color = bodyColor,
      start = Offset(hipX, hipY),
      end = Offset(shoulderX, shoulderY),
      strokeWidth = 13f * scale,
      cap = StrokeCap.Round
    )

    // Head
    val headRadius = 10.5f * scale
    val headRad = (torsoDeg - 90f) * (PI / 180.0)
    val headX = shoulderX + (15f * scale * cos(headRad)).toFloat()
    val headY = shoulderY + (15f * scale * sin(headRad)).toFloat()
    drawCircle(
      color = bodyColor,
      radius = headRadius,
      center = Offset(headX, headY)
    )
    drawCircle(
      color = robeAccent.copy(alpha = 0.85f),
      radius = headRadius,
      center = Offset(headX, headY),
      style = Stroke(width = 2.2f * scale)
    )

    // Arms per posture
    when (motionType) {
      StepMotionType.TAKBIR -> {
        val swing = if (isPlaying) pulse * 4f * scale else 0f
        val elbowX = shoulderX + 12f * scale
        val elbowY = shoulderY + 4f * scale
        val palmX = shoulderX + 14f * scale
        val palmY = shoulderY - 16f * scale - swing
        drawLine(robeAccent, Offset(shoulderX, shoulderY), Offset(elbowX, elbowY), strokeWidth = 7.5f * scale, cap = StrokeCap.Round)
        drawLine(robeAccent, Offset(elbowX, elbowY), Offset(palmX, palmY), strokeWidth = 7.5f * scale, cap = StrokeCap.Round)
        // Takbir sound/light halo around raised hands
        drawCircle(
          color = GoldAccent.copy(alpha = 0.25f + 0.25f * pulse),
          radius = (14f + pulse * 8f) * scale,
          center = Offset(palmX, palmY),
          style = Stroke(width = 2.5f * scale)
        )
      }
      StepMotionType.QIYAM_HANDS_FOLDED -> {
        val midTorsoX = (hipX + shoulderX) * 0.52f + 10f * scale
        val midTorsoY = (hipY + shoulderY) * 0.44f
        drawLine(robeAccent, Offset(shoulderX, shoulderY), Offset(shoulderX + 6f * scale, shoulderY + 14f * scale), strokeWidth = 7.5f * scale, cap = StrokeCap.Round)
        drawLine(robeAccent, Offset(shoulderX + 6f * scale, shoulderY + 14f * scale), Offset(midTorsoX, midTorsoY), strokeWidth = 7.5f * scale, cap = StrokeCap.Round)
      }
      StepMotionType.RUKU -> {
        val kneeX = feetX + 4f * scale
        val kneeY = groundY - 24f * scale
        drawLine(robeAccent, Offset(shoulderX, shoulderY), Offset(kneeX, kneeY), strokeWidth = 7.5f * scale, cap = StrokeCap.Round)
        // Golden straight-back guide arc
        drawLine(
          color = GoldAccent.copy(alpha = 0.55f + 0.3f * pulse),
          start = Offset(hipX, hipY - 12f * scale),
          end = Offset(shoulderX, shoulderY - 12f * scale),
          strokeWidth = 2.5f * scale,
          cap = StrokeCap.Round
        )
      }
      StepMotionType.SUJUD -> {
        // Forehead near rug + palms placed ahead beside head
        val palmX = headX + 8f * scale
        val palmY = groundY - 3f * scale
        val elbowX = shoulderX + 6f * scale
        val elbowY = shoulderY + 11f * scale
        drawLine(robeAccent, Offset(shoulderX, shoulderY), Offset(elbowX, elbowY), strokeWidth = 7.5f * scale, cap = StrokeCap.Round)
        drawLine(robeAccent, Offset(elbowX, elbowY), Offset(palmX, palmY), strokeWidth = 7.5f * scale, cap = StrokeCap.Round)
        // Highlighted forehead contact point
        drawCircle(
          color = GoldAccent.copy(alpha = 0.35f + 0.35f * pulse),
          radius = (9f + pulse * 5f) * scale,
          center = Offset(headX + 4f * scale, groundY - 2f * scale)
        )
      }
      StepMotionType.TASHAHHUD -> {
        val thighX = feetX + 24f * scale
        val thighY = groundY - 11f * scale
        drawLine(robeAccent, Offset(shoulderX, shoulderY), Offset(shoulderX + 10f * scale, shoulderY + 16f * scale), strokeWidth = 7f * scale, cap = StrokeCap.Round)
        drawLine(robeAccent, Offset(shoulderX + 10f * scale, shoulderY + 16f * scale), Offset(thighX, thighY), strokeWidth = 7f * scale, cap = StrokeCap.Round)
        // Raised index finger pointing toward Qiblah
        val fingerTipX = thighX + 12f * scale
        val fingerTipY = thighY - (5f + if (isPlaying) pulse * 3f else 0f) * scale
        drawLine(GoldAccent, Offset(thighX, thighY), Offset(fingerTipX, fingerTipY), strokeWidth = 4f * scale, cap = StrokeCap.Round)
        drawCircle(
          color = GoldAccent.copy(alpha = 0.35f + 0.35f * pulse),
          radius = 7f * scale,
          center = Offset(fingerTipX, fingerTipY)
        )
      }
      StepMotionType.SALAM -> {
        val thighX = feetX + 22f * scale
        val thighY = groundY - 10f * scale
        drawLine(robeAccent, Offset(shoulderX, shoulderY), Offset(thighX, thighY), strokeWidth = 7f * scale, cap = StrokeCap.Round)
        // Animated right & left peace turning arcs around head
        val shift = ((pulse - 0.5f) * 20f * scale)
        drawArc(
          color = GoldAccent.copy(alpha = 0.8f),
          startAngle = 200f,
          sweepAngle = 140f,
          useCenter = false,
          topLeft = Offset(headX - 18f * scale + shift * 0.4f, headY - 18f * scale),
          size = Size(36f * scale, 36f * scale),
          style = Stroke(width = 3f * scale, cap = StrokeCap.Round)
        )
      }
      else -> {
        // Calm arms along side or Jalsa hands resting on knees
        val endX = if (isSeatedOrSujud) feetX + 22f * scale else shoulderX + 6f * scale
        val endY = if (isSeatedOrSujud) groundY - 10f * scale else shoulderY + 28f * scale - armRaise * 20f * scale
        drawLine(robeAccent, Offset(shoulderX, shoulderY), Offset(endX, endY), strokeWidth = 7.5f * scale, cap = StrokeCap.Round)
      }
    }

    // Soft highlight ring when standing/bowing
    if (motionType == StepMotionType.ITIDAL) {
      drawLine(
        color = Color(0xFF34D399).copy(alpha = 0.4f + 0.3f * pulse),
        start = Offset(feetX - 24f * scale, headY + 12f * scale),
        end = Offset(feetX - 24f * scale, headY - 16f * scale),
        strokeWidth = 3f * scale,
        cap = StrokeCap.Round
      )
    }
  }
}

/**
 * Animated anatomical step demonstrator for Wudu with flowing turquoise water droplets and golden highlight zones.
 */
@Composable
private fun WuduMotionVideoCanvas(
  motionType: StepMotionType,
  isPlaying: Boolean,
  modifier: Modifier = Modifier
) {
  val infiniteTransition = rememberInfiniteTransition(label = "wudu_water_loop")
  val flow by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(1400, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "water_flow"
  )
  val glow by infiniteTransition.animateFloat(
    initialValue = 0.45f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(1100, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "glow_pulse"
  )

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    drawPrayerStageBackground(w, h, glow)

    val cx = w * 0.5f
    val cy = h * 0.44f
    val r = h * 0.24f
    val waterColor = Color(0xFF38BDF8)
    val goldColor = GoldLight
    val activeFlow = if (isPlaying) flow else 0.35f

    // Flowing water droplets helper
    fun drawDroplets(originX: Float, topY: Float, spreadX: Float, dropSpanY: Float) {
      for (i in 0..4) {
        val phase = (activeFlow + i * 0.2f) % 1f
        val dx = originX + ((i - 2) * spreadX * 0.35f)
        val dy = topY + phase * dropSpanY
        val alpha = (1f - phase).coerceIn(0.2f, 0.95f)
        drawCircle(
          color = waterColor.copy(alpha = alpha),
          radius = (4.5f + (1f - phase) * 2.5f) * (h / 320f),
          center = Offset(dx, dy)
        )
      }
    }

    when (motionType) {
      StepMotionType.NIYYAH_BISMILLAH -> {
        for (i in 1..3) {
          drawCircle(
            color = GoldAccent.copy(alpha = (0.4f - i * 0.1f) * glow),
            radius = r * (0.55f + i * 0.24f),
            center = Offset(cx, cy),
            style = Stroke(width = 3.5f)
          )
        }
        // Stylized heart/emerald drop symbol
        val path = Path().apply {
          moveTo(cx, cy + r * 0.45f)
          cubicTo(cx - r * 0.65f, cy, cx - r * 0.45f, cy - r * 0.55f, cx, cy - r * 0.18f)
          cubicTo(cx + r * 0.45f, cy - r * 0.55f, cx + r * 0.65f, cy, cx, cy + r * 0.45f)
          close()
        }
        drawPath(path, color = GoldAccent.copy(alpha = 0.85f))
      }

      StepMotionType.WASH_HANDS, StepMotionType.DUA_AFTER -> {
        // Two stylized palms side-by-side
        for (dir in listOf(-1f, 1f)) {
          val handX = cx + dir * r * 0.62f
          drawRoundRect(
            color = Color.White.copy(alpha = 0.92f),
            topLeft = Offset(handX - r * 0.28f, cy - r * 0.2f),
            size = Size(r * 0.56f, r * 0.72f),
            cornerRadius = CornerRadius(r * 0.22f, r * 0.22f)
          )
          for (f in -2..2) {
            val fx = handX + f * r * 0.11f
            drawLine(
              color = Color.White.copy(alpha = 0.95f),
              start = Offset(fx, cy - r * 0.16f),
              end = Offset(fx, cy - r * 0.58f + kotlin.math.abs(f) * r * 0.06f),
              strokeWidth = r * 0.1f,
              cap = StrokeCap.Round
            )
          }
        }
        if (motionType == StepMotionType.WASH_HANDS) {
          drawDroplets(cx, cy - r * 0.95f, r * 1.4f, r * 1.55f)
        } else {
          for (ray in -2..2) {
            drawLine(
              color = GoldAccent.copy(alpha = 0.4f + 0.5f * glow),
              start = Offset(cx + ray * r * 0.28f, cy - r * 0.35f),
              end = Offset(cx + ray * r * 0.48f, cy - r * 1.05f),
              strokeWidth = 4f,
              cap = StrokeCap.Round
            )
          }
        }
      }

      StepMotionType.RINSE_MOUTH, StepMotionType.RINSE_NOSE, StepMotionType.WASH_FACE,
      StepMotionType.WIPE_HEAD, StepMotionType.WIPE_EARS -> {
        // Clean minimal head oval
        drawOval(
          color = Color.White.copy(alpha = 0.16f),
          topLeft = Offset(cx - r * 0.62f, cy - r * 0.78f),
          size = Size(r * 1.24f, r * 1.56f)
        )
        drawOval(
          color = Color.White.copy(alpha = 0.85f),
          topLeft = Offset(cx - r * 0.62f, cy - r * 0.78f),
          size = Size(r * 1.24f, r * 1.56f),
          style = Stroke(width = 4.5f)
        )

        when (motionType) {
          StepMotionType.RINSE_MOUTH -> {
            drawOval(
              color = waterColor.copy(alpha = 0.6f + 0.35f * glow),
              topLeft = Offset(cx - r * 0.25f, cy + r * 0.22f),
              size = Size(r * 0.5f, r * 0.24f)
            )
            drawDroplets(cx, cy + r * 0.15f, r * 0.55f, r * 0.85f)
          }
          StepMotionType.RINSE_NOSE -> {
            val nosePath = Path().apply {
              moveTo(cx, cy - r * 0.22f)
              lineTo(cx - r * 0.14f, cy + r * 0.12f)
              lineTo(cx + r * 0.14f, cy + r * 0.12f)
              close()
            }
            drawPath(nosePath, color = waterColor.copy(alpha = 0.75f + 0.25f * glow))
            drawDroplets(cx, cy - r * 0.05f, r * 0.4f, r * 0.95f)
          }
          StepMotionType.WASH_FACE -> {
            drawOval(
              color = waterColor.copy(alpha = 0.35f + 0.25f * glow),
              topLeft = Offset(cx - r * 0.56f, cy - r * 0.7f),
              size = Size(r * 1.12f, r * 1.4f),
              style = Stroke(width = 7f)
            )
            drawDroplets(cx, cy - r * 0.85f, r * 1.25f, r * 1.6f)
          }
          StepMotionType.WIPE_HEAD -> {
            // Sweeping arc across crown front-to-back & back-to-front
            drawArc(
              color = goldColor.copy(alpha = 0.9f),
              startAngle = 200f,
              sweepAngle = 140f,
              useCenter = false,
              topLeft = Offset(cx - r * 0.75f, cy - r * 0.94f),
              size = Size(r * 1.5f, r * 1.2f),
              style = Stroke(width = 7.5f, cap = StrokeCap.Round)
            )
            val sweepAngle = 205f + activeFlow * 130f
            val rad = sweepAngle * (PI / 180.0)
            drawCircle(
              color = waterColor,
              radius = 9f,
              center = Offset(cx + (r * 0.75f * cos(rad)).toFloat(), cy - r * 0.34f + (r * 0.6f * sin(rad)).toFloat())
            )
          }
          StepMotionType.WIPE_EARS -> {
            for (dir in listOf(-1f, 1f)) {
              val earX = cx + dir * r * 0.72f
              drawOval(
                color = waterColor.copy(alpha = 0.8f),
                topLeft = Offset(earX - r * 0.16f, cy - r * 0.28f),
                size = Size(r * 0.32f, r * 0.56f)
              )
              drawCircle(
                color = goldColor.copy(alpha = glow),
                radius = r * 0.28f,
                center = Offset(earX, cy),
                style = Stroke(width = 3.5f)
              )
            }
          }
          else -> Unit
        }
      }

      StepMotionType.WASH_ARMS -> {
        // Forearm from fingers past the elbow with directional sweeping ripple
        val startX = cx - r * 1.15f
        val elbowX = cx + r * 0.85f
        drawLine(
          color = Color.White.copy(alpha = 0.92f),
          start = Offset(startX, cy + r * 0.1f),
          end = Offset(elbowX, cy - r * 0.12f),
          strokeWidth = r * 0.34f,
          cap = StrokeCap.Round
        )
        drawCircle(
          color = goldColor.copy(alpha = 0.4f + 0.4f * glow),
          radius = r * 0.28f,
          center = Offset(elbowX, cy - r * 0.12f),
          style = Stroke(width = 4f)
        )
        val rippleX = startX + activeFlow * (elbowX - startX)
        drawCircle(
          color = waterColor.copy(alpha = 0.85f),
          radius = r * 0.24f,
          center = Offset(rippleX, cy)
        )
        drawDroplets(cx, cy - r * 0.85f, r * 1.7f, r * 1.3f)
      }

      StepMotionType.WASH_FEET -> {
        // Stylized foot + ankle bone (كعب)
        val footPath = Path().apply {
          moveTo(cx - r * 0.35f, cy - r * 0.65f)
          lineTo(cx - r * 0.05f, cy - r * 0.65f)
          lineTo(cx + r * 0.08f, cy + r * 0.18f)
          quadraticTo(cx + r * 0.92f, cy + r * 0.22f, cx + r * 0.92f, cy + r * 0.52f)
          lineTo(cx - r * 0.38f, cy + r * 0.52f)
          close()
        }
        drawPath(footPath, color = Color.White.copy(alpha = 0.92f))
        // Highlighted ankle marker (الكعب)
        drawCircle(
          color = goldColor.copy(alpha = 0.55f + 0.45f * glow),
          radius = r * 0.16f,
          center = Offset(cx - r * 0.18f, cy + r * 0.15f)
        )
        drawDroplets(cx + r * 0.18f, cy - r * 0.85f, r * 1.3f, r * 1.45f)
      }

      StepMotionType.SEQUENCE -> {
        // 4 ordered circular sequence nodes pulsing 1 -> 2 -> 3 -> 4
        val activeIndex = (activeFlow * 4f).toInt().coerceIn(0, 3)
        val spacing = r * 0.72f
        val startX = cx - spacing * 1.5f
        drawLine(
          color = GoldAccent.copy(alpha = 0.45f),
          start = Offset(startX, cy),
          end = Offset(startX + spacing * 3f, cy),
          strokeWidth = 4f
        )
        for (idx in 0..3) {
          val nx = startX + idx * spacing
          val isCurrent = idx == activeIndex
          drawCircle(
            color = if (isCurrent) GoldAccent else Color(0xFF0A4D3E),
            radius = if (isCurrent) r * 0.26f else r * 0.18f,
            center = Offset(nx, cy)
          )
          drawCircle(
            color = GoldLight,
            radius = if (isCurrent) r * 0.26f else r * 0.18f,
            center = Offset(nx, cy),
            style = Stroke(width = 3f)
          )
        }
      }

      else -> Unit
    }
  }
}

private fun DrawScope.drawPrayerStageBackground(w: Float, h: Float, pulse: Float) {
  // Subtle geometric Islamic arch outline in background
  val archPath = Path().apply {
    moveTo(w * 0.16f, h * 0.86f)
    lineTo(w * 0.16f, h * 0.36f)
    quadraticTo(w * 0.50f, h * 0.02f, w * 0.84f, h * 0.36f)
    lineTo(w * 0.84f, h * 0.86f)
  }
  drawPath(
    path = archPath,
    color = GoldAccent.copy(alpha = 0.16f + 0.08f * pulse),
    style = Stroke(width = 2.5f)
  )
}
