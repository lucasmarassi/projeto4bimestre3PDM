package com.example.projeto4bimestre3

// 📦 Importações necessárias para o Compose e o ViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController // ✅ Import para o controle de navegação
import com.example.projeto4bimestre3.data.MainViewModel
import com.example.projeto4bimestre3.data.Candy

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CandyScreen(viewModel: MainViewModel, houseId: Int, navController: NavHostController) {
    // 🧠 Estados que guardam o que o usuário digita e os dados vindos do banco
    var type by remember { mutableStateOf("") } // tipo do doce
    var qty by remember { mutableStateOf("") }  // quantidade digitada
    var candies by remember { mutableStateOf(listOf<Candy>()) } // lista de doces salvos
    var total by remember { mutableStateOf(0) } // total de doces cadastrados

    // 🚀 Executa ao abrir a tela — busca doces e total no banco
    LaunchedEffect(Unit) {
        viewModel.getCandyByHouse(houseId) { candies = it }
        viewModel.getTotalCandyByHouse(houseId) { total = it }
    }

    // 🎨 Layout principal
    Column(Modifier.padding(16.dp)) {

        // 🔙 Botão de voltar à tela anterior
        Button(
            onClick = { navController.popBackStack() }, // volta para a tela anterior
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary
            )
        ) {
            Text("← Voltar")
        }

        Spacer(Modifier.height(16.dp))

        // 🏷️ Título da tela
        Text("🍭 Registro de Doces", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))

        // 🔹 Campo: Tipo de doce
        TextField(
            value = type,
            onValueChange = { type = it },
            label = { Text("Tipo de doce") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        // 🔹 Campo: Quantidade
        TextField(
            value = qty,
            onValueChange = { qty = it },
            label = { Text("Quantidade") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        // 🔘 Botão: Adicionar doce
        Button(
            onClick = {
                // Só executa se o tipo e a quantidade tiverem sido preenchidos
                if (type.isNotEmpty() && qty.isNotEmpty()) {

                    // Insere no banco via ViewModel
                    viewModel.addCandy(houseId, type, qty.toInt())

                    // Atualiza a lista e o total imediatamente
                    viewModel.getCandyByHouse(houseId) { candies = it }
                    viewModel.getTotalCandyByHouse(houseId) { total = it }

                    // Limpa os campos de entrada
                    type = ""
                    qty = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Adicionar doce")
        }

        Spacer(Modifier.height(16.dp))

        // 📊 Exibe total de doces cadastrados
        Text("Total de doces: $total 🍬", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        // 📋 Lista os doces cadastrados
        LazyColumn {
            items(candies) { candy ->
                Text("- ${candy.type}: ${candy.qty} unidades")
            }
        }
    }
}
