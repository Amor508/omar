package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import java.util.Locale

private data class ZakatCurrencyPreset(
    val code: String,
    val symbolAr: String,
    val defaultGold24kPrice: Double,
    val defaultFitrPerPerson: Double
)

private val ZAKAT_CURRENCIES = listOf(
    ZakatCurrencyPreset("EGP", "ج.م", 4650.0, 40.0),
    ZakatCurrencyPreset("SAR", "ر.س", 360.0, 25.0),
    ZakatCurrencyPreset("AED", "د.إ", 355.0, 25.0),
    ZakatCurrencyPreset("KWD", "د.ك", 30.0, 1.5),
    ZakatCurrencyPreset("USD", "$", 96.0, 12.0),
    ZakatCurrencyPreset("EUR", "€", 89.0, 10.0)
)

@Composable
fun ZakatCalculatorDialog(
    isArabic: Boolean,
    onDismiss: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Wealth Zakat, 1 = Zakat al-Fitr
    var selectedCurrency by remember { mutableStateOf(ZAKAT_CURRENCIES.first()) }

    // Wealth Zakat State
    var cashAmount by remember { mutableStateOf("") }
    var goldGrams by remember { mutableStateOf("") }
    var debtsAmount by remember { mutableStateOf("") }
    var goldPricePerGram by remember { mutableStateOf(selectedCurrency.defaultGold24kPrice.toInt().toString()) }

    // Zakat al-Fitr State
    var familyMembers by remember { mutableIntStateOf(4) }
    var fitrPerPersonText by remember { mutableStateOf(selectedCurrency.defaultFitrPerPerson.toString().removeSuffix(".0")) }

    val cashVal = cashAmount.toDoubleOrNull() ?: 0.0
    val goldWeight = goldGrams.toDoubleOrNull() ?: 0.0
    val debtsVal = debtsAmount.toDoubleOrNull() ?: 0.0
    val goldPrice = goldPricePerGram.toDoubleOrNull() ?: selectedCurrency.defaultGold24kPrice

    val goldValue = goldWeight * goldPrice
    val netWealth = (cashVal + goldValue - debtsVal).coerceAtLeast(0.0)
    val nisabValue = 85.0 * goldPrice
    val isNisabReached = netWealth >= nisabValue && netWealth > 0.0
    val zakatAmount = if (isNisabReached) netWealth * 0.025 else 0.0

    val fitrUnit = fitrPerPersonText.toDoubleOrNull() ?: selectedCurrency.defaultFitrPerPerson
    val totalFitrAmount = familyMembers * fitrUnit
    val currencyLabel = if (isArabic) selectedCurrency.symbolAr else selectedCurrency.code

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = if (isDark) 0.35f else 0.5f)),
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth(0.94f)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Sticky Emerald Header + Tab Switcher
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                if (isDark) listOf(Color(0xFF061526), Color(0xFF0D2B47))
                                else listOf(Color(0xFF081B30), Color(0xFF12425C))
                            )
                        )
                        .padding(start = 16.dp, end = 10.dp, top = 14.dp, bottom = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Calculate,
                                    contentDescription = null,
                                    tint = GoldAccentLight,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isArabic) "حاسبة الزكاة الشرعية" else "Zakat Calculator",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        fontSize = 16.5.sp
                                    )
                                )
                                Text(
                                    text = if (isArabic) "زكاة المال والفطر بعملة بلدك ونصاب الذهب" else "Wealth & Fitr Zakat by currency & Gold Nisab",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = GoldAccentLight.copy(alpha = 0.9f),
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("zakat_dialog_close_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = if (isArabic) "إغلاق" else "Close",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Clean 2-Tab Pill Switcher
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val tabs = listOf(
                            if (isArabic) "زكاة المال (2.5%)" else "Wealth Zakat",
                            if (isArabic) "زكاة الفطر" else "Zakat al-Fitr"
                        )
                        tabs.forEachIndexed { idx, label ->
                            val active = selectedTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(if (active) GoldAccent else Color.Transparent)
                                    .clickable { selectedTab = idx }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = if (active) Color(0xFF072117) else Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                // Scrollable Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 440.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Currency Picker Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ZAKAT_CURRENCIES.forEach { preset ->
                            val isChosen = selectedCurrency.code == preset.code
                            Surface(
                                onClick = {
                                    selectedCurrency = preset
                                    goldPricePerGram = preset.defaultGold24kPrice.toInt().toString()
                                    fitrPerPersonText = preset.defaultFitrPerPerson.toString().removeSuffix(".0")
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isChosen) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                border = BorderStroke(1.dp, if (isChosen) GoldAccent else Color.Transparent)
                            ) {
                                Text(
                                    text = "${preset.code} (${preset.symbolAr})",
                                    color = if (isChosen) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    if (selectedTab == 0) {
                        OutlinedTextField(
                            value = cashAmount,
                            onValueChange = { cashAmount = it },
                            label = { Text(if (isArabic) "المدخرات النقدية والودائع ($currencyLabel)" else "Cash & Savings ($currencyLabel)") },
                            placeholder = { Text("0.0") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldPrimary,
                                focusedLabelColor = if (isDark) GoldAccentLight else EmeraldPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = goldGrams,
                                onValueChange = { goldGrams = it },
                                label = { Text(if (isArabic) "ذهب عيار 24 (جم)" else "Gold 24K (g)") },
                                placeholder = { Text("0") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = EmeraldPrimary,
                                    focusedLabelColor = if (isDark) GoldAccentLight else EmeraldPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedTextField(
                                value = goldPricePerGram,
                                onValueChange = { goldPricePerGram = it },
                                label = { Text(if (isArabic) "سعر الجرام ($currencyLabel)" else "Price/g ($currencyLabel)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = EmeraldPrimary,
                                    focusedLabelColor = if (isDark) GoldAccentLight else EmeraldPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = debtsAmount,
                            onValueChange = { debtsAmount = it },
                            label = { Text(if (isArabic) "الديون المستحقة عليك (تُخصم اختيارياً)" else "Due Debts to Deduct (Optional)") },
                            placeholder = { Text("0.0") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldPrimary,
                                focusedLabelColor = if (isDark) GoldAccentLight else EmeraldPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Wealth Zakat Result Card
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isNisabReached) Color(0xFF0A2E21) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isNisabReached) GoldAccent.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (isArabic) "مبلغ الزكاة الواجب إخراجها (2.5%)" else "Zakat Payable (2.5%)",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (isNisabReached) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${String.format(Locale.US, "%,.2f", zakatAmount)} $currencyLabel",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        color = if (isNisabReached) GoldAccentLight else MaterialTheme.colorScheme.onSurface
                                    )
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (netWealth == 0.0) {
                                        if (isArabic) "نصاب الذهب الحالي (85 جم): ${String.format(Locale.US, "%,.0f", nisabValue)} $currencyLabel"
                                        else "Current Gold Nisab (85g): ${String.format(Locale.US, "%,.0f", nisabValue)} $currencyLabel"
                                    } else if (isNisabReached) {
                                        if (isArabic) "بلغ صافي مالك النصاب الشرعي وتجب فيه الزكاة (2.5%)"
                                        else "Net wealth reached Nisab — Zakat is due"
                                    } else {
                                        if (isArabic) "لم يبلغ النصاب الشرعي (${String.format(Locale.US, "%,.0f", nisabValue)} $currencyLabel)"
                                        else "Below Nisab (${String.format(Locale.US, "%,.0f", nisabValue)} $currencyLabel)"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isNisabReached) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                )
                            }
                        }
                    } else {
                        // ZAKAT AL-FITR TAB
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isArabic) "عدد أفراد الأسرة" else "Family Members",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isArabic) "تُخرج عن كل فرد كبير أو صغير" else "Per adult and child in household",
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { if (familyMembers > 1) familyMembers-- },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = EmeraldPrimary)
                                    }
                                    Text(
                                        text = "$familyMembers",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    IconButton(
                                        onClick = { if (familyMembers < 30) familyMembers++ },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase", tint = EmeraldPrimary)
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = fitrPerPersonText,
                            onValueChange = { fitrPerPersonText = it },
                            label = { Text(if (isArabic) "قيمة زكاة الفطر للفرد ($currencyLabel)" else "Fitr Value per Person ($currencyLabel)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldPrimary,
                                focusedLabelColor = if (isDark) GoldAccentLight else EmeraldPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A2E21)),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (isArabic) "إجمالي زكاة الفطر عن $familyMembers أفراد" else "Total Zakat al-Fitr ($familyMembers people)",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = Color.White.copy(alpha = 0.9f),
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${String.format(Locale.US, "%,.2f", totalFitrAmount)} $currencyLabel",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        color = GoldAccentLight
                                    )
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (isArabic) "تُخرج قبل صلاة عيد الفطر (ما يعادل صاعاً ~2.5 كجم من غالب قوت البلد)"
                                    else "Payable before Eid al-Fitr prayer (~2.5 kg staple food equivalent per person)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = GoldAccent,
                                        textAlign = TextAlign.Center
                                    )
                                )
                            }
                        }
                    }
                }

                // Sticky Bottom Action Bar
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            cashAmount = ""
                            goldGrams = ""
                            debtsAmount = ""
                            familyMembers = 1
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = if (isArabic) "مسح القيم" else "Clear",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                    }

                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .heightIn(min = 48.dp)
                            .testTag("zakat_dialog_done_button")
                    ) {
                        Text(
                            text = if (isArabic) "تم" else "Done",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}
