package com.example.ajudacidado.domain.usecase

import com.example.ajudacidado.domain.repository.DemandaRepository

class CancelarDemandaUseCase(
    private val repository: DemandaRepository
) {

    suspend operator fun invoke(id: String) {
        repository.cancelar(id)
    }
}