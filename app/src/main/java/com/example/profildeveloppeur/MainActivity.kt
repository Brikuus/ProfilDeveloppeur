package com.example.profildeveloppeur

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

private val CouleursClaires = androidx.compose.material3.lightColorScheme()
private val CouleursSombres = androidx.compose.material3.darkColorScheme()

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Le ViewModel est conservé par l'Activity.
        val profileViewModel = ViewModelProvider(this)[ProfileViewModel::class.java]

        setContent {
            // L'état du thème est conservé pendant l'utilisation de l'application.
            var modeSombre by remember { mutableStateOf(false) }

            ProfilDeveloppeurTheme(modeSombre = modeSombre) {
                ProfileContainer(
                    viewModel = profileViewModel,
                    modeSombre = modeSombre,
                    onModeSombreChange = { modeSombre = it }
                )
            }
        }
    }
}

@Composable
fun ProfilDeveloppeurTheme(
    modeSombre: Boolean,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (modeSombre) CouleursSombres else CouleursClaires,
        content = content
    )
}

// Modèle d'un projet. Chaque projet possède un identifiant unique.
data class Projet(
    val id: Int,
    val nom: String,
    val description: String,
    val technologie: String
)

// État complet affiché par l'écran.
data class ProfileUiState(
    val projets: List<Projet> = emptyList(),
    val searchQuery: String = "",
    val showOnlyFavorites: Boolean = false,
    val favoriteProjectIds: Set<Int> = emptySet(),
    val visibleProjects: List<Projet> = emptyList()
)

// Le ViewModel contient les données et les actions de l'écran.
class ProfileViewModel : ViewModel() {

    private val listeProjets = listOf(
        Projet(
            id = 1,
            nom = "Application météo",
            description = "Une application Android pour consulter la météo.",
            technologie = "Kotlin"
        ),
        Projet(
            id = 2,
            nom = "Gestionnaire de tâches",
            description = "Une application simple pour organiser ses tâches.",
            technologie = "Jetpack Compose"
        )
    )

    private val _uiState = MutableStateFlow(
        ProfileUiState(
            projets = listeProjets,
            visibleProjects = listeProjets
        )
    )

    val uiState: StateFlow<ProfileUiState> = _uiState

    fun onSearchQueryChange(nouveauTexte: String) {
        _uiState.value = _uiState.value.copy(searchQuery = nouveauTexte)
        mettreAJourProjetsVisibles()
    }

    fun onToggleFavoriteFilter() {
        _uiState.value = _uiState.value.copy(
            showOnlyFavorites = !_uiState.value.showOnlyFavorites
        )
        mettreAJourProjetsVisibles()
    }

    fun onFavoriteClick(projectId: Int) {
        val favoris = _uiState.value.favoriteProjectIds.toMutableSet()

        if (favoris.contains(projectId)) {
            favoris.remove(projectId)
        } else {
            favoris.add(projectId)
        }

        _uiState.value = _uiState.value.copy(favoriteProjectIds = favoris)
        mettreAJourProjetsVisibles()
    }

    private fun mettreAJourProjetsVisibles() {
        val etatActuel = _uiState.value
        val recherche = etatActuel.searchQuery.trim()

        val projetsFiltres = etatActuel.projets.filter { projet ->
            val correspondRecherche =
                projet.nom.contains(recherche, ignoreCase = true) ||
                        projet.description.contains(recherche, ignoreCase = true) ||
                        projet.technologie.contains(recherche, ignoreCase = true)

            val correspondFavoris =
                !etatActuel.showOnlyFavorites ||
                        etatActuel.favoriteProjectIds.contains(projet.id)

            correspondRecherche && correspondFavoris
        }

        _uiState.value = etatActuel.copy(visibleProjects = projetsFiltres)
    }
}

// Container : récupère l'état du ViewModel et le transmet à l'écran.
@Composable
fun ProfileContainer(
    viewModel: ProfileViewModel,
    modeSombre: Boolean,
    onModeSombreChange: (Boolean) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    ProfileScreen(
        uiState = uiState,
        modeSombre = modeSombre,
        onModeSombreChange = onModeSombreChange,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onToggleFavoriteFilter = viewModel::onToggleFavoriteFilter,
        onFavoriteClick = viewModel::onFavoriteClick
    )
}

