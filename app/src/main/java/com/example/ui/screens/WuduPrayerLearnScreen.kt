package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.learning.LearningStep
import com.example.core.learning.LearningTopic
import com.example.core.learning.VideoLessonSuggestion
import com.example.core.learning.WuduPrayerRepository
import com.example.core.localization.AppLanguage
import com.example.ui.components.WuduPrayerVideoPlayer
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WuduPrayerLearnScreen(
  language: AppLanguage,
  initialTopic: LearningTopic = LearningTopic.WUDU,
  onBack: (() -> Unit)? = null
) {
  val isAr = language == AppLanguage.ARABIC
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  var selectedTopic by remember { mutableStateOf(initialTopic) }
  var selectedStepIndex by remember { mutableIntStateOf(0) }
  var isPlayingVideo by remember { mutableStateOf(false) }
  var voiceEnabled by remember { mutableStateOf(true) }
  var learnedStepIds by remember { mutableStateOf(WuduPrayerRepository.getLearnedStepIds(context)) }

  val steps = remember(selectedTopic) { WuduPrayerRepository.getSteps(selectedTopic) }
  val currentStep = steps.getOrElse(selectedStepIndex) { steps.first() }
  val videoLessons = remember(selectedTopic) { WuduPrayerRepository.getVideoLessons(selectedTopic) }
  val completedCount = remember(learnedStepIds, selectedTopic) {
    WuduPrayerRepository.getTopicCompletionCount(learnedStepIds, selectedTopic)
  }

  Scaffold(
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      CenterAlignedTopAppBar(
        title = {
          Text(
            text = if (isAr) "تعليم الوضوء والصلاة" else "Learn Wudu & Prayer",
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        },
        navigationIcon = {
          if (onBack != null) {
            IconButton(
              onClick = onBack,
              modifier = Modifier
                .size(48.dp)
                .testTag("learn_back_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = if (isAr) "الرجوع" else "Back"
              )
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface
        )
      )
    },
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0)
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter
    ) {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 640.dp)
          .testTag("wudu_prayer_learn_content"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        // 1. Segmented Topic Switcher (Wudu vs Prayer)
        item {
          TopicSwitcherCard(
            selectedTopic = selectedTopic,
            isArabic = isAr,
            wuduDone = WuduPrayerRepository.getTopicCompletionCount(learnedStepIds, LearningTopic.WUDU),
            wuduTotal = WuduPrayerRepository.WUDU_STEPS.size,
            prayerDone = WuduPrayerRepository.getTopicCompletionCount(learnedStepIds, LearningTopic.PRAYER),
            prayerTotal = WuduPrayerRepository.PRAYER_STEPS.size,
            onSelectTopic = { topic ->
              if (topic != selectedTopic) {
                selectedTopic = topic
                selectedStepIndex = 0
                isPlayingVideo = false
              }
            }
          )
        }

        // 2. Interactive 16:9 Animated Video & Voice Lesson Player (Immediately Above the Fold)
        item {
          WuduPrayerVideoPlayer(
            step = currentStep,
            totalSteps = steps.size,
            isArabic = isAr,
            isPlaying = isPlayingVideo,
            voiceEnabled = voiceEnabled,
            onTogglePlay = { isPlayingVideo = !isPlayingVideo },
            onToggleVoice = { voiceEnabled = !voiceEnabled },
            onPreviousStep = {
              if (selectedStepIndex > 0) selectedStepIndex -= 1
            },
            onNextStep = {
              if (selectedStepIndex < steps.lastIndex) selectedStepIndex += 1
            },
            onAutoAdvanceStep = {
              if (selectedStepIndex < steps.lastIndex) {
                selectedStepIndex += 1
              } else {
                isPlayingVideo = false
              }
            },
            onStepCompleted = { stepId ->
              learnedStepIds = WuduPrayerRepository.markStepLearned(context, stepId)
            }
          )
        }

        // 3. Horizontal Quick Step Selector Strip
        item {
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
          ) {
            itemsIndexed(steps, key = { _, s -> s.id }) { idx, step ->
              val isSelected = idx == selectedStepIndex
              val isDone = step.id in learnedStepIds
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = when {
                  isSelected -> EmeraldPrimary
                  isDone -> SuccessGreen.copy(alpha = 0.14f)
                  else -> MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                  width = if (isSelected) 1.5.dp else 1.dp,
                  color = when {
                    isSelected -> GoldAccent
                    isDone -> SuccessGreen.copy(alpha = 0.6f)
                    else -> MaterialTheme.colorScheme.outlineVariant
                  }
                ),
                modifier = Modifier
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { selectedStepIndex = idx }
                  .testTag("step_chip_${step.id}")
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                  Text(
                    text = "${step.stepNumber}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = when {
                      isSelected -> GoldLight
                      isDone -> SuccessGreen
                      else -> MaterialTheme.colorScheme.primary
                    }
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = if (isAr) step.titleAr else step.titleEn,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp,
                    maxLines = 1,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                  )
                  if (isDone) {
                    Spacer(modifier = Modifier.width(5.dp))
                    Icon(
                      imageVector = Icons.Filled.CheckCircle,
                      contentDescription = null,
                      tint = if (isSelected) GoldLight else SuccessGreen,
                      modifier = Modifier.size(14.dp)
                    )
                  }
                }
              }
            }
          }
        }

        // 5. Active Step Detailed Instruction, Dhikr & Mastery Button
        item {
          ActiveStepDetailCard(
            step = currentStep,
            isArabic = isAr,
            isLearned = currentStep.id in learnedStepIds,
            onToggleLearned = {
              learnedStepIds = WuduPrayerRepository.toggleStepLearned(context, currentStep.id)
            }
          )
        }

        // 6. Topic Mastery Progress Banner with Generated Artwork
        item {
          LearningTopicHeroBanner(
            topic = selectedTopic,
            isArabic = isAr,
            completedCount = completedCount,
            totalCount = steps.size,
            isPlaying = isPlayingVideo,
            onTogglePlayAll = { isPlayingVideo = !isPlayingVideo }
          )
        }

        // 6. Topic Reference Guide (Rak'ahs Table or Wudu Conditions & Nullifiers)
        item {
          if (selectedTopic == LearningTopic.PRAYER) {
            PrayerRakaaGuideCard(isArabic = isAr)
          } else {
            WuduEssentialsCard(isArabic = isAr)
          }
        }

        // 7. Curated Video Lessons on YouTube
        item {
          CuratedVideoLessonsSection(
            isArabic = isAr,
            lessons = videoLessons,
            onWatchVideo = { lesson ->
              val query = Uri.encode(lesson.youtubeSearchQuery)
              val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.youtube.com/results?search_query=$query")
              )
              try {
                context.startActivity(intent)
              } catch (_: Throwable) {
                scope.launch {
                  snackbarHostState.showSnackbar(
                    if (isAr) "يرجى تثبيت تطبيق يوتيوب أو متصفح ويب لفتح الفيديو التعليمي"
                    else "Please install YouTube or a browser to watch the external video"
                  )
                }
              }
            }
          )
        }

        item {
          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }
  }
}

