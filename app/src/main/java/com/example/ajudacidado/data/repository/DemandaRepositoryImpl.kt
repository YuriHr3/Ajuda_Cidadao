package com.example.ajudacidado.data.repository

import com.example.ajudacidado.data.local.dao.DemandaDao
import com.example.ajudacidado.data.local.entity.DemandaEntity
import com.example.ajudacidado.domain.model.*
import com.example.ajudacidado.domain.repository.DemandaRepository

class DemandaRepositoryImpl(
    private val demandaDao: DemandaDao
) : DemandaRepository {

    companion object {
        private const val TEMPO_EXPIRACAO = 24 * 60 * 60 * 1000L
    }

    override suspend fun registrar(demanda: Demanda) {
        demandaDao.inserir(
            DemandaEntity(
                id = demanda.id,
                titulo = demanda.titulo,
                descricao = demanda.descricao,
                categoria = demanda.categoria.name,
                prioridade = demanda.prioridade.name,
                status = demanda.status.name,
                localizacao = demanda.localizacao,
                dataCriacao = demanda.dataCriacao
            )
        )
    }

    override suspend fun buscarPorId(id: String): Demanda? {
        limparDemandasExpiradas()
        return demandaDao.buscarPorId(id)?.toDomain()
    }

    override suspend fun listarTodas(): List<Demanda> {
        limparDemandasExpiradas()
        return demandaDao.listarTodas().map { it.toDomain() }
    }

    override suspend fun cancelar(id: String) {
        demandaDao.atualizarStatus(
            id = id,
            novoStatus = StatusDemanda.CANCELADA.name,
            dataAlteracaoStatus = System.currentTimeMillis()
        )
    }

    override suspend fun recusar(id: String) {
        demandaDao.atualizarStatus(
            id = id,
            novoStatus = StatusDemanda.RECUSADA.name,
            dataAlteracaoStatus = System.currentTimeMillis()
        )
    }

    private suspend fun limparDemandasExpiradas() {
        val limite = System.currentTimeMillis() - TEMPO_EXPIRACAO
        demandaDao.excluirDemandasExpiradas(limite)
    }

    private fun DemandaEntity.toDomain(): Demanda {
        return Demanda(
            id = id,
            titulo = titulo,
            descricao = descricao,
            categoria = Categoria.valueOf(categoria),
            prioridade = Prioridade.valueOf(prioridade),
            status = StatusDemanda.valueOf(status),
            localizacao = localizacao,
            dataCriacao = dataCriacao
        )
    }
}