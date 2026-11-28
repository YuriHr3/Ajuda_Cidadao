package com.example.ajudacidado.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ajudacidado.domain.model.Demanda
import com.example.ajudacidado.domain.repository.DemandaRepository
import com.example.ajudacidado.domain.usecase.CancelarDemandaUseCase
import com.example.ajudacidado.domain.usecase.RegistrarDemandaUseCase
import com.example.ajudacidado.domain.usecase.ValidarDemandaUseCase
import kotlinx.coroutines.launch

class DemandaViewModel(
    private val repository: DemandaRepository
) : ViewModel() {

    private val registrarDemandaUseCase =
        RegistrarDemandaUseCase(
            repository,
            ValidarDemandaUseCase()
        )

    private val cancelarDemandaUseCase =
        CancelarDemandaUseCase(repository)

    fun registrarDemanda(
        demanda: Demanda,
        onResultado: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val resultado = registrarDemandaUseCase(demanda)
            onResultado(resultado)
        }
    }

    fun listarDemandas(
        onResultado: (List<Demanda>) -> Unit
    ) {
        viewModelScope.launch {
            onResultado(repository.listarTodas())
        }
    }

    fun cancelarDemanda(
        id: String,
        onResultado: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                cancelarDemandaUseCase(id)
                onResultado(true)
            } catch (e: Exception) {
                onResultado(false)
            }
        }
    }
}