@Composable
private fun TopicSwitcherCard(
  selectedTopic: LearningTopic,
  isArabic: Boolean,
  wuduDone: Int,
  wuduTotal: Int,
  prayerDone: Int,
  prayerTotal: Int,
  onSelectTopic: (LearningTopic) -> Unit
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    TopicTabTile(
      title = if (isArabic) "تعليم الوضوء" else "Learn Wudu",
      subtitle = if (isArabic) "$wuduDone / $wuduTotal خطوة" else "$wuduDone / $wuduTotal steps",
      isSelected = selectedTopic == LearningTopic.WUDU,
      testTag = "learn_tab_wudu",
      modifier = Modifier.weight(1f),
      onClick = { onSelectTopic(LearningTopic.WUDU) }
    )
    TopicTabTile(
      title = if (isArabic) "تعليم الصلاة" else "Learn Prayer",
      subtitle = if (isArabic) "$prayerDone / $prayerTotal خطوة" else "$prayerDone / $prayerTotal steps",
      isSelected = selectedTopic == LearningTopic.PRAYER,
      testTag = "learn_tab_prayer",
      modifier = Modifier.weight(1f),
      onClick = { onSelectTopic(LearningTopic.PRAYER) }
    )
  }
}

@Composable
private fun TopicTabTile(
  title: String,
  subtitle: String,
  isSelected: Boolean,
  testTag: String,
  modifier: Modifier = Modifier,
  onClick: () -> Unit
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (isSelected) EmeraldDeep else MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      width = if (isSelected) 1.5.dp else 1.dp,
      color = if (isSelected) GoldAccent else MaterialTheme.colorScheme.outlineVariant
    ),
    shadowElevation = if (isSelected) 4.dp else 1.dp,
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .testTag(testTag)
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = if (isSelected) GoldLight else MaterialTheme.colorScheme.onSurface
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = if (isSelected) Color.White.copy(alpha = 0.86f) else MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

