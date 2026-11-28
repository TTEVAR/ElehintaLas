package com.example.elehinta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NeonTheme {
                Surface(  modifier = Modifier.fillMaxWidth(),
                    color = Color.Black,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(2.dp, NeonGreen)
                    ) {
                    ElectricityCostScreen()
                }
            }
        }
    }
}
val NeonGreen = Color(0xFF39FF14)
val NeonOrange = Color(0xFFFF6700)
val Interceptor = FontFamily(Font(R.font.interceptor))

const val TransferFees = 3.97

private val NeonColors = darkColorScheme(
    primary = NeonGreen,
    onPrimary = Color.Black,
    background = Color.Black,
    onBackground = NeonGreen,
    surface = Color.Black,
    onSurface = NeonGreen,
    onSurfaceVariant = NeonGreen,
    outline = NeonGreen,
    primaryContainer = Color.Black,
    onPrimaryContainer = NeonGreen
)

private val NeonTypography = Typography(
    headlineMedium = TextStyle(fontFamily = Interceptor, fontSize = 28.sp),
    titleLarge = TextStyle(fontFamily = Interceptor, fontSize = 22.sp),
    bodyLarge = TextStyle(fontFamily = Interceptor, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = Interceptor, fontSize = 14.sp),
    bodySmall = TextStyle(fontFamily = Interceptor, fontSize = 12.sp)
)

@Composable
fun NeonTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NeonColors,
        typography = NeonTypography,
        content = content
    )
}

@Composable
fun ElectricityCostScreen() {
    // ---- State variables ----
    var consumptionText by remember { mutableStateOf("") }
    var priceSlider by remember { mutableStateOf(25f) }
    var reducedVat by remember { mutableStateOf(false) }
    var includeTransfer by remember { mutableStateOf(true) }

    // ---- Calculation ----
    val consumption = consumptionText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val priceCents = priceSlider.roundToInt()
    val vatPercent = if (reducedVat) 10 else 24

    val energyCost = priceCents / 100.0 * consumption
    val transferCost = if (includeTransfer) TransferFees / 100.0 * consumption else 0.0
    val cost = energyCost + transferCost

    val vatAmount = cost * vatPercent / 100.0
    val payment = cost + vatAmount

    // ---- UI ----
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Cost of electricity",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = consumptionText,
            onValueChange = { consumptionText = it },
            label = { Text("Consumption (kWh)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )


        Text(text = String.format(java.util.Locale.US, "Price/kWh %.2f", priceCents / 100.0))
                Slider(
            value = priceSlider,
            onValueChange = { priceSlider = it },
            valueRange = 0f..100f,
            modifier = Modifier.fillMaxWidth()
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = reducedVat,
                onCheckedChange = { reducedVat = it }
            )
            Text(text = "VAT 10%")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = includeTransfer,
                onCheckedChange = { includeTransfer = it }
            )
            Text(text = "ii transfer fee\n3.97snt/kWh")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF333338),
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(2.dp, NeonOrange)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = String.format(java.util.Locale.US, "Transfer: %.2f €", transferCost),
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = String.format(java.util.Locale.US, "Cost: %.2f €", cost),
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = String.format(java.util.Locale.US, "VAT ($vatPercent %%): %.2f €", vatAmount),
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = String.format(java.util.Locale.US, "Payment: %.2f €", payment),
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }
    }
}
