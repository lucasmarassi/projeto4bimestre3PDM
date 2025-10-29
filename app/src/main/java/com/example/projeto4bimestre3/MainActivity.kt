// Define o pacote do app (nome único que identifica o projeto no Android)
package com.example.projeto4bimestre3

// ✅ Importações necessárias — trazem classes e funções de outras bibliotecas
// para o código poder usar recursos como navegação, layout e o Compose
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.projeto4bimestre3.data.House
import com.example.projeto4bimestre3.data.MainViewModel
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.graphics.Color


// 🚀 Classe principal do aplicativo — é o ponto de entrada da aplicação Android
class MainActivity : ComponentActivity() {

    // Cria uma instância do ViewModel (controlador que lida com dados e banco)
    private val viewModel: MainViewModel by viewModels()

    // Função chamada quando a Activity é criada
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Define o conteúdo da tela usando o Jetpack Compose
        setContent {

            // Cria o controlador de navegação, responsável por mudar de telas
            val navController = rememberNavController()

            // Define as rotas (ou telas) do aplicativo usando NavHost
            NavHost(
                navController = navController,   // Define o controlador usado
                startDestination = "home"         // Define qual tela abre primeiro
            ) {

                // Tela principal (lista de casas)
                composable("home") {
                    // Chama a função que mostra a tela principal e passa o ViewModel
                    AppScreen(navController, viewModel)
                }

                // Tela de doces — recebe o ID da casa clicada
                composable("candy/{houseId}") { backStackEntry ->

                    // Recupera o valor passado pela navegação (ID da casa)
                    val houseId = backStackEntry.arguments?.getString("houseId")?.toInt() ?: 0

                    // Chama a tela CandyScreen passando o ViewModel e o ID da casa
                    CandyScreen(viewModel, houseId, navController)
                }
            }
        }
    }
}


// 🎨 Função que desenha a tela principal (lista e cadastro de casas)
@OptIn(ExperimentalMaterial3Api::class) // Permite usar recursos experimentais do Material3
@Composable
fun AppScreen(navController: NavHostController, viewModel: MainViewModel) {

    // 🔹 Variáveis de estado — guardam o que o usuário digita nos campos
    var name by remember { mutableStateOf("") }      // Nome da casa
    var address by remember { mutableStateOf("") }   // Endereço
    var scare by remember { mutableStateOf("") }     // Nível de susto

    // 🔹 Lista com todas as casas cadastradas no banco
    var houses by remember { mutableStateOf(listOf<House>()) }
    var ranking by remember { mutableStateOf(listOf<Pair<String, Int>>()) }


    // 🔹 Executa uma ação ao abrir a tela (busca as casas do banco)
    LaunchedEffect(Unit) {
        viewModel.getAllHouses { houses = it } // Atualiza a variável houses
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        //  Fundo de Halloween
        Image(
            painter = painterResource(id = R.drawable.background_halloween),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // 🔹 Layout principal — usa Column (coloca os elementos um embaixo do outro)
        // 🔹 Layout principal — agora com rolagem ativada
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            item {
                Text(
                    text = "🏠 Trick-or-Treat Tracker",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFFFFA500)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome da casa", color = Color.White) },
                    colors = TextFieldDefaults.textFieldColors(containerColor = Color(0x80000000)),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Endereço", color = Color.White) },
                    colors = TextFieldDefaults.textFieldColors(containerColor = Color(0x80000000)),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = scare,
                    onValueChange = { scare = it },
                    label = { Text("Nível de susto (0–5)", color = Color.White) },
                    colors = TextFieldDefaults.textFieldColors(containerColor = Color(0x80000000)),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (name.isNotEmpty() && scare.isNotEmpty()) {
                            viewModel.addHouse(name, address, scare.toInt())
                            viewModel.getAllHouses { houses = it }
                            name = ""
                            address = ""
                            scare = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                ) {
                    Text("Adicionar casa", color = Color.Black)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                Text("Casas cadastradas:", color = Color(0xFFFFA500))
            }

            // Lista de casas cadastradas
            items(houses) { house ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0x80000000))
                ) {
                    Column(Modifier.padding(8.dp)) {
                        Text("${house.name} (${house.scare_level}/5 de susto)", color = Color.White)
                        Text("Endereço: ${house.address ?: "—"}", color = Color.LightGray)
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = { navController.navigate("candy/${house.id}") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                        ) {
                            Text("Ver doces 🍬", color = Color.Black)
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        viewModel.getCandyRanking { result ->
                            ranking = result.ifEmpty { emptyList() }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                ) {
                    Text("Mostrar ranking 🎃", color = Color.Black)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Casas mais generosas 🍭:", color = Color.White)
            }

            // Lista de ranking
            items(ranking) { item ->
                Text(
                    text = "🏚️ ${item.first}: ${item.second} doces",
                    color = Color(0xFFFFA500),
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            if (ranking.isEmpty()) {
                item {
                    Text("Nenhum doce cadastrado ainda 🎃", color = Color.LightGray)
                }
            }
        }

    }
}
