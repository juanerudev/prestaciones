package com.example.prestaciones_rodriguezjuan.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prestaciones_rodriguezjuan.viewmodel.PrestacionesViewModel
import java.text.NumberFormat
import java.util.*

@Composable
fun PrestacionesScreen(viewModel: PrestacionesViewModel, modifier: Modifier = Modifier) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("es", "CO"))

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Título
        Text(
            text = "CALCULADORA DE PRESTACIONES SOCIALES",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        // Información base
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Datos base (2024):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "• SMLMV: ${currencyFormat.format(PrestacionesViewModel.SALARIO_MINIMO)}",
                    fontSize = 12.sp
                )
                Text(
                    text = "• Auxilio de transporte: ${currencyFormat.format(PrestacionesViewModel.AUXILIO_TRANSPORTE)}",
                    fontSize = 12.sp
                )
            }
        }

        // Campo de Salario
        OutlinedTextField(
            value = viewModel.salario,
            onValueChange = { viewModel.onSalarioChange(it) },
            label = { Text("Salario Mensual") },
            placeholder = { Text("Ingrese el salario") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            prefix = { Text("$") }
        )

        // Campo de Días Trabajados
        OutlinedTextField(
            value = viewModel.diasTrabajados,
            onValueChange = { viewModel.onDiasChange(it) },
            label = { Text("Días Trabajados") },
            placeholder = { Text("Entre 1 y 360") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            supportingText = { Text("Máximo 360 días", fontSize = 12.sp) }
        )

        // Switch para auxilio de transporte
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "¿Recibe auxilio de transporte?",
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Solo si salario ≤ ${currencyFormat.format(2 * PrestacionesViewModel.SALARIO_MINIMO)}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = viewModel.tieneAuxilioTransporte,
                    onCheckedChange = { viewModel.onAuxilioChange(it) }
                )
            }
        }

        // Botones
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = { viewModel.calcularPrestaciones() },
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Calcular",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedButton(
                onClick = { viewModel.limpiarCampos() },
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Limpiar",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Mostrar resultados
        if (viewModel.resultado.total > 0) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "RESULTADOS",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Card de resultados
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Prima de servicios
                    ResultadoItem(
                        concepto = "Prima de Servicios",
                        valor = currencyFormat.format(viewModel.resultado.prima)
                    )

                    HorizontalDivider()

                    // Cesantías
                    ResultadoItem(
                        concepto = "Cesantías",
                        valor = currencyFormat.format(viewModel.resultado.cesantias)
                    )

                    HorizontalDivider()

                    // Intereses sobre cesantías
                    ResultadoItem(
                        concepto = "Intereses s/Cesantías",
                        valor = currencyFormat.format(viewModel.resultado.interesesCesantias)
                    )

                    HorizontalDivider()

                    // Vacaciones
                    ResultadoItem(
                        concepto = "Vacaciones",
                        valor = currencyFormat.format(viewModel.resultado.vacaciones)
                    )
                }
            }

            // Total destacado
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "TOTAL PRESTACIONES",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = currencyFormat.format(viewModel.resultado.total),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    // AlertDialog para errores
    if (viewModel.mostrarError) {
        AlertDialog(
            onDismissRequest = { viewModel.ocultarError() },
            title = { Text("Error de validación") },
            text = { Text(viewModel.mensajeError) },
            confirmButton = {
                TextButton(onClick = { viewModel.ocultarError() }) {
                    Text("Entendido")
                }
            }
        )
    }
}

@Composable
fun ResultadoItem(concepto: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = concepto,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = valor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}