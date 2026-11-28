package com.example.ajudacidado.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ajudacidado.domain.model.Demanda
import com.example.ajudacidado.domain.model.StatusDemanda

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaDetalheDemanda(
    demanda: Demanda,
    onVoltar: () -> Unit,
    onCancelar: () -> Unit
) {
    var mostrarConfirmacao by remember { mutableStateOf(false) }

    val podeCancelar = demanda.status != StatusDemanda.CONCLUIDA &&
            demanda.status != StatusDemanda.RECUSADA &&
            demanda.status != StatusDemanda.CANCELADA

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalhes da demanda") }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text("Título: ${demanda.titulo}")

                    Text("Descrição: ${demanda.descricao}")

                    Text("Categoria: ${demanda.categoria}")

                    Text("Prioridade: ${demanda.prioridade}")

                    Text("Status: ${demanda.status}")

                    Text(
                        "Localização: ${
                            demanda.localizacao ?: "Não informada"
                        }"
                    )
                }
            }

            if (podeCancelar) {
                Button(
                    onClick = {
                        mostrarConfirmacao = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancelar demanda")
                }
            }

            Button(
                onClick = onVoltar,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Voltar")
            }
        }
    }

    if (mostrarConfirmacao) {
        AlertDialog(
            onDismissRequest = {
                mostrarConfirmacao = false
            },
            title = {
                Text("Cancelar demanda")
            },
            text = {
                Text(
                    "Tem certeza que deseja cancelar esta demanda? " +
                            "Essa ação alterará o status da solicitação."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarConfirmacao = false
                        onCancelar()
                    }
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostrarConfirmacao = false
                    }
                ) {
                    Text("Voltar")
                }
            }
        )
    }
}