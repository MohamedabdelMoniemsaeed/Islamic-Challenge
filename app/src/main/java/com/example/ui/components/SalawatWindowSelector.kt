package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldPrimary

fun formatSalawatHour(hour24: Int, isAr: Boolean): String {
  val normalized = ((hour24 % 24) + 24) % 24
  val hour12 = when {
    normalized == 0 -> 12
    normalized > 12 -> normalized - 12
    else -> normalized
  }
  val suffix = if (normalized < 12) {
    if (isAr) "ص" else "AM"
  } else {
    if (isAr) "م" else "PM"
  }
  return "$hour12:00 $suffix"
}

@Composable
fun SalawatWindowSelector(
  startHour: Int,
  endHour: Int,
  isAr: Boolean,
  tagPrefix: String,
  onWindowChange: (startHour: Int, endHour: Int) -> Unit,
  modifier: Modifier = Modifier
) {
  val safeStart = startHour.coerceIn(0, 23)
  val safeEnd = endHour.coerceIn(0, 23)
  val isAllDay = safeStart == 0 && safeEnd == 23

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.22f)),
    modifier = modifier
      .fillMaxWidth()
      .testTag("${tagPrefix}_salawat_window_card")
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f).padding(end = 8.dp)
        ) {
          Icon(
            imageVector = Icons.Filled.Bedtime,
            contentDescription = null,
            tint = EmeraldPrimary,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (isAr) "ساعات عمل التذكير (تجنّب وقت النوم)" else "Active Hours (Quiet While Asleep)",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = EmeraldPrimary.copy(alpha = 0.14f)
        ) {
          Text(
            text = if (isAllDay) {
              if (isAr) "24 ساعة" else "24 Hours"
            } else {
              "${formatSalawatHour(safeStart, isAr)} – ${formatSalawatHour(safeEnd, isAr)}"
            },
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = EmeraldPrimary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        HourStepperColumn(
          label = if (isAr) "من الساعة" else "From Hour",
          hour = safeStart,
          isAr = isAr,
          minusTag = "${tagPrefix}_salawat_start_minus",
          plusTag = "${tagPrefix}_salawat_start_plus",
          valueTag = "${tagPrefix}_salawat_start_value",
          onDecrement = { onWindowChange((safeStart + 23) % 24, safeEnd) },
          onIncrement = { onWindowChange((safeStart + 1) % 24, safeEnd) },
          modifier = Modifier.weight(1f)
        )

        HourStepperColumn(
          label = if (isAr) "إلى الساعة" else "To Hour",
          hour = safeEnd,
          isAr = isAr,
          minusTag = "${tagPrefix}_salawat_end_minus",
          plusTag = "${tagPrefix}_salawat_end_plus",
          valueTag = "${tagPrefix}_salawat_end_value",
          onDecrement = { onWindowChange(safeStart, (safeEnd + 23) % 24) },
          onIncrement = { onWindowChange(safeStart, (safeEnd + 1) % 24) },
          modifier = Modifier.weight(1f)
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        WindowPresetChip(
          label = if (isAr) "8 ص – 10 م" else "8 AM – 10 PM",
          selected = safeStart == 8 && safeEnd == 22,
          testTag = "${tagPrefix}_salawat_preset_day",
          onClick = { onWindowChange(8, 22) }
        )
        WindowPresetChip(
          label = if (isAr) "5 ص – 11 م" else "5 AM – 11 PM",
          selected = safeStart == 5 && safeEnd == 23,
          testTag = "${tagPrefix}_salawat_preset_extended",
          onClick = { onWindowChange(5, 23) }
        )
        WindowPresetChip(
          label = if (isAr) "طوال اليوم" else "All Day",
          selected = isAllDay,
          testTag = "${tagPrefix}_salawat_preset_all",
          onClick = { onWindowChange(0, 23) }
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = if (isAllDay) {
          if (isAr) {
            "يعمل التذكير عند الدقيقة ٠٠ على مدار الـ ٢٤ ساعة."
          } else {
            "Runs at minute :00 around the clock (24 hours)."
          }
        } else {
          if (isAr) {
            "ينطق «صلِّ على محمد» عند رأس كل ساعة من ${formatSalawatHour(safeStart, true)} إلى ${formatSalawatHour(safeEnd, true)}، ويصمت تماماً في أوقات النوم."
          } else {
            "Plays at minute :00 from ${formatSalawatHour(safeStart, false)} to ${formatSalawatHour(safeEnd, false)} and stays quiet during sleep hours."
          }
        },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        lineHeight = 18.sp
      )
    }
  }
}

@Composable
private fun HourStepperColumn(
  label: String,
  hour: Int,
  isAr: Boolean,
  minusTag: String,
  plusTag: String,
  valueTag: String,
  onDecrement: () -> Unit,
  onIncrement: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    modifier = modifier
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Medium
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        IconButton(
          onClick = onDecrement,
          modifier = Modifier
            .size(48.dp)
            .testTag(minusTag)
        ) {
          Icon(
            imageVector = Icons.Filled.Remove,
            contentDescription = if (isAr) "تقليل الساعة" else "Decrease hour",
            tint = EmeraldPrimary,
            modifier = Modifier.size(18.dp)
          )
        }

        Text(
          text = formatSalawatHour(hour, isAr),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier
            .weight(1f)
            .testTag(valueTag)
        )

        IconButton(
          onClick = onIncrement,
          modifier = Modifier
            .size(48.dp)
            .testTag(plusTag)
        ) {
          Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = if (isAr) "زيادة الساعة" else "Increase hour",
            tint = EmeraldPrimary,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun WindowPresetChip(
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(10.dp),
    color = if (selected) EmeraldPrimary else MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      1.dp,
      if (selected) EmeraldPrimary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    ),
    modifier = Modifier
      .defaultMinSize(minHeight = 48.dp)
      .testTag(testTag)
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        maxLines = 1
      )
    }
  }
}
