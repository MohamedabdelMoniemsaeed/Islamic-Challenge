package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.VolunteerActivism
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.localization.AppLanguage
import com.example.core.zakat.CharityEntry
import com.example.core.zakat.NisabStandard
import com.example.core.zakat.ZakatCalculator
import com.example.core.zakat.ZakatCurrency
import com.example.core.zakat.ZakatInput
import com.example.core.zakat.ZakatResult
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.SuccessGreen
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZakatCalculatorScreen(
  language: AppLanguage,
  onBack: (() -> Unit)? = null
) {
  val isAr = language == AppLanguage.ARABIC
  val context = LocalContext.current

  var selectedCurrency by remember { mutableStateOf(ZakatCalculator.loadCurrency(context)) }
  var nisabStandard by remember { mutableStateOf(NisabStandard.GOLD_85G) }
  var cashText by remember { mutableStateOf("") }
  var gold24Text by remember { mutableStateOf("") }
  var gold21Text by remember { mutableStateOf("") }
  var gold18Text by remember { mutableStateOf("") }
  var silverText by remember { mutableStateOf("") }
  var tradeText by remember { mutableStateOf("") }
  var debtsText by remember { mutableStateOf("") }

  var goldPriceText by remember(selectedCurrency) {
    mutableStateOf(selectedCurrency.defaultGold24kPerGram.toInt().toString())
  }
  var silverPriceText by remember(selectedCurrency) {
    mutableStateOf(selectedCurrency.defaultSilverPerGram.toString())
  }

  var sadaqahAmountText by remember { mutableStateOf("") }
  var sadaqahNoteText by remember { mutableStateOf("") }
  var isLoggingZakat by remember { mutableStateOf(false) }
  var charityEntries by remember { mutableStateOf(ZakatCalculator.loadCharityEntries(context)) }

  val zakatInput = remember(
    cashText, gold24Text, gold21Text, gold18Text, silverText,
    tradeText, debtsText, goldPriceText, silverPriceText, nisabStandard
  ) {
    ZakatInput(
      cashAndSavings = cashText.toDoubleOrNull() ?: 0.0,
      gold24kGrams = gold24Text.toDoubleOrNull() ?: 0.0,
      gold21kGrams = gold21Text.toDoubleOrNull() ?: 0.0,
      gold18kGrams = gold18Text.toDoubleOrNull() ?: 0.0,
      silverGrams = silverText.toDoubleOrNull() ?: 0.0,
      tradeAndStocks = tradeText.toDoubleOrNull() ?: 0.0,
      dueDebts = debtsText.toDoubleOrNull() ?: 0.0,
      gold24kPricePerGram = goldPriceText.toDoubleOrNull() ?: selectedCurrency.defaultGold24kPerGram,
      silverPricePerGram = silverPriceText.toDoubleOrNull() ?: selectedCurrency.defaultSilverPerGram,
      nisabStandard = nisabStandard
    )
  }

  val result = remember(zakatInput) { ZakatCalculator.calculate(zakatInput) }

  Scaffold(
    topBar = {
      CenterAlignedTopAppBar(
        title = {
          Text(
            text = if (isAr) "حاسبة الزكاة والصدقات" else "Zakat & Sadaqah Calculator",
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
                .testTag("zakat_back_btn")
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
          .testTag("zakat_calculator_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        // 1. Live Zakat Summary Hero Card
        item {
          ZakatResultHeroCard(
            result = result,
            currency = selectedCurrency,
            nisabStandard = nisabStandard,
            isArabic = isAr,
            onQuickRecordZakat = {
              if (result.zakatAmount > 0.0) {
                charityEntries = ZakatCalculator.addCharityEntry(
                  context = context,
                  amount = result.zakatAmount,
                  currency = selectedCurrency,
                  note = if (isAr) "سداد زكاة المال المحسوبة" else "Calculated Zakat Payment",
                  isZakat = true
                )
              }
            }
          )
        }

        // 2. Currency & Nisab Standard Selectors
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Text(
                text = if (isAr) "العملة وسعر الجرام ومعيار النصاب" else "Currency, Metal Prices & Nisab",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
              )
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                ZakatCurrency.entries.forEach { curr ->
                  FilterChip(
                    selected = curr == selectedCurrency,
                    onClick = {
                      selectedCurrency = curr
                      ZakatCalculator.saveCurrency(context, curr)
                    },
                    label = {
                      Text(
                        text = if (isAr) "${curr.symbolAr} (${curr.code})" else curr.code,
                        fontWeight = FontWeight.Bold
                      )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                      selectedContainerColor = EmeraldPrimary,
                      selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("zakat_curr_${curr.code}")
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                NumericInputField(
                  value = goldPriceText,
                  onValueChange = { goldPriceText = it },
                  label = if (isAr) "سعر جرام الذهب 24" else "24k Gold / g",
                  testTag = "zakat_gold_price_input",
                  modifier = Modifier.weight(1f)
                )
                NumericInputField(
                  value = silverPriceText,
                  onValueChange = { silverPriceText = it },
                  label = if (isAr) "سعر جرام الفضة" else "Silver / g",
                  testTag = "zakat_silver_price_input",
                  modifier = Modifier.weight(1f)
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                NisabStandard.entries.forEach { std ->
                  val selected = std == nisabStandard
                  FilterChip(
                    selected = selected,
                    onClick = { nisabStandard = std },
                    label = {
                      Text(
                        text = if (isAr) std.arLabel else std.enLabel,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                      )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                      selectedContainerColor = EmeraldPrimary,
                      selectedLabelColor = Color.White
                    ),
                    modifier = Modifier
                      .weight(1f)
                      .testTag("zakat_nisab_${std.name}")
                  )
                }
              }
            }
          }
        }

        // 3. Assets & Liabilities Inputs
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Filled.AccountBalanceWallet,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = if (isAr) "الأموال والممتلكات الزكوية" else "Zakatable Wealth & Assets",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary
                )
              }

              NumericInputField(
                value = cashText,
                onValueChange = { cashText = it },
                label = if (isAr) "النقد والمدخرات البنكية (${selectedCurrency.symbolAr})" else "Cash & Bank Savings (${selectedCurrency.code})",
                testTag = "zakat_cash_input",
                modifier = Modifier.fillMaxWidth()
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                NumericInputField(
                  value = gold24Text,
                  onValueChange = { gold24Text = it },
                  label = if (isAr) "ذهب ٢٤ (جم)" else "Gold 24k (g)",
                  testTag = "zakat_gold24_input",
                  modifier = Modifier.weight(1f)
                )
                NumericInputField(
                  value = gold21Text,
                  onValueChange = { gold21Text = it },
                  label = if (isAr) "ذهب ٢١ (جم)" else "Gold 21k (g)",
                  testTag = "zakat_gold21_input",
                  modifier = Modifier.weight(1f)
                )
                NumericInputField(
                  value = gold18Text,
                  onValueChange = { gold18Text = it },
                  label = if (isAr) "ذهب ١٨ (جم)" else "Gold 18k (g)",
                  testTag = "zakat_gold18_input",
                  modifier = Modifier.weight(1f)
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                NumericInputField(
                  value = silverText,
                  onValueChange = { silverText = it },
                  label = if (isAr) "فضة (جرام)" else "Silver (g)",
                  testTag = "zakat_silver_input",
                  modifier = Modifier.weight(1f)
                )
                NumericInputField(
                  value = tradeText,
                  onValueChange = { tradeText = it },
                  label = if (isAr) "تجارة / أسهم" else "Trade / Stocks",
                  testTag = "zakat_trade_input",
                  modifier = Modifier.weight(1f)
                )
              }

              NumericInputField(
                value = debtsText,
                onValueChange = { debtsText = it },
                label = if (isAr) "الديون المستحقة عليك حالياً (تُخصم)" else "Immediate Debts Due (Deducted)",
                testTag = "zakat_debts_input",
                modifier = Modifier.fillMaxWidth()
              )
            }
          }
        }

        // 4. Sadaqah & Charity Ledger Section
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Filled.VolunteerActivism,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = if (isAr) "سجل الصدقات والزكاة المدفوعة" else "Sadaqah & Zakat Ledger",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                  )
                }
                val totalGiven = charityEntries.sumOf { it.amount }
                Text(
                  text = formatMoney(totalGiven, selectedCurrency, isAr),
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  color = SuccessGreen
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                FilterChip(
                  selected = !isLoggingZakat,
                  onClick = { isLoggingZakat = false },
                  label = { Text(if (isAr) "صدقة تطوع" else "Sadaqah") },
                  modifier = Modifier.weight(1f)
                )
                FilterChip(
                  selected = isLoggingZakat,
                  onClick = { isLoggingZakat = true },
                  label = { Text(if (isAr) "زكاة مال" else "Zakat") },
                  modifier = Modifier.weight(1f)
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                NumericInputField(
                  value = sadaqahAmountText,
                  onValueChange = { sadaqahAmountText = it },
                  label = if (isAr) "المبلغ" else "Amount",
                  testTag = "sadaqah_amount_input",
                  modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                  value = sadaqahNoteText,
                  onValueChange = { sadaqahNoteText = it },
                  label = { Text(if (isAr) "ملاحظة (اختياري)" else "Note", fontSize = 12.sp) },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1.3f)
                )
              }

              Button(
                onClick = {
                  val amt = sadaqahAmountText.toDoubleOrNull() ?: 0.0
                  if (amt > 0.0) {
                    charityEntries = ZakatCalculator.addCharityEntry(
                      context = context,
                      amount = amt,
                      currency = selectedCurrency,
                      note = sadaqahNoteText,
                      isZakat = isLoggingZakat
                    )
                    sadaqahAmountText = ""
                    sadaqahNoteText = ""
                  }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("sadaqah_add_btn")
              ) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = if (isAr) "تسجيل في السجل" else "Add to Charity Log",
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }

        if (charityEntries.isNotEmpty()) {
          items(charityEntries, key = { it.id }) { entry ->
            CharityEntryRow(
              entry = entry,
              isArabic = isAr,
              onDelete = {
                charityEntries = ZakatCalculator.deleteCharityEntry(context, entry.id)
              }
            )
          }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
      }
    }
  }
}

