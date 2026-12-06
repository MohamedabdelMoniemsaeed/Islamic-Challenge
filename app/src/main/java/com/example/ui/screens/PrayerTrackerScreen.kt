package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.adhan.PrayerName
import com.example.core.localization.AppLanguage
import com.example.core.tracker.DailyPrayerSummary
import com.example.core.tracker.PrayerLogStatus
import com.example.core.tracker.PrayerTrackerRepository
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTrackerScreen(
  language: AppLanguage,
  onBack: (() -> Unit)? = null
) {
  val isAr = language == AppLanguage.ARABIC
  val context = LocalContext.current

  var selectedDateKey by remember { mutableStateOf(PrayerTrackerRepository.dateKeyForOffset(0)) }
  var dayStatuses by remember(selectedDateKey) {
    mutableStateOf(PrayerTrackerRepository.getDayStatuses(context, selectedDateKey))
  }
  var qadaCounts by remember { mutableStateOf(PrayerTrackerRepository.getQadaCounts(context)) }
  var weeklySummary by remember { mutableStateOf(PrayerTrackerRepository.getWeeklySummary(context)) }

  val weeklyAdherence = remember(weeklySummary) {
    PrayerTrackerRepository.computeWeeklyAdherencePercent(weeklySummary)
  }
  val totalQada = remember(qadaCounts) {
    PrayerTrackerRepository.getTotalQadaRemaining(qadaCounts)
  }

  Scaffold(
    topBar = {
      CenterAlignedTopAppBar(
        title = {
          Text(
            text = if (isAr) "سجل الصلاة وقضاء الفوائت" else "Prayer Log & Qada Tracker",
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
                .testTag("tracker_back_btn")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = if (isAr) "الرجوع" else "Back"
              )
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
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
          .testTag("prayer_tracker_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        // 1. Weekly Adherence & Qada Summary Card
        item {
          TrackerHeroCard(
            isArabic = isAr,
            weeklyAdherencePercent = weeklyAdherence,
            todayCompletedCount = dayStatuses.values.count {
              it == PrayerLogStatus.ON_TIME || it == PrayerLogStatus.CONGREGATION || it == PrayerLogStatus.QADA_LATE
            },
            totalQadaRemaining = totalQada
          )
        }

        // 2. Date Selector Strip (Last 7 Days)
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            weeklySummary.forEach { day ->
              val isSelected = day.dateKey == selectedDateKey
              FilterChip(
                selected = isSelected,
                onClick = { selectedDateKey = day.dateKey },
                label = {
                  Text(
                    text = if (isAr) {
                      "${day.displayLabelAr} (${day.completedCount}/5)"
                    } else {
                      "${day.displayLabelEn} (${day.completedCount}/5)"
                    },
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                  )
                },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = EmeraldPrimary,
                  selectedLabelColor = Color.White
                ),
                modifier = Modifier.testTag("tracker_day_${day.dateKey}")
              )
            }
          }
        }

        // 3. Five Obligatory Prayers Checklist
        item {
          Text(
            text = if (isAr) {
              "صلوات ${PrayerTrackerRepository.formatDateDisplay(selectedDateKey, true)}"
            } else {
              "Prayers for ${PrayerTrackerRepository.formatDateDisplay(selectedDateKey, false)}"
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )
        }

        items(PrayerTrackerRepository.TRACKED_PRAYERS, key = { it.name }) { prayer ->
          val status = dayStatuses[prayer] ?: PrayerLogStatus.NOT_LOGGED
          PrayerLogRowCard(
            prayer = prayer,
            status = status,
            isArabic = isAr,
            onSelectStatus = { chosen ->
              dayStatuses = PrayerTrackerRepository.setPrayerStatus(
                context = context,
                dateKey = selectedDateKey,
                prayer = prayer,
                newStatus = chosen
              )
              qadaCounts = PrayerTrackerRepository.getQadaCounts(context)
              weeklySummary = PrayerTrackerRepository.getWeeklySummary(context)
            }
          )
        }

        // 4. Qada Missed Prayers Manager
        item {
          QadaBacklogCard(
            isArabic = isAr,
            qadaCounts = qadaCounts,
            totalQada = totalQada,
            onAdjustPrayer = { prayer, delta ->
              qadaCounts = PrayerTrackerRepository.adjustQadaCount(context, prayer, delta)
            },
            onAddFullDay = {
              qadaCounts = PrayerTrackerRepository.addMissedDaysToQada(context, 1)
            }
          )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
      }
    }
  }
}

@Composable
private fun TrackerHeroCard(
  isArabic: Boolean,
  weeklyAdherencePercent: Int,
  todayCompletedCount: Int,
  totalQadaRemaining: Int
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (isArabic) "الالتزام الأسبوعي بالصلاة" else "Weekly Prayer Consistency",
            color = GoldLight,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = if (isArabic) {
              "صلوات اليوم المسجلة: $todayCompletedCount من 5"
            } else {
              "Logged today: $todayCompletedCount / 5"
            },
            color = Color.White.copy(alpha = 0.88f),
            fontSize = 12.sp
          )
        }
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = GoldAccent
        ) {
          Text(
            text = "$weeklyAdherencePercent%",
            color = EmeraldDeep,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
          )
        }
      }

      LinearProgressIndicator(
        progress = { weeklyAdherencePercent / 100f },
        modifier = Modifier
          .fillMaxWidth()
          .height(7.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = GoldAccent,
        trackColor = Color.White.copy(alpha = 0.2f)
      )

      HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = if (isArabic) "إجمالي الفوائت المتبقية للقضاء:" else "Total Qada Backlog:",
          color = Color.White.copy(alpha = 0.9f),
          fontSize = 13.sp
        )
        Text(
          text = if (isArabic) "$totalQadaRemaining صلاة" else "$totalQadaRemaining prayers",
          color = if (totalQadaRemaining == 0) Color(0xFF6EE7B7) else GoldLight,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
          modifier = Modifier.testTag("tracker_total_qada_text")
        )
      }
    }
  }
}

