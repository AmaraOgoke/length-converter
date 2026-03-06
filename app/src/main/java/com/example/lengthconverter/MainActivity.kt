package com.example.lengthconverter // Update this to match your project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 1. Define our Custom Blue Color Palette
val LightBlueBg = Color(0xFFE3F2FD)
val PrimaryBlue = Color(0xFF1976D2)
val DarkBlueText = Color(0xFF0D47A1)
val ButtonBlue = Color(0xFF2196F3)

private val BlueColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    background = LightBlueBg,
    onBackground = DarkBlueText
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = BlueColorScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    LengthConverterScreen()
                }
            }
        }
    }
}

@Composable
fun LengthConverterScreen() {
    val units = listOf("Kilometers", "Meters", "Centimeters", "Millimeters", "Miles", "Yards", "Feet", "Inches")

    var inputValue by remember { mutableStateOf("") }
    var outputValue by remember { mutableStateOf("") }
    var fromUnit by remember { mutableStateOf("Meters") }
    var toUnit by remember { mutableStateOf("Feet") }

    // Function to handle the conversion logic
    fun calculateConversion() {
        val input = inputValue.toDoubleOrNull() ?: 0.0

        // First, convert the input to a base unit (Meters)
        val valueInMeters = when (fromUnit) {
            "Kilometers" -> input * 1000.0
            "Meters" -> input
            "Centimeters" -> input / 100.0
            "Millimeters" -> input / 1000.0
            "Miles" -> input * 1609.34
            "Yards" -> input * 0.9144
            "Feet" -> input * 0.3048
            "Inches" -> input * 0.0254
            else -> input
        }

        // Second, convert from Meters to the target unit
        val result = when (toUnit) {
            "Kilometers" -> valueInMeters / 1000.0
            "Meters" -> valueInMeters
            "Centimeters" -> valueInMeters * 100.0
            "Millimeters" -> valueInMeters * 1000.0
            "Miles" -> valueInMeters / 1609.34
            "Yards" -> valueInMeters / 0.9144
            "Feet" -> valueInMeters / 0.3048
            "Inches" -> valueInMeters / 0.0254
            else -> valueInMeters
        }

        outputValue = "%.4f".format(result) // Format to 4 decimal places
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Length Converter",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = DarkBlueText,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        OutlinedTextField(
            value = inputValue,
            onValueChange = {
                inputValue = it
                calculateConversion() // Auto-calculate as the user types
            },
            label = { Text("Enter Value") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryBlue,
                unfocusedBorderColor = PrimaryBlue.copy(alpha = 0.5f),
                focusedLabelColor = DarkBlueText
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Row to hold the two dropdown menus side-by-side
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            UnitDropdown(
                label = "From",
                currentSelection = fromUnit,
                options = units,
                onSelectionChange = {
                    fromUnit = it
                    calculateConversion()
                }
            )

            UnitDropdown(
                label = "To",
                currentSelection = toUnit,
                options = units,
                onSelectionChange = {
                    toUnit = it
                    calculateConversion()
                }
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "Result:",
            fontSize = 20.sp,
            color = DarkBlueText
        )

        Text(
            text = "$outputValue $toUnit",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryBlue,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

// A reusable Composable for our Dropdown Menus
@Composable
fun UnitDropdown(
    label: String,
    currentSelection: String,
    options: List<String>,
    onSelectionChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = DarkBlueText, fontWeight = FontWeight.SemiBold)
        Button(
            onClick = { expanded = true },
            colors = ButtonDefaults.buttonColors(containerColor = ButtonBlue),
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text(currentSelection, color = Color.White)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, color = DarkBlueText) },
                    onClick = {
                        onSelectionChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}