@Composable
private fun ZakatResultHeroCard(
  result: ZakatResult,
  currency: ZakatCurrency,
  nisabStandard: NisabStandard,
  isArabic: Boolean,
  onQuickRecordZakat: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("zakat_result_card")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = if (isArabic) "الزكاة الواجبة (٢.٥٪)" else "Zakat Due (2.5%)",
          color = GoldLight,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp
        )
        Surface(
          shape = RoundedCornerShape(50),
          color = if (result.isZakatDue) GoldAccent else Color.White.copy(alpha = 0.16f)
        ) {
          Text(
            text = if (result.isZakatDue) {
              if (isArabic) "بلغ النصاب ✓" else "Nisab Reached ✓"
            } else {
              if (isArabic) "دون النصاب" else "Below Nisab"
            },
            color = if (result.isZakatDue) EmeraldDeep else Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
          )
        }
      }

      Text(
        text = formatMoney(result.zakatAmount, currency, isArabic),
        color = Color.White,
        fontSize = 28.sp,
        fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.testTag("zakat_due_amount_text")
      )

      HorizontalDivider(color = Color.White.copy(alpha = 0.16f))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = if (isArabic) "صافي المال الزكوي:" else "Net Wealth:",
          color = Color.White.copy(alpha = 0.85f),
          fontSize = 12.sp
        )
        Text(
          text = formatMoney(result.netZakatableWealth, currency, isArabic),
          color = GoldLight,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = if (isArabic) "النصاب الحالي (${nisabStandard.grams.toInt()} جم):" else "Nisab (${nisabStandard.grams.toInt()}g):",
          color = Color.White.copy(alpha = 0.85f),
          fontSize = 12.sp
        )
        Text(
          text = formatMoney(result.nisabThreshold, currency, isArabic),
          color = Color.White,
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.sp
        )
      }

      if (result.zakatAmount > 0.0) {
        OutlinedButton(
          onClick = onQuickRecordZakat,
          border = BorderStroke(1.dp, GoldAccent),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldLight),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
        ) {
          Icon(imageVector = Icons.Filled.Calculate, contentDescription = null, modifier = Modifier.size(17.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (isArabic) "تسجيل المبلغ في سجل الزكاة المدفوعة" else "Log Calculated Zakat as Paid",
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
          )
        }
      }
    }
  }
}

