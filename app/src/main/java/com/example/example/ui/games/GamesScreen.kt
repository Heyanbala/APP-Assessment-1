package com.example.example.ui.games

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.random.Random

private enum class GameScreen {
    MENU,
    GUESS_NUMBER,
    DICE_GAME
}

@Composable
fun GamesScreen(
    onBackHomeClick: () -> Unit
) {
    var currentGame by rememberSaveable {
        mutableStateOf(GameScreen.MENU)
    }

    when (currentGame) {
        GameScreen.MENU -> {
            GamesMenuScreen(
                onGuessNumberClick = {
                    currentGame = GameScreen.GUESS_NUMBER
                },
                onDiceGameClick = {
                    currentGame = GameScreen.DICE_GAME
                },
                onBackHomeClick = onBackHomeClick
            )
        }

        GameScreen.GUESS_NUMBER -> {
            GuessWhatScreen(
                onBackToGamesClick = {
                    currentGame = GameScreen.MENU
                }
            )
        }

        GameScreen.DICE_GAME -> {
            DiceGameScreen(
                onBackToGamesClick = {
                    currentGame = GameScreen.MENU
                }
            )
        }
    }
}

@Composable
fun GamesMenuScreen(
    onGuessNumberClick: () -> Unit,
    onDiceGameClick: () -> Unit,
    onBackHomeClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BackTextButton(
            text = "Back",
            onClick = onBackHomeClick
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Games",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onGuessNumberClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Guess Number Game")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onDiceGameClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Two Player Dice Game")
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
fun GuessWhatScreen(
    onBackToGamesClick: () -> Unit
) {
    var playerPick by rememberSaveable {
        mutableStateOf("")
    }

    var outputText by rememberSaveable {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BackTextButton(
            text = "Back",
            onClick = onBackToGamesClick
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Guess the Number",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = playerPick,
            onValueChange = {
                playerPick = it
            },
            label = {
                Text("Enter number 1 to 10")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val play = playerPick.toIntOrNull()

                if (play == null || play !in 1..10) {
                    outputText = "Enter a valid number from 1 to 10"
                } else {
                    val randomNum = Random.nextInt(1, 11)

                    outputText = if (play == randomNum) {
                        "You win! Number was $randomNum"
                    } else {
                        "You lose. Number was $randomNum"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Check")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = outputText,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
fun DiceGameScreen(
    onBackToGamesClick: () -> Unit
) {
    var player1 by remember {
        mutableIntStateOf(0)
    }

    var player2 by remember {
        mutableIntStateOf(0)
    }

    var resultText by remember {
        mutableStateOf("Press Roll to Start")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BackTextButton(
            text = "Back",
            onClick = onBackToGamesClick
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Two Player Dice Game",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Player 1: $player1",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Player 2: $player2",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                player1 = (1..6).random()
                player2 = (1..6).random()

                resultText = when {
                    player1 > player2 -> "Player 1 Wins!"
                    player2 > player1 -> "Player 2 Wins!"
                    else -> "It's a Draw! Roll Again!"
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(text = "Roll Dice")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = resultText,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun BackTextButton(
    text: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        TextButton(
            onClick = onClick
        ) {
            Text(
                text = "<- $text",
                fontWeight = FontWeight.Bold
            )
        }
    }
}
