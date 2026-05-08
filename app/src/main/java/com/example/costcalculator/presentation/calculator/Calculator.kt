package com.example.costcalculator.presentation.calculator

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.pow

val PrimaryGreen = Color(0xFF26C281)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CostCalculatorScreen() {
    // State for inputs
    var loanAmount by remember { mutableStateOf("5000") }
    var term by remember { mutableStateOf("5") }
    var annualRate by remember { mutableStateOf("4.5") }
    var isYears by remember { mutableStateOf(true) }

    // State for results
    var monthlyInstallment by remember { mutableDoubleStateOf(0.0) }
    var totalInterest by remember { mutableDoubleStateOf(0.0) }
    var showResults by remember { mutableStateOf(false) }

    val amountValue = loanAmount.toDoubleOrNull() ?: 0.0

    // Handle system back button
    BackHandler(enabled = showResults) {
        showResults = false
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (!showResults) "Calculate Loan" else "Calculation result",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    if (showResults) {
                        IconButton(onClick = { showResults = false }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        containerColor = Color.White
    ) { innerPadding ->
        if (!showResults) {
            // INPUT SCREEN
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                
                Text("Loan amount", fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 8.dp))
                OutlinedTextField(
                    value = loanAmount,
                    onValueChange = { loanAmount = it },
                    modifier = Modifier.fillMaxWidth(),
                    prefix = { Text("$") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryGreen,
                        unfocusedBorderColor = Color(0xFFE0E0E0)
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                
                // Slider Section
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Min", fontSize = 12.sp, color = Color.Gray)
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("$${loanAmount}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                        Slider(
                            value = amountValue.toFloat().coerceIn(0f, 100000f),
                            onValueChange = { loanAmount = it.toInt().toString() },
                            valueRange = 0f..100000f,
                            colors = SliderDefaults.colors(
                                thumbColor = PrimaryGreen,
                                activeTrackColor = PrimaryGreen,
                                inactiveTrackColor = PrimaryGreen.copy(alpha = 0.2f)
                            )
                        )
                    }
                    Text("Max", fontSize = 12.sp, color = Color.Gray)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Loan term", fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 8.dp))
                OutlinedTextField(
                    value = term,
                    onValueChange = { term = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryGreen,
                        unfocusedBorderColor = Color(0xFFE0E0E0)
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                // Years/Months Toggle
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF5F5F5)
                    ) {
                        Row {
                            CustomToggleButton(
                                text = "Years",
                                selected = isYears,
                                onClick = { isYears = true }
                            )
                            CustomToggleButton(
                                text = "Months",
                                selected = !isYears,
                                onClick = { isYears = false }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Interest rate per year", fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 8.dp))
                OutlinedTextField(
                    value = annualRate,
                    onValueChange = { annualRate = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryGreen,
                        unfocusedBorderColor = Color(0xFFE0E0E0)
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        val amount = loanAmount.toDoubleOrNull() ?: 0.0
                        val termVal = term.toDoubleOrNull() ?: 0.0
                        val rate = annualRate.toDoubleOrNull() ?: 0.0

                        if (amount > 0 && termVal > 0) {
                            val totalMonths = if (isYears) termVal * 12 else termVal
                            val monthlyRate = rate / 12 / 100

                            if (rate == 0.0) {
                                monthlyInstallment = amount / totalMonths
                            } else {
                                val factor = (1 + monthlyRate).pow(totalMonths)
                                monthlyInstallment = amount * (monthlyRate * factor) / (factor - 1)
                            }

                            totalInterest = (monthlyInstallment * totalMonths) - amount
                            showResults = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("Calculate", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            // RESULT SCREEN
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                ResultDisplayItem("Monthly Rate", monthlyInstallment)
                Spacer(modifier = Modifier.height(40.dp))
                ResultDisplayItem("Principal amount", amountValue)
                Spacer(modifier = Modifier.height(40.dp))
                ResultDisplayItem("Total Interest", totalInterest)

                Spacer(modifier = Modifier.weight(1f))

                OutlinedButton(
                    onClick = { /* Action */ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, PrimaryGreen),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGreen)
                ) {
                    Text("Compare loan rates", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun CustomToggleButton(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(
                if (selected) PrimaryGreen else Color.Transparent,
                RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) Color.White else Color.Gray,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun ResultDisplayItem(label: String, value: Double) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label, 
            color = Color.Black.copy(alpha = 0.7f), 
            fontSize = 18.sp, 
            fontWeight = FontWeight.Medium
        )
        Text(
            text = "$${String.format(Locale.getDefault(), "%.2f", value)}",
            color = PrimaryGreen,
            fontSize = 54.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}
