package com.example.prestaciones_rodriguezjuan.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.prestaciones_rodriguezjuan.model.PrestacionesResult

class PrestacionesViewModel : ViewModel() {

    companion object {
        const val SALARIO_MINIMO = 1300000.0
        const val AUXILIO_TRANSPORTE = 162000.0
        const val DIAS_ANIO = 360
    }

    var salario by mutableStateOf("")
        private set

    var diasTrabajados by mutableStateOf("")
        private set

    var tieneAuxilioTransporte by mutableStateOf(false)
        private set

    var resultado by mutableStateOf(PrestacionesResult())
        private set

    var mostrarError by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf("")
        private set

    fun onSalarioChange(nuevoSalario: String) {
        salario = nuevoSalario
        mostrarError = false
    }

    fun onDiasChange(nuevosDias: String) {
        diasTrabajados = nuevosDias
        mostrarError = false
    }

    fun onAuxilioChange(tieneAuxilio: Boolean) {
        tieneAuxilioTransporte = tieneAuxilio
    }

    fun calcularPrestaciones() {
        // Validar campos vacíos
        if (salario.isBlank() || diasTrabajados.isBlank()) {
            mensajeError = "Por favor, complete todos los campos"
            mostrarError = true
            resultado = PrestacionesResult()
            return
        }

        // Convertir a números
        val salarioNum = salario.toDoubleOrNull()
        val diasNum = diasTrabajados.toIntOrNull()

        // Validar que sean números válidos
        if (salarioNum == null || diasNum == null) {
            mensajeError = "Por favor, ingrese valores numéricos válidos"
            mostrarError = true
            resultado = PrestacionesResult()
            return
        }

        // Validar salario mayor a 0
        if (salarioNum <= 0) {
            mensajeError = "El salario debe ser mayor a 0"
            mostrarError = true
            resultado = PrestacionesResult()
            return
        }

        // Validar días entre 1 y 360
        if (diasNum < 1 || diasNum > 360) {
            mensajeError = "Los días trabajados deben estar entre 1 y 360"
            mostrarError = true
            resultado = PrestacionesResult()
            return
        }

        // Determinar si aplica auxilio de transporte
        val aplicaAuxilio = tieneAuxilioTransporte && (salarioNum <= 2 * SALARIO_MINIMO)

        // Calcular prestaciones
        // Prima de servicios
        val prima = (salarioNum * diasNum) / DIAS_ANIO

        // Cesantías (con o sin auxilio)
        val cesantias = if (aplicaAuxilio) {
            ((salarioNum + AUXILIO_TRANSPORTE) * diasNum) / DIAS_ANIO
        } else {
            (salarioNum * diasNum) / DIAS_ANIO
        }

        // Intereses sobre cesantías
        val interesesCesantias = (cesantias * diasNum * 0.12) / DIAS_ANIO

        // Vacaciones (solo salario base, sin auxilio)
        val vacaciones = (salarioNum * diasNum) / 720.0

        // Total
        val total = prima + cesantias + interesesCesantias + vacaciones

        // Actualizar resultado
        resultado = PrestacionesResult(
            prima = prima,
            cesantias = cesantias,
            interesesCesantias = interesesCesantias,
            vacaciones = vacaciones,
            total = total
        )

        mostrarError = false
        mensajeError = ""
    }

    fun limpiarCampos() {
        salario = ""
        diasTrabajados = ""
        tieneAuxilioTransporte = false
        resultado = PrestacionesResult()
        mostrarError = false
        mensajeError = ""
    }

    fun ocultarError() {
        mostrarError = false
    }
}