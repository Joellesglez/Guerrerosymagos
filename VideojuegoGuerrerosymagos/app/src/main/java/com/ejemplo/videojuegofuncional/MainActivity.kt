
package com.ejemplo.videojuegofuncional

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BatallaJuego()
        }
    }
}

data class Personaje(
    val nombre: String,
    var vida: Int,
    val habilidades: Map<String, () -> String>
)

@Composable
fun BatallaJuego() {
    var logBatalla by remember { mutableStateOf("") }
    var turnoJugador by remember { mutableStateOf(true) }
    var mensajeFinal by remember { mutableStateOf("") }

    val guerrero = remember {
        Personaje(
            nombre = "Guerrero",
            vida = 100,
            habilidades = mapOf(
                "Ataque" to { "¡Ataque!" },
                "Defensa" to { "¡Escudo!" }
            )
        )
    }

    val mago = remember {
        Personaje(
            nombre = "Mago",
            vida = 80,
            habilidades = mapOf(
                "Curar" to { "¡Recupera 20 ps de vida!" },
                "Ataque" to { "¡Bola de fuego!" }
            )
        )
    }

    val enemigo = if (turnoJugador) mago else guerrero
    val jugador = if (turnoJugador) guerrero else mago

    fun usarHabilidad(atacante: Personaje, defensor: Personaje, habilidad: String) {
        logBatalla += "${atacante.nombre} usa $habilidad...\n"
        val resultado = atacante.habilidades[habilidad]?.invoke() ?: ""
        logBatalla += "$resultado\n"

        when (habilidad) {
            "Ataque" -> {
                val daño = Random.nextInt(10, 25)
                defensor.vida -= daño
                logBatalla += "${defensor.nombre} recibe $daño de daño. Vida restante: ${defensor.vida}\n"
            }
            "Curar" -> {
                atacante.vida += 20
                if (atacante.vida > 100) atacante.vida = 100
                logBatalla += "${atacante.nombre} recupera 20 de vida. Vida actual: ${atacante.vida}\n"
            }
            "Defensa" -> {
                logBatalla += "${atacante.nombre} se prepara para reducir el daño del próximo ataque.\n"
            }
        }

        if (defensor.vida <= 0) {
            mensajeFinal = "${defensor.nombre} ha sido derrotado. ¡${atacante.nombre} gana!"
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Batalla por Turnos", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(16.dp))

        Text("Guerrero: ${guerrero.vida} HP")
        Text("Mago: ${mago.vida} HP")
        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                if (turnoJugador) {
                    usarHabilidad(guerrero, mago, "Ataque")
                } else {
                    usarHabilidad(mago, guerrero, "Ataque")
                }
                turnoJugador = !turnoJugador
            }) {
                Text("Atacar")
            }
            Button(onClick = {
                if (turnoJugador) {
                    usarHabilidad(guerrero, guerrero, "Defensa")
                } else {
                    usarHabilidad(mago, mago, "Defensa")
                }
                turnoJugador = !turnoJugador
            }) {
                Text("Defender")
            }
            Button(onClick = {
                if (turnoJugador) {
                    usarHabilidad(mago, mago, "Curar")
                } else {
                    usarHabilidad(guerrero, guerrero, "Curar")
                }
                turnoJugador = !turnoJugador
            }) {
                Text("Curar")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Registro de la batalla:\n$logBatalla")
        if (mensajeFinal.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(mensajeFinal, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
