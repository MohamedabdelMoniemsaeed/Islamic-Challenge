package com.example.core.zakat

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

enum class ZakatCurrency(
  val code: String,
  val symbolAr: String,
  val symbolEn: String,
  val defaultGold24kPerGram: Double,
  val defaultSilverPerGram: Double
) {
  EGP("EGP", "ج.م", "EGP", 4250.0, 52.0),
  SAR("SAR", "ر.س", "SAR", 330.0, 4.0),
  AED("AED", "د.إ", "AED", 325.0, 3.9),
  KWD("KWD", "د.ك", "KWD", 27.0, 0.33),
  USD("USD", "$", "USD", 88.0, 1.05)
}

enum class NisabStandard(val arLabel: String, val enLabel: String, val grams: Double) {
  GOLD_85G("نصاب الذهب (٨٥ جم عيار ٢٤)", "Gold Nisab (85g 24k)", 85.0),
  SILVER_595G("نصاب الفضة (٥٩٥ جم - الأحوط للفقراء)", "Silver Nisab (595g)", 595.0)
}

data class ZakatInput(
  val cashAndSavings: Double = 0.0,
  val gold24kGrams: Double = 0.0,
  val gold21kGrams: Double = 0.0,
  val gold18kGrams: Double = 0.0,
  val silverGrams: Double = 0.0,
  val tradeAndStocks: Double = 0.0,
  val dueDebts: Double = 0.0,
  val gold24kPricePerGram: Double = ZakatCurrency.EGP.defaultGold24kPerGram,
  val silverPricePerGram: Double = ZakatCurrency.EGP.defaultSilverPerGram,
  val nisabStandard: NisabStandard = NisabStandard.GOLD_85G
)

data class ZakatResult(
  val pureGoldEquivalentGrams: Double,
  val goldValue: Double,
  val silverValue: Double,
  val grossAssets: Double,
  val netZakatableWealth: Double,
  val nisabThreshold: Double,
  val isZakatDue: Boolean,
  val zakatAmount: Double
)

data class CharityEntry(
  val id: Long,
  val amount: Double,
  val currencyCode: String,
  val note: String,
  val isZakat: Boolean,
  val timestampMillis: Long
)

object ZakatCalculator {

  private const val PREFS_NAME = "zakat_sadaqah_prefs"
  private const val KEY_CURRENCY = "currency_code"
  private const val KEY_CHARITY_LOG = "charity_log_json"

  fun calculate(input: ZakatInput): ZakatResult {
    val safeGoldPrice = input.gold24kPricePerGram.coerceAtLeast(0.0)
    val safeSilverPrice = input.silverPricePerGram.coerceAtLeast(0.0)

    val pureGoldGrams = input.gold24kGrams.coerceAtLeast(0.0) +
      input.gold21kGrams.coerceAtLeast(0.0) * (21.0 / 24.0) +
      input.gold18kGrams.coerceAtLeast(0.0) * (18.0 / 24.0)

    val goldValue = pureGoldGrams * safeGoldPrice
    val silverValue = input.silverGrams.coerceAtLeast(0.0) * safeSilverPrice
    val grossAssets = input.cashAndSavings.coerceAtLeast(0.0) +
      goldValue +
      silverValue +
      input.tradeAndStocks.coerceAtLeast(0.0)

    val netWealth = (grossAssets - input.dueDebts.coerceAtLeast(0.0)).coerceAtLeast(0.0)

    val nisabThreshold = when (input.nisabStandard) {
      NisabStandard.GOLD_85G -> 85.0 * safeGoldPrice
      NisabStandard.SILVER_595G -> 595.0 * safeSilverPrice
    }

    val isDue = nisabThreshold > 0.0 && netWealth >= nisabThreshold
    val zakatDue = if (isDue) netWealth * 0.025 else 0.0

    return ZakatResult(
      pureGoldEquivalentGrams = pureGoldGrams,
      goldValue = goldValue,
      silverValue = silverValue,
      grossAssets = grossAssets,
      netZakatableWealth = netWealth,
      nisabThreshold = nisabThreshold,
      isZakatDue = isDue,
      zakatAmount = zakatDue
    )
  }

  private fun prefs(context: Context): SharedPreferences {
    return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
  }

  fun loadCurrency(context: Context): ZakatCurrency {
    val saved = prefs(context).getString(KEY_CURRENCY, null)
    return ZakatCurrency.entries.find { it.code == saved } ?: ZakatCurrency.EGP
  }

  fun saveCurrency(context: Context, currency: ZakatCurrency) {
    prefs(context).edit().putString(KEY_CURRENCY, currency.code).apply()
  }

  fun loadCharityEntries(context: Context): List<CharityEntry> {
    val raw = prefs(context).getString(KEY_CHARITY_LOG, null) ?: return emptyList()
    return try {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          add(
            CharityEntry(
              id = obj.optLong("id", System.currentTimeMillis() + i),
              amount = obj.optDouble("amount", 0.0),
              currencyCode = obj.optString("currencyCode", "EGP"),
              note = obj.optString("note", ""),
              isZakat = obj.optBoolean("isZakat", false),
              timestampMillis = obj.optLong("timestampMillis", System.currentTimeMillis())
            )
          )
        }
      }.sortedByDescending { it.timestampMillis }
    } catch (_: Throwable) {
      emptyList()
    }
  }

  fun addCharityEntry(
    context: Context,
    amount: Double,
    currency: ZakatCurrency,
    note: String,
    isZakat: Boolean
  ): List<CharityEntry> {
    if (amount <= 0.0) return loadCharityEntries(context)
    val entry = CharityEntry(
      id = System.currentTimeMillis(),
      amount = amount,
      currencyCode = currency.code,
      note = note.trim(),
      isZakat = isZakat,
      timestampMillis = System.currentTimeMillis()
    )
    val updated = (listOf(entry) + loadCharityEntries(context)).take(50)
    saveEntries(context, updated)
    return updated
  }

  fun deleteCharityEntry(context: Context, id: Long): List<CharityEntry> {
    val updated = loadCharityEntries(context).filterNot { it.id == id }
    saveEntries(context, updated)
    return updated
  }

  private fun saveEntries(context: Context, entries: List<CharityEntry>) {
    val arr = JSONArray()
    entries.forEach { e ->
      arr.put(
        JSONObject().apply {
          put("id", e.id)
          put("amount", e.amount)
          put("currencyCode", e.currencyCode)
          put("note", e.note)
          put("isZakat", e.isZakat)
          put("timestampMillis", e.timestampMillis)
        }
      )
    }
    prefs(context).edit().putString(KEY_CHARITY_LOG, arr.toString()).apply()
  }
}