@Composable
private fun NumericInputField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  testTag: String,
  modifier: Modifier = Modifier
) {
  OutlinedTextField(
    value = value,
    onValueChange = { raw ->
      val filtered = raw.filter { it.isDigit() || it == '.' }
      if (filtered.count { it == '.' } <= 1) {
        onValueChange(filtered)
      }
    },
    label = { Text(label, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    shape = RoundedCornerShape(12.dp),
    modifier = modifier.testTag(testTag)
  )
}

@Composable
private fun CharityEntryRow(
  entry: CharityEntry,
  isArabic: Boolean,
  onDelete: () -> Unit
) {
  val dateLabel = remember(entry.timestampMillis, isArabic) {
    SimpleDateFormat("d MMM yyyy", if (isArabic) Locale("ar") else Locale.US).format(Date(entry.timestampMillis))
  }
  val curr = ZakatCurrency.entries.find { it.code == entry.currencyCode } ?: ZakatCurrency.EGP
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = buildString {
            append(if (entry.isZakat) (if (isArabic) "زكاة مال" else "Zakat") else (if (isArabic) "صدقة" else "Sadaqah"))
            if (entry.note.isNotBlank()) append(" • ${entry.note}")
          },
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = dateLabel,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      Text(
        text = formatMoney(entry.amount, curr, isArabic),
        fontWeight = FontWeight.Bold,
        color = SuccessGreen,
        fontSize = 14.sp
      )
      IconButton(
        onClick = onDelete,
        modifier = Modifier.size(48.dp)
      ) {
        Icon(
          imageVector = Icons.Filled.DeleteOutline,
          contentDescription = if (isArabic) "حذف" else "Delete",
          tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

private fun formatMoney(amount: Double, currency: ZakatCurrency, isArabic: Boolean): String {
  val nf = NumberFormat.getNumberInstance(Locale.US).apply {
    maximumFractionDigits = 2
    minimumFractionDigits = if (amount > 0 && amount % 1.0 != 0.0) 2 else 0
  }
  val symbol = if (isArabic) currency.symbolAr else currency.symbolEn
  return "${nf.format(amount)} $symbol"
}
