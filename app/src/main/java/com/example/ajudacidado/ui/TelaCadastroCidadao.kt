
package com.example.ajudacidado.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

@Composable
fun TelaCadastroCidadao(
    onVoltar: () -> Unit,
    onCadastrar: () -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var dataNascimento by remember { mutableStateOf("") }
    var cpf by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var confirmarSenha by remember { mutableStateOf("") }

    var erros by remember { mutableStateOf(emptyMap<String, String>()) }

    fun validarCPF(cpfInformado: String): Boolean {
        val numeros = cpfInformado.filter { it.isDigit() }

        if (numeros.length != 11) return false
        if (numeros.all { it == numeros[0] }) return false

        val primeiroDigito = numeros.substring(0, 9)
            .map { it.digitToInt() }
            .let { digitos ->
                val soma = digitos.mapIndexed { index, numero ->
                    numero * (10 - index)
                }.sum()

                val resto = soma % 11
                if (resto < 2) 0 else 11 - resto
            }

        val segundoDigito = numeros.substring(0, 10)
            .map { it.digitToInt() }
            .let { digitos ->
                val soma = digitos.mapIndexed { index, numero ->
                    numero * (11 - index)
                }.sum()

                val resto = soma % 11
                if (resto < 2) 0 else 11 - resto
            }

        return numeros[9].digitToInt() == primeiroDigito &&
                numeros[10].digitToInt() == segundoDigito
    }

    fun validarData(data: String): Boolean {
        return try {
            val formatter = DateTimeFormatter
                .ofPattern("dd/MM/uuuu")
                .withResolverStyle(ResolverStyle.STRICT)

            val dataConvertida = LocalDate.parse(data, formatter)

            !dataConvertida.isAfter(LocalDate.now())
        } catch (e: Exception) {
            false
        }
    }

    fun validarCampos(): Boolean {
        val novosErros = mutableMapOf<String, String>()

        if (nome.isBlank()) {
            novosErros["nome"] = "Informe seu nome completo."
        }

        if (!validarData(dataNascimento)) {
            novosErros["data"] = "Informe uma data válida no formato DD/MM/AAAA."
        }

        if (!validarCPF(cpf)) {
            novosErros["cpf"] = "CPF inválido."
        }

        if (!email.matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))) {
            novosErros["email"] = "Informe um e-mail válido."
        }

        if (senha.length < 8) {
            novosErros["senha"] = "A senha deve possuir pelo menos 8 caracteres."
        }

        if (confirmarSenha != senha) {
            novosErros["confirmarSenha"] = "As senhas não coincidem."
        }

        erros = novosErros

        return novosErros.isEmpty()
    }

    Scaffold { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Criar conta",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Preencha seus dados para utilizar o Voz Cidadã.",
                style = MaterialTheme.typography.bodyLarge
            )

            OutlinedTextField(
                value = nome,
                onValueChange = {
                    nome = it
                    erros = erros - "nome"
                },
                label = { Text("Nome completo") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = erros.containsKey("nome")
            )

            erros["nome"]?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            OutlinedTextField(
                value = dataNascimento,
                onValueChange = {
                    dataNascimento = it
                    erros = erros - "data"
                },
                label = { Text("Data de nascimento") },
                placeholder = { Text("DD/MM/AAAA") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = erros.containsKey("data")
            )

            erros["data"]?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            OutlinedTextField(
                value = cpf,
                onValueChange = {
                    cpf = it
                    erros = erros - "cpf"
                },
                label = { Text("CPF") },
                placeholder = { Text("000.000.000-00") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = erros.containsKey("cpf")
            )

            erros["cpf"]?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    erros = erros - "email"
                },
                label = { Text("E-mail") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = erros.containsKey("email")
            )

            erros["email"]?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            OutlinedTextField(
                value = senha,
                onValueChange = {
                    senha = it
                    erros = erros - "senha"
                    erros = erros - "confirmarSenha"
                },
                label = { Text("Senha") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                isError = erros.containsKey("senha")
            )

            erros["senha"]?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            OutlinedTextField(
                value = confirmarSenha,
                onValueChange = {
                    confirmarSenha = it
                    erros = erros - "confirmarSenha"
                },
                label = { Text("Confirmar senha") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                isError = erros.containsKey("confirmarSenha")
            )

            erros["confirmarSenha"]?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = {
                    if (validarCampos()) {
                        onCadastrar()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                Text("Cadastrar")
            }

            Button(
                onClick = onVoltar,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Voltar")
            }
        }
    }
}