@Composable
private fun LearningTopicHeroBanner(
  topic: LearningTopic,
  isArabic: Boolean,
  completedCount: Int,
  totalCount: Int,
  isPlaying: Boolean,
  onTogglePlayAll: () -> Unit
) {
  val imageRes = if (topic == LearningTopic.WUDU) {
    R.drawable.img_wudu_guide_1796280701566
  } else {
    R.drawable.img_prayer_guide_1796280701857
  }
  val title = when (topic) {
    LearningTopic.WUDU -> if (isArabic) "الوضوء الصحيح على السنة" else "Prophetic Wudu Guide"
    LearningTopic.PRAYER -> if (isArabic) "صفة صلاة النبي ﷺ" else "How to Pray Step-by-Step"
  }
  val subtitle = when (topic) {
    LearningTopic.WUDU -> if (isArabic) "١١ خطوة عملية بالشرح الصوتي والحركة" else "11 guided steps with animation & voice"
    LearningTopic.PRAYER -> if (isArabic) "١٠ أركان وهيئات بالشرح الصوتي والحركة" else "10 pillars & postures with animation & voice"
  }

  Card(
    shape = RoundedCornerShape(20.dp),
    modifier = Modifier
      .fillMaxWidth()
      .height(142.dp)
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      Image(
        painter = painterResource(id = imageRes),
        contentDescription = title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
      )
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.horizontalGradient(
              colors = listOf(
                EmeraldDeep.copy(alpha = 0.94f),
                EmeraldDark.copy(alpha = 0.78f),
                Color.Black.copy(alpha = 0.35f)
              )
            )
          )
      )
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
      ) {
        Column {
          Text(
            text = title,
            color = GoldLight,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = subtitle,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 12.sp
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (isArabic) "التقدّم: $completedCount من $totalCount" else "Progress: $completedCount / $totalCount",
              color = Color.White,
              fontSize = 11.sp,
              fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
              progress = { (completedCount.toFloat() / totalCount.coerceAtLeast(1)).coerceIn(0f, 1f) },
              modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
              color = GoldAccent,
              trackColor = Color.White.copy(alpha = 0.25f)
            )
          }

          Button(
            onClick = onTogglePlayAll,
            colors = ButtonDefaults.buttonColors(
              containerColor = GoldAccent,
              contentColor = EmeraldDeep
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("hero_play_lesson_btn")
          ) {
            Icon(
              imageVector = Icons.Filled.PlayCircleFilled,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (isPlaying) {
                if (isArabic) "إيقاف الشرح" else "Pause Lesson"
              } else {
                if (isArabic) "ابدأ الدرس" else "Play Lesson"
              },
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ActiveStepDetailCard(
  step: LearningStep,
  isArabic: Boolean,
  isLearned: Boolean,
  onToggleLearned: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Surface(
            shape = CircleShape,
            color = EmeraldPrimary,
            modifier = Modifier.size(34.dp)
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = "${step.stepNumber}",
                color = GoldLight,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
              )
            }
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = if (isArabic) step.titleAr else step.titleEn,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = if (isArabic) step.badgeAr else step.badgeEn,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary
            )
          }
        }

        if (step.repeatCount > 1) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = GoldContainer
          ) {
            Text(
              text = if (isArabic) "${step.repeatCount} مرات" else "${step.repeatCount}×",
              color = Color(0xFF78350F),
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
          }
        }
      }

      Text(
        text = if (isArabic) step.instructionAr else step.instructionEn,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
        lineHeight = 25.sp
      )

      // Authentic Dhikr / Dua highlight box
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = EmeraldContainer.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Text(
            text = if (isArabic) "الذكر أو الدعاء المشروع:" else "Recommended Dhikr / Dua:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = EmeraldPrimary
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = if (isArabic) step.dhikrAr else step.dhikrEn,
            fontFamily = if (isArabic) AmiriFontFamily else MaterialTheme.typography.bodyMedium.fontFamily,
            fontSize = if (isArabic) 18.sp else 14.sp,
            fontWeight = FontWeight.Bold,
            color = EmeraldDeep,
            lineHeight = 28.sp
          )
        }
      }

      // Tip & Evidence
      Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth()
      ) {
        Icon(
          imageVector = Icons.Filled.Lightbulb,
          contentDescription = null,
          tint = GoldAccent,
          modifier = Modifier
            .size(18.dp)
            .padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = if (isArabic) step.tipAr else step.tipEn,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth()
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.MenuBook,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier
            .size(18.dp)
            .padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = if (isArabic) step.evidenceAr else step.evidenceEn,
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.primary
        )
      }

      OutlinedButton(
        onClick = onToggleLearned,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
          1.dp,
          if (isLearned) SuccessGreen else MaterialTheme.colorScheme.primary
        ),
        colors = ButtonDefaults.outlinedButtonColors(
          containerColor = if (isLearned) SuccessGreen.copy(alpha = 0.12f) else Color.Transparent,
          contentColor = if (isLearned) SuccessGreen else MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("learn_mark_step_btn")
      ) {
        Icon(
          imageVector = if (isLearned) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
          contentDescription = null,
          modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = if (isLearned) {
            if (isArabic) "تم إتقان هذه الخطوة ✓" else "Step Mastered ✓"
          } else {
            if (isArabic) "تحديد الخطوة كمُتقَنة" else "Mark Step as Learned"
          },
          fontWeight = FontWeight.Bold
        )
      }
    }
  }
}

