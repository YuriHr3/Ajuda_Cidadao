package com.example.ajudacidado

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.ajudacidado.data.local.DatabaseProvider
import com.example.ajudacidado.data.repository.DemandaRepositoryImpl
import com.example.ajudacidado.domain.model.Demanda
import com.example.ajudacidado.domain.model.Prioridade
import com.example.ajudacidado.domain.model.StatusDemanda
import com.example.ajudacidado.ui.DemandaViewModel
import com.example.ajudacidado.ui.DemandaViewModelFactory
import com.example.ajudacidado.ui.TelaCadastroCidadao
import com.example.ajudacidado.ui.TelaCadastroDemanda
import com.example.ajudacidado.ui.TelaDetalheDemanda
import com.example.ajudacidado.ui.TelaInicialCidada
import com.example.ajudacidado.ui.TelaListaDemandas
import com.example.ajudacidado.ui.TelaLogin
import com.example.ajudacidado.ui.VozCidadaNavigationBar
import com.example.ajudacidado.ui.theme.AjudaCidadãoTheme
import java.util.UUID
import androidx.compose.runtime.Composable
import com.example.ajudacidado.worker.AgendamentoLimpezaDemandas

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AgendamentoLimpezaDemandas.agendar(this)

        enableEdgeToEdge()

        val database = DatabaseProvider.getDatabase(this)

        val repository = DemandaRepositoryImpl(
            database.demandaDao()
        )

        val factory = DemandaViewModelFactory(repository)

        val viewModel = ViewModelProvider(
            this,
            factory
        )[DemandaViewModel::class.java]

        setContent {
            AjudaCidadãoTheme {
                AppVozCidada(viewModel)
            }
        }
    }
}

@Composable
fun AppVozCidada(viewModel: DemandaViewModel) {

    var telaAtual by remember {
        mutableIntStateOf(0)
    }

    var demandas by remember {
        mutableStateOf<List<Demanda>>(emptyList())
    }

    var demandaSelecionada by remember {
        mutableStateOf<Demanda?>(null)
    }

    LaunchedEffect(telaAtual) {
        if (telaAtual == 2) {
            viewModel.listarDemandas { resultado ->
                demandas = resultado
            }
        }
    }

    BackHandler(enabled = telaAtual != 0) {
        when (telaAtual) {
            1 -> telaAtual = 0
            2 -> telaAtual = 1
            3 -> telaAtual = 2
            4 -> telaAtual = 1
            5 -> telaAtual = 0
            6 -> telaAtual = 0
        }
    }

    Scaffold(
        bottomBar = {
            if (telaAtual in 1..3) {
                VozCidadaNavigationBar(
                    telaSelecionada = if (telaAtual == 1) 0 else 1,
                    onSelecionarTela = { novaTela ->
                        demandaSelecionada = null
                        telaAtual = if (novaTela == 0) 1 else 2
                    }
                )
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    if (telaAtual in 1..3) paddingValues
                    else androidx.compose.foundation.layout.PaddingValues()
                )
        ) {

            when (telaAtual) {

                // LOGIN
                0 -> {
                    TelaLogin(
                        onEntrar = {
                            telaAtual = 1
                        },
                        onCriarConta = {
                            telaAtual = 5
                        },
                        onEsqueciSenha = {
                            telaAtual = 6
                        }
                    )
                }

                // HOME
                1 -> {
                    TelaInicialCidada(
                        onMinhasDemandas = {
                            telaAtual = 2
                        },
                        onCriarDemanda = {
                            telaAtual = 4
                        }
                    )
                }

                // LISTA DE DEMANDAS
                2 -> {
                    TelaListaDemandas(
                        demandas = demandas,
                        onSelecionarDemanda = { demanda ->
                            demandaSelecionada = demanda
                            telaAtual = 3
                        }
                    )
                }

                // DETALHE DA DEMANDA
                3 -> {
                    demandaSelecionada?.let { demanda ->
                        TelaDetalheDemanda(
                            demanda = demanda,
                            onVoltar = {
                                telaAtual = 2
                            },
                            onCancelar = {
                                viewModel.cancelarDemanda(demanda.id) { sucesso ->
                                    if (sucesso) {
                                        demandaSelecionada = null
                                        telaAtual = 2
                                    }
                                }
                            }
                        )
                    }
                }

                // CADASTRO DE DEMANDA
                4 -> {
                    TelaCadastroDemanda(
                        onSalvar = {
                                titulo,
                                descricao,
                                categoria,
                                localizacao,
                                onResultado ->

                            val demanda = Demanda(
                                id = UUID.randomUUID().toString(),
                                titulo = titulo,
                                descricao = descricao,
                                categoria = categoria,
                                prioridade = Prioridade.MEDIA,
                                status = StatusDemanda.RECEBIDA,
                                localizacao = localizacao.ifBlank {
                                    null
                                },
                                dataCriacao = System.currentTimeMillis()
                            )

                            viewModel.registrarDemanda(demanda) { sucesso ->
                                onResultado(sucesso)

                                if (sucesso) {
                                    telaAtual = 2
                                }
                            }
                        }
                    )
                }

                // CADASTRO DE CIDADÃO
                5 -> {
                    TelaCadastroCidadao(
                        onVoltar = {
                            telaAtual = 0
                        },
                        onCadastrar = {
                            telaAtual = 0
                        }
                    )
                }

                // RECUPERAÇÃO DE SENHA
                6 -> {
                    Column {
                        Text("Recuperação de senha")

                        Text(
                            "A recuperação de senha será integrada " +
                                    "ao serviço de autenticação."
                        )

                        Button(
                            onClick = {
                                telaAtual = 0
                            }
                        ) {
                            Text("Voltar para Login")
                        }
                    }
                }
            }
        }
    }
}