// Écran stateless : il reçoit les valeurs et les actions par paramètres.
@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onSearchQueryChange: (String) -> Unit,
    onToggleFavoriteFilter: () -> Unit,
    onFavoriteClick: (Int) -> Unit,
    modeSombre: Boolean,
    onModeSombreChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val competences = listOf(
        "Kotlin",
        "Jetpack Compose",
        "Android Studio",
        "Git"
    )

    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (modeSombre) "Mode sombre" else "Mode clair",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Switch(
                            checked = modeSombre,
                            onCheckedChange = onModeSombreChange
                        )
                    }
                }

                item {
                    Text(
                        text = "Mon profil",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }

                item {
                    ProfilHeader()
                }

                item {
                    SectionCard(titre = "À propos") {
                        Text(
                            text = "Étudiant en informatique, passionné par le développement " +
                                    "d'applications mobiles avec Kotlin et Jetpack Compose.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                item {
                    Column {
                        Text(
                            text = "Mes compétences",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(competences) { competence ->
                                SkillCard(competence = competence)
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Mes projets",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                item {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Rechercher un projet") },
                        placeholder = { Text("Nom ou technologie") },
                        singleLine = true
                    )
                }

                item {
                    Button(
                        onClick = onToggleFavoriteFilter,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (uiState.showOnlyFavorites) {
                                "Afficher tous les projets"
                            } else {
                                "Afficher uniquement les favoris"
                            }
                        )
                    }
                }

                item {
                    Text(
                        text = "${uiState.visibleProjects.size} projet(s) affiché(s)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (uiState.visibleProjects.isEmpty()) {
                    item {
                        Text(
                            text = "Aucun projet ne correspond à votre recherche.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    items(
                        items = uiState.visibleProjects,
                        key = { projet -> projet.id }
                    ) { projet ->
                        ProjectCard(
                            projet = projet,
                            isFavorite = uiState.favoriteProjectIds.contains(projet.id),
                            onFavoriteClick = { onFavoriteClick(projet.id) }
                        )
                    }
                }

                item {
                    ContactSection()
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun ProfilHeader(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(104.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "HM",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            Surface(
                modifier = Modifier.size(30.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "✓",
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Henri Martin",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "Développeur Android Junior",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Disponible pour un stage",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun SectionCard(
    titre: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = titre,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
fun SkillCard(competence: String) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Text(
            text = competence,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Composable
private fun ProjectCard(
    projet: Projet,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Default.Work,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.size(8.dp))

                Text(
                    text = projet.nom,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )

                Button(onClick = onFavoriteClick) {
                    Text(text = if (isFavorite) "★ Favori" else "☆ Ajouter")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = projet.description,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Technologie : ${projet.technologie}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Petit état local : afficher ou masquer les informations de contact.
@Composable
fun ContactSection() {
    var afficherContact by remember { mutableStateOf(false) }

    SectionCard(titre = "Contact") {
        Button(
            onClick = { afficherContact = !afficherContact },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (afficherContact) {
                    "Masquer les informations de contact"
                } else {
                    "Afficher les informations de contact"
                }
            )
        }

        if (afficherContact) {
            OutlinedTextField(
                value = "henri.martin@email.com",
                onValueChange = {},
                readOnly = true,
                label = { Text("Adresse e-mail") },
                leadingIcon = {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "E-mail"
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Disponible pour un stage")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfilDevPreviewClair() {
    val projets = listOf(
        Projet(1, "Application météo", "Une application Android pour consulter la météo.", "Kotlin"),
        Projet(2, "Gestionnaire de tâches", "Une application simple pour organiser ses tâches.", "Jetpack Compose")
    )

    ProfilDeveloppeurTheme(modeSombre = false) {
        ProfileScreen(
            uiState = ProfileUiState(
                projets = projets,
                visibleProjects = projets
            ),
            onSearchQueryChange = {},
            onToggleFavoriteFilter = {},
            onFavoriteClick = {},
            modeSombre = false,
            onModeSombreChange = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfilDevPreviewSombre() {
    val projets = listOf(
        Projet(1, "Application météo", "Une application Android pour consulter la météo.", "Kotlin"),
        Projet(2, "Gestionnaire de tâches", "Une application simple pour organiser ses tâches.", "Jetpack Compose")
    )

    ProfilDeveloppeurTheme(modeSombre = true) {
        ProfileScreen(
            uiState = ProfileUiState(
                projets = projets,
                searchQuery = "Kotlin",
                showOnlyFavorites = true,
                favoriteProjectIds = setOf(1),
                visibleProjects = listOf(projets[0])
            ),
            onSearchQueryChange = {},
            onToggleFavoriteFilter = {},
            onFavoriteClick = {},
            modeSombre = true,
            onModeSombreChange = {}
        )
    }
}