@Composable
private fun PrayerRakaaGuideCard(isArabic: Boolean) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Text(
        text = if (isArabic) "جدول ركعات الصلوات الخمس والسنن الرواتب" else "Daily Prayers Rak'ah & Sunnah Guide",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
      )
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      WuduPrayerRepository.PRAYER_RAKAA_TABLE.forEach { row ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = if (isArabic) row.prayerAr else row.prayerEn,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
          )
          Text(
            text = if (isArabic) "${row.fardCount} فرض" else "${row.fardCount} Fard",
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = EmeraldPrimary,
            modifier = Modifier.weight(1f)
          )
          val sunnahTotal = row.sunnahBefore + row.sunnahAfter
          Text(
            text = if (sunnahTotal > 0) {
              if (isArabic) "${row.sunnahBefore} قبل • ${row.sunnahAfter} بعد" else "${row.sunnahBefore} pre • ${row.sunnahAfter} post"
            } else {
              if (isArabic) "بدون راتبة" else "No Ratibah"
            },
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1.3f)
          )
        }
      }
    }
  }
}

@Composable
private fun WuduEssentialsCard(isArabic: Boolean) {
  val conditions = if (isArabic) WuduPrayerRepository.WUDU_CONDITIONS_AR else WuduPrayerRepository.WUDU_CONDITIONS_EN
  val nullifiers = if (isArabic) WuduPrayerRepository.WUDU_NULLIFIERS_AR else WuduPrayerRepository.WUDU_NULLIFIERS_EN

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Filled.WaterDrop,
          contentDescription = null,
          tint = EmeraldPrimary,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = if (isArabic) "شروط الوضوء ونواقضه" else "Wudu Conditions & Nullifiers",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary
        )
      }
      Text(
        text = if (isArabic) "شروط صحة الوضوء:" else "Conditions:",
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurface
      )
      conditions.forEach { item ->
        Text(
          text = "• $item",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Text(
        text = if (isArabic) "نواقض الوضوء:" else "What Breaks Wudu:",
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.error
      )
      nullifiers.forEach { item ->
        Text(
          text = "• $item",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

@Composable
private fun CuratedVideoLessonsSection(
  isArabic: Boolean,
  lessons: List<VideoLessonSuggestion>,
  onWatchVideo: (VideoLessonSuggestion) -> Unit
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = Icons.Filled.OndemandVideo,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp)
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = if (isArabic) "فيديوهات تعليمية موثوقة (يوتيوب)" else "Curated Video Tutorials (YouTube)",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
      )
    }

    lessons.forEach { lesson ->
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .clickable { onWatchVideo(lesson) }
          .testTag("external_video_${lesson.id}")
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Surface(
            shape = CircleShape,
            color = Color(0xFFDC2626).copy(alpha = 0.14f),
            modifier = Modifier.size(44.dp)
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.PlayCircleFilled,
                contentDescription = null,
                tint = Color(0xFFDC2626),
                modifier = Modifier.size(26.dp)
              )
            }
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (isArabic) lesson.titleAr else lesson.titleEn,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = if (isArabic) {
                "${lesson.speakerAr} • ${lesson.durationLabelAr}"
              } else {
                "${lesson.speakerEn} • ${lesson.durationLabelEn}"
              },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = if (isArabic) "فتح الفيديو" else "Open video",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
          )
        }
      }
    }
  }
}
