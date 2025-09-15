package br.com.example.atividadepersonagens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.com.example.atividadepersonagens.data.DadosPersonagens
import br.com.example.atividadepersonagens.model.Personagem
import br.com.example.atividadepersonagens.ui.theme.AtividadePersonagensTheme


// Definição das rotas para navegação
object AppRoutes {
    const val LISTA_PERSONAGENS = "lista_personagens"
    const val DETALHES_PERSONAGEM_ROUTE_TEMPLATE = "detalhes_personagem/{personagemId}" // Template da rota
    fun detalhesRoute(personagemId: Int) = "detalhes_personagem/$personagemId" // Função para construir a rota
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AtividadePersonagensTheme {
                // O Scaffold principal pode ser removido se PersonagensApp gerenciar o seu próprio
                // ou mantido se você quiser uma TopAppBar/BottomBar global para todo o app
                // que não seja específica de cada tela de navegação.
                // Por simplicidade, PersonagensApp irá gerenciar o preenchimento.
                PersonagensApp()
            }
        }
    }
}

@Composable
fun PersonagensApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.LISTA_PERSONAGENS,
        modifier = modifier.fillMaxSize() // O NavHost deve preencher o espaço disponível
    ) {
        // Tela da Lista de Personagens
        composable(AppRoutes.LISTA_PERSONAGENS) {
            TelaListaPersonagens(
                listaDePersonagens = DadosPersonagens.listaPersonagens,
                onPersonagemClick = { personagem ->
                    navController.navigate(AppRoutes.detalhesRoute(personagem.id))
                },
                // Passando navController para que a TopAppBar possa ser configurada aqui se desejado
                // ou deixar TelaListaPersonagens gerenciar sua própria TopAppBar (se necessário)
            )
        }

        // Tela de Detalhes do Personagem
        composable(
            route = AppRoutes.DETALHES_PERSONAGEM_ROUTE_TEMPLATE,
            arguments = listOf(navArgument("personagemId") { type = NavType.IntType })
        ) { backStackEntry ->
            val personagemId = backStackEntry.arguments?.getInt("personagemId")
            val personagem = DadosPersonagens.listaPersonagens.find { it.id == personagemId }

            if (personagem != null) {
                TelaDetalhesPersonagem(
                    personagem = personagem,
                    navController = navController // Passando o navController para o botão de voltar
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Personagem não encontrado!")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { navController.popBackStack() }) {
                        Text("Voltar para a Lista")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaListaPersonagens(
    modifier: Modifier = Modifier,
    listaDePersonagens: List<Personagem>,
    onPersonagemClick: (Personagem) -> Unit
    // navController: NavHostController? = null // Opcional, se quiser configurar TopAppBar aqui
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lista de Personagens") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding) // Aplica padding da Scaffold
                .padding(horizontal = 8.dp, vertical = 8.dp), // Padding adicional para os itens
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listaDePersonagens) { personagem ->
                ItemPersonagem(
                    personagem = personagem,
                    onClick = { onPersonagemClick(personagem) }
                )
            }
        }
    }
}

@Composable
fun ItemPersonagem(personagem: Personagem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = personagem.nome,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Espécie: ${personagem.especie}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaDetalhesPersonagem(
    personagem: Personagem,
    navController: NavHostController, // Recebe o NavController para o botão de voltar
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(personagem.nome) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) { // Ação de voltar
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Detalhes Completos", // Título mais genérico para a seção de detalhes
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            InfoPersonagem("Nome", personagem.nome)
            InfoPersonagem("Espécie", personagem.especie)
            InfoPersonagem("Raça", personagem.raca)
            InfoPersonagem("Classe", personagem.classe)
            InfoPersonagem("Nível", personagem.nivel.toString())

            // O botão de voltar manual pode ser redundante se a TopAppBar já tem um,
            // mas pode ser mantido se desejado.
            // Spacer(modifier = Modifier.height(24.dp))
            // Button(onClick = { navController.popBackStack() }) {
            //     Text("Voltar para a Lista")
            // }
        }
    }
}

@Composable
fun InfoPersonagem(label: String, valor: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.width(100.dp)
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

// --- Previews ---

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
fun PreviewAppNavigation() {
    AtividadePersonagensTheme {
        // Para prever a navegação completa, você precisaria de um NavController de preview
        // ou prever cada tela individualmente. Vamos prever a tela inicial.
        PersonagensApp() // Irá mostrar a startDestination (TelaListaPersonagens)
    }
}


@Preview(showBackground = true, widthDp = 320)
@Composable
fun PreviewTelaListaPersonagens() {
    AtividadePersonagensTheme {
        // Criando um NavController falso para a preview, já que a tela pode depender dele
        val navController = rememberNavController()
        TelaListaPersonagens(
            listaDePersonagens = DadosPersonagens.listaPersonagens,
            onPersonagemClick = {} // Não faz nada na preview
            // navController = navController // Se TelaListaPersonagens o usasse diretamente
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, widthDp = 320)
@Composable
fun PreviewTelaDetalhesPersonagem() {
    AtividadePersonagensTheme {
        val personagemExemplo = DadosPersonagens.listaPersonagens.first()
        // Criando um NavController falso para a preview
        val navController = rememberNavController()
        TelaDetalhesPersonagem(
            personagem = personagemExemplo,
            navController = navController
        )
    }
}
