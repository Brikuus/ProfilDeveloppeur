
package com.example.profildeveloppeur

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

// Variable à modifier manuellement pour choisir le thème.
// true = thème sombre activé
// false = thème clair activé
private const val MODE_SOMBRE_ACTIVE = false

private val CouleursClaires = lightColorScheme()
private val CouleursSombres = darkColorScheme()

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ProfilDeveloppeurTheme(
                modeSombre = MODE_SOMBRE_ACTIVE
            ) {
                ProfilDevScreen(
                    modeSombre = MODE_SOMBRE_ACTIVE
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

private data class Projet(
    val nom: String,
    val description: String,
    val technologie: String
)

@Composable
fun ProfilDevScreen(
    modeSombre: Boolean,
    modifier: Modifier = Modifier
) {
    val competences = listOf(
        "Kotlin",
        "Jetpack Compose",
        "Android Studio",
        "Git"
    )

    val projets = listOf(
        Projet(
            nom = "Application météo",
            description = "Une application Android pour consulter la météo.",
            technologie = "Kotlin"
        ),
        Projet(
            nom = "Gestionnaire de tâches",
            description = "Une application simple pour organiser ses tâches.",
            technologie = "Jetpack Compose"
        )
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
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Mon profil",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Sombre",
                                style = MaterialTheme.typography.bodySmall
                            )

                            // Switch visuel uniquement : il ne modifie pas le thème.
                            Switch(
                                checked = modeSombre,
                                onCheckedChange = {}
                            )
                        }
                    }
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

                items(projets) { projet ->
                    ProjectCard(projet = projet)
                }

                item {
                    ContactSection()
                }

                item {
                    Button(
                        onClick = {
                            // Action volontairement vide : elle n'est pas demandée dans le devoir.
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp)
                    ) {
                        Text(text = "Me contacter")
                    }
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
            // Avatar avec les initiales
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

            // Petit badge en bas à droite
            Surface(
                modifier = Modifier.size(30.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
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
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 8.dp
            ),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Composable
private fun ProjectCard(projet: Projet) {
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
                    style = MaterialTheme.typography.titleSmall
                )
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

@Composable
fun ContactSection() {
    SectionCard(titre = "Contact") {
        OutlinedTextField(
            value = "henri.martin@email.com",
            onValueChange = {},
            readOnly = true,
            label = {
                Text(text = "Adresse e-mail")
            },
            leadingIcon = {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = "E-mail"
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfilDevPreviewClair() {
    ProfilDeveloppeurTheme(modeSombre = false) {
        ProfilDevScreen(modeSombre = false)
    }
}

@Preview(showBackground = true)
@Composable
fun ProfilDevPreviewSombre() {
    ProfilDeveloppeurTheme(modeSombre = true) {
        ProfilDevScreen(modeSombre = true)
    }
}