@Composable
private fun PrayerLogRowCard(
  prayer: PrayerName,
  status: PrayerLogStatus,
  isArabic: Boolean,
  onSelectStatus: (PrayerLogStatus) -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = if (isArabic) prayer.arName else prayer.enName,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        val badgeColor = when (status) {
          PrayerLogStatus.CONGREGATION -> SuccessGreen
          PrayerLogStatus.ON_TIME -> EmeraldPrimary
          PrayerLogStatus.QADA_LATE -> WarningOrange
          PrayerLogStatus.MISSED -> ErrorRed
          PrayerLogStatus.NOT_LOGGED -> MaterialTheme.colorScheme.onSurfaceVariant
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = badgeColor.copy(alpha = 0.14f)
        ) {
          Text(
            text = if (isArabic) status.arLabel else status.enLabel,
            color = badgeColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        StatusActionChip(
          label = if (isArabic) "جماعة" else "Jamaah",
          selected = status == PrayerLogStatus.CONGREGATION,
          activeColor = SuccessGreen,
          testTag = "log_${prayer.name}_CONGREGATION",
          modifier = Modifier.weight(1f),
          onClick = { onSelectStatus(PrayerLogStatus.CONGREGATION) }
        )
        StatusActionChip(
          label = if (isArabic) "في الوقت" else "On Time",
          selected = status == PrayerLogStatus.ON_TIME,
          activeColor = EmeraldPrimary,
          testTag = "log_${prayer.name}_ON_TIME",
          modifier = Modifier.weight(1f),
          onClick = { onSelectStatus(PrayerLogStatus.ON_TIME) }
        )
        StatusActionChip(
          label = if (isArabic) "قضاء" else "Late",
          selected = status == PrayerLogStatus.QADA_LATE,
          activeColor = WarningOrange,
          testTag = "log_${prayer.name}_QADA_LATE",
          modifier = Modifier.weight(1f),
          onClick = { onSelectStatus(PrayerLogStatus.QADA_LATE) }
        )
        StatusActionChip(
          label = if (isArabic) "فائتة" else "Missed",
          selected = status == PrayerLogStatus.MISSED,
          activeColor = ErrorRed,
          testTag = "log_${prayer.name}_MISSED",
          modifier = Modifier.weight(1f),
          onClick = { onSelectStatus(PrayerLogStatus.MISSED) }
        )
      }
    }
  }
}

@Composable
private fun StatusActionChip(
  label: String,
  selected: Boolean,
  activeColor: Color,
  testTag: String,
  modifier: Modifier = Modifier,
  onClick: () -> Unit
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = if (selected) activeColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier
      .height(40.dp)
      .clip(RoundedCornerShape(10.dp))
      .clickable(onClick = onClick)
      .testTag(testTag)
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
      Text(
        text = label,
        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        fontSize = 11.sp,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun QadaBacklogCard(
  isArabic: Boolean,
  qadaCounts: Map<PrayerName, Int>,
  totalQada: Int,
  onAdjustPrayer: (PrayerName, Int) -> Unit,
  onAddFullDay: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Filled.History,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (isArabic) "عداد قضاء الصلوات الفائتة" else "Qada Backlog Counter",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )
        }
        Text(
          text = "$totalQada",
          fontWeight = FontWeight.ExtraBold,
          fontSize = 16.sp,
          color = EmeraldPrimary
        )
      }

      Text(
        text = if (isArabic) {
          "سجّل الصلوات الفائتة السابقة واضغط (−) كلما أدّيت صلاة قضاءً لتنقص من رصيدك."
        } else {
          "Track past missed prayers and tap (−) whenever you make up one Qada prayer."
        },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      PrayerTrackerRepository.TRACKED_PRAYERS.forEach { prayer ->
        val count = qadaCounts[prayer] ?: 0
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = if (isArabic) prayer.arName else prayer.enName,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            IconButton(
              onClick = { onAdjustPrayer(prayer, -1) },
              enabled = count > 0,
              modifier = Modifier
                .size(48.dp)
                .testTag("qada_dec_${prayer.name}")
            ) {
              Icon(
                imageVector = Icons.Filled.Remove,
                contentDescription = if (isArabic) "إنقاص قضاء" else "Decrease Qada"
              )
            }
            Text(
              text = "$count",
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
              color = if (count > 0) MaterialTheme.colorScheme.primary else SuccessGreen
            )
            IconButton(
              onClick = { onAdjustPrayer(prayer, +1) },
              modifier = Modifier
                .size(48.dp)
                .testTag("qada_inc_${prayer.name}")
            ) {
              Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = if (isArabic) "إضافة قضاء" else "Add Qada"
              )
            }
          }
        }
      }

      OutlinedButton(
        onClick = onAddFullDay,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("qada_add_full_day_btn")
      ) {
        Icon(imageVector = Icons.Filled.EventRepeat, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = if (isArabic) "إضافة يوم فائت كامل (+٥ صلوات)" else "Add 1 Missed Day (+5 Prayers)",
          fontWeight = FontWeight.Bold
        )
      }
    }
  }
}
