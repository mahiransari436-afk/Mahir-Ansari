package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettings
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LocalIslamicAccents
import java.text.NumberFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZakatCalculatorScreen(
    settings: AppSettings,
    onCurrencyChange: (String) -> Unit,
    onBack: () -> Unit,
) {
    val accents = LocalIslamicAccents.current
    val currencies = listOf("USD", "INR", "PKR", "GBP", "EUR", "SAR", "AED")
    var useSilverNisab by remember { mutableStateOf(true) }

    var cash by remember { mutableStateOf("") }
    var goldGrams by remember { mutableStateOf("") }
    var goldRate by remember { mutableStateOf("85") }
    var silverGrams by remember { mutableStateOf("") }
    var silverRate by remember { mutableStateOf("1.0") }
    var investments by remember { mutableStateOf("") }
    var businessInventory by remember { mutableStateOf("") }
    var liabilities by remember { mutableStateOf("") }

    val goldValue = (goldGrams.toDoubleOrNull() ?: 0.0) * (goldRate.toDoubleOrNull() ?: 0.0)
    val silverValue = (silverGrams.toDoubleOrNull() ?: 0.0) * (silverRate.toDoubleOrNull() ?: 0.0)
    val totalAssets = (cash.toDoubleOrNull() ?: 0.0) +
        goldValue + silverValue +
        (investments.toDoubleOrNull() ?: 0.0) +
        (businessInventory.toDoubleOrNull() ?: 0.0)
    val netWealth = (totalAssets - (liabilities.toDoubleOrNull() ?: 0.0)).coerceAtLeast(0.0)

    val nisabValue = if (useSilverNisab) {
        612.36 * (silverRate.toDoubleOrNull() ?: 0.0)
    } else {
        87.48 * (goldRate.toDoubleOrNull() ?: 0.0)
    }
    val meetsNisab = nisabValue > 0 && netWealth >= nisabValue
    val zakatDue = if (meetsNisab) netWealth * 0.025 else 0.0

    val fmt = remember { NumberFormat.getNumberInstance().apply { maximumFractionDigits = 2 } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        TopAppBar(
            title = { Text("Zakat Calculator") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Summary Result Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(EmeraldDeep, EmeraldMid)))
                        .padding(20.dp),
                ) {
                    Column {
                        Text(
                            text = "ESTIMATED ZAKAT DUE (2.5%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${settings.zakatCurrency} ${fmt.format(zakatDue)}",
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Net Zakatable Wealth: ${settings.zakatCurrency} ${fmt.format(netWealth)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.88f),
                        )
                        Text(
                            text = if (meetsNisab) "Above Nisab (${settings.zakatCurrency} ${fmt.format(nisabValue)}) — Zakat is obligatory."
                            else "Below Nisab threshold (${settings.zakatCurrency} ${fmt.format(nisabValue)}).",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (meetsNisab) GoldBright else Color.White.copy(alpha = 0.72f),
                        )
                    }
                }
            }

            // Currency Selector
            item {
                Text("Currency", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(currencies) { code ->
                        FilterChip(
                            selected = settings.zakatCurrency == code,
                            onClick = { onCurrencyChange(code) },
                            label = { Text(code) },
                        )
                    }
                }
            }

            // Nisab Standard Selector
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = useSilverNisab,
                        onClick = { useSilverNisab = true },
                        label = { Text("Silver Nisab (612.36g)") },
                    )
                    FilterChip(
                        selected = !useSilverNisab,
                        onClick = { useSilverNisab = false },
                        label = { Text("Gold Nisab (87.48g)") },
                    )
                }
            }

            item {
                ZakatInputField("Cash & Bank Savings (${settings.zakatCurrency})", cash, { cash = it }, "zakat_cash_input")
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ZakatInputField("Gold (grams)", goldGrams, { goldGrams = it }, "zakat_gold_input", Modifier.weight(1f))
                    ZakatInputField("Rate / gram", goldRate, { goldRate = it }, "zakat_gold_rate", Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ZakatInputField("Silver (grams)", silverGrams, { silverGrams = it }, "zakat_silver_input", Modifier.weight(1f))
                    ZakatInputField("Rate / gram", silverRate, { silverRate = it }, "zakat_silver_rate", Modifier.weight(1f))
                }
            }
            item {
                ZakatInputField("Investments & Shares (${settings.zakatCurrency})", investments, { investments = it }, "zakat_invest_input")
            }
            item {
                ZakatInputField("Business Inventory (${settings.zakatCurrency})", businessInventory, { businessInventory = it }, "zakat_business_input")
            }
            item {
                ZakatInputField("Immediate Debts / Liabilities (${settings.zakatCurrency})", liabilities, { liabilities = it }, "zakat_liabilities_input")
            }

            item {
                OutlinedButton(
                    onClick = {
                        cash = ""
                        goldGrams = ""
                        silverGrams = ""
                        investments = ""
                        businessInventory = ""
                        liabilities = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Clear All Fields")
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                ) {
                    Text(
                        text = "Note: Enter current local gold and silver prices per gram for accurate Nisab calculation. Consult a qualified scholar for complex estate or business rulings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ZakatInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { next ->
            if (next.isEmpty() || next.matches(Regex("^\\d*\\.?\\d*$"))) {
                onValueChange(next)
            }
        },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag(tag),
    )
}
