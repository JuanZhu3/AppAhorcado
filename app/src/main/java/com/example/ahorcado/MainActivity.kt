package com.example.ahorcado

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ahorcado.ui.theme.AhorcadoTheme

private val BgColor      = Color(0xFFF5F0E8)
private val PrimaryText  = Color(0xFF1A1A2E)
private val AccentGreen  = Color(0xFF2D6A4F)
private val AccentRed    = Color(0xFFC1121F)
private val BtnDefault   = Color(0xFF1A1A2E)
private val BtnCorrect   = Color(0xFF2D6A4F)
private val BtnWrong     = Color(0xFFC1121F)
private val BtnTextColor = Color(0xFFF5F0E8)
private val GallowsColor = Color(0xFF1A1A2E)

private val MAX_ERRORS = 6
private val ALPHABET   = ('A'..'Z').toList() + listOf('Ñ')

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AhorcadoTheme {
                HangmanApp()
            }
        }
    }
}

@Composable
fun HangmanApp() {
    var screen by remember { mutableStateOf("setup") }   // "setup" | "game"
    var secretWord by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color    = BgColor
    ) {
        when (screen) {
            "setup" -> SetupScreen(
                onStartGame = { word ->
                    secretWord = word.uppercase()
                    screen = "game"
                }
            )
            "game"  -> GameScreen(
                secretWord  = secretWord,
                onPlayAgain = {
                    secretWord = ""
                    screen = "setup"
                }
            )
        }
    }
}

@Composable
fun SetupScreen(onStartGame: (String) -> Unit) {
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    fun validate() {
        when {
            input.isBlank()            -> error = "La palabra no puede estar vacía"
            !input.all { it.isLetter() } -> error = "Solo se permiten letras"
            else -> {
                error = null
                onStartGame(input)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text       = "El Ahorcado",
            fontSize   = 38.sp,
            fontWeight = FontWeight.Bold,
            color      = PrimaryText
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text     = "Ingresa la palabra secreta",
            fontSize = 16.sp,
            color    = Color(0xFF6B6B80)
        )

        Spacer(Modifier.height(32.dp))

        OutlinedTextField(
            value         = input,
            onValueChange = { input = it; error = null },
            label         = { Text("Palabra secreta") },
            isError       = error != null,
            supportingText = error?.let { msg -> { Text(msg, color = AccentRed) } },
            visualTransformation = PasswordVisualTransformation(),
            singleLine    = true,
            keyboardOptions = KeyboardOptions(
                keyboardType   = KeyboardType.Text,
                capitalization = KeyboardCapitalization.Characters,
                imeAction      = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { validate() }),
            modifier      = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick  = { validate() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors   = ButtonDefaults.buttonColors(containerColor = AccentGreen)
        ) {
            Text("Iniciar Juego", fontSize = 18.sp)
        }
    }
}

@Composable
fun GameScreen(secretWord: String, onPlayAgain: () -> Unit) {
    // State
    val guessedLetters = remember { mutableStateListOf<Char>() }
    var errorCount     by remember { mutableIntStateOf(0) }

    // Derived
    val allRevealed = secretWord.all { it in guessedLetters }
    val lost        = errorCount >= MAX_ERRORS
    val gameOver    = allRevealed || lost

    fun onLetterPressed(letter: Char) {
        if (letter in guessedLetters || gameOver) return
        guessedLetters.add(letter)
        if (!secretWord.contains(letter)) errorCount++
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) {
            drawGallows(errorCount)
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text     = "Errores: $errorCount / $MAX_ERRORS",
            fontSize = 14.sp,
            color    = Color(0xFF6B6B80),
            modifier = Modifier.align(Alignment.End)
        )

        Spacer(Modifier.height(8.dp))

        val displayWord = if (lost) {
            secretWord.toList().joinToString("  ")
        } else {
            secretWord.map { if (it in guessedLetters) it else '_' }.joinToString("  ")
        }

        Surface(
            color    = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text       = displayWord,
                fontSize   = 28.sp,
                fontWeight = FontWeight.Bold,
                color      = PrimaryText,
                textAlign  = TextAlign.Center,
                letterSpacing = 2.sp,
                modifier   = Modifier.padding(12.dp)
            )
        }

        Spacer(Modifier.height(12.dp))

        if (gameOver) {
            if (allRevealed) {
                Text(
                    text       = "🎉 ¡Ganaste!",
                    fontSize   = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color      = AccentGreen,
                    textAlign  = TextAlign.Center
                )
            } else {
                Text(
                    text       = "💀 ¡Perdiste!\nLa palabra era: $secretWord",
                    fontSize   = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color      = AccentRed,
                    textAlign  = TextAlign.Center
                )
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick  = onPlayAgain,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = AccentGreen)
            ) {
                Text("Jugar de Nuevo", fontSize = 16.sp)
            }

            Spacer(Modifier.height(12.dp))
        }

        HorizontalDivider(color = Color(0xFFD0C8B8))
        Spacer(Modifier.height(8.dp))

        LetterGrid(
            guessedLetters = guessedLetters,
            secretWord     = secretWord,
            gameOver       = gameOver,
            onLetterClick  = ::onLetterPressed
        )
    }
}

@Composable
fun LetterGrid(
    guessedLetters : List<Char>,
    secretWord     : String,
    gameOver       : Boolean,
    onLetterClick  : (Char) -> Unit
) {
    val rows = ALPHABET.chunked(7)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (row in rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                for (letter in row) {
                    val guessed = letter in guessedLetters
                    val correct = guessed && secretWord.contains(letter)
                    val wrong   = guessed && !secretWord.contains(letter)

                    val bgColor = when {
                        correct -> BtnCorrect
                        wrong   -> BtnWrong
                        else    -> BtnDefault
                    }

                    Button(
                        onClick  = { onLetterClick(letter) },
                        enabled  = !guessed && !gameOver,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor         = bgColor,
                            disabledContainerColor = bgColor.copy(alpha = 0.85f)
                        )
                    ) {
                        Text(
                            text     = letter.toString(),
                            fontSize = 13.sp,
                            color    = BtnTextColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                repeat(7 - row.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

fun DrawScope.drawGallows(errors: Int) {
    val w     = size.width
    val h     = size.height
    val scale = minOf(w, h) / 300f
    val sw    = 8f * scale   // stroke width

    val stroke = Stroke(width = sw, cap = StrokeCap.Round)

    drawLine(GallowsColor,
        start = Offset(20f * scale, h - 20f * scale),
        end   = Offset(180f * scale, h - 20f * scale),
        strokeWidth = sw, cap = StrokeCap.Round)
    drawLine(GallowsColor,
        start = Offset(60f * scale, h - 20f * scale),
        end   = Offset(60f * scale, 20f * scale),
        strokeWidth = sw, cap = StrokeCap.Round)
    drawLine(GallowsColor,
        start = Offset(60f * scale, 20f * scale),
        end   = Offset(160f * scale, 20f * scale),
        strokeWidth = sw, cap = StrokeCap.Round)
    drawLine(GallowsColor,
        start = Offset(160f * scale, 20f * scale),
        end   = Offset(160f * scale, 55f * scale),
        strokeWidth = sw, cap = StrokeCap.Round)

    if (errors < 1) return

    val headCx = 160f * scale
    val headCy = 75f * scale
    val headR  = 20f * scale
    drawOval(
        color   = GallowsColor,
        topLeft = Offset(headCx - headR, headCy - headR),
        size    = Size(headR * 2, headR * 2),
        style   = stroke
    )

    if (errors < 2) return

    val bodyTopY = headCy + headR
    val bodyBotY = bodyTopY + 60f * scale
    drawLine(GallowsColor,
        start = Offset(headCx, bodyTopY),
        end   = Offset(headCx, bodyBotY),
        strokeWidth = sw, cap = StrokeCap.Round)

    if (errors < 3) return

    val shoulderY = bodyTopY + 20f * scale
    drawLine(GallowsColor,
        start = Offset(headCx, shoulderY),
        end   = Offset(headCx - 35f * scale, shoulderY + 30f * scale),
        strokeWidth = sw, cap = StrokeCap.Round)

    if (errors < 4) return

    drawLine(GallowsColor,
        start = Offset(headCx, shoulderY),
        end   = Offset(headCx + 35f * scale, shoulderY + 30f * scale),
        strokeWidth = sw, cap = StrokeCap.Round)

    if (errors < 5) return

    val hipY = bodyBotY
    drawLine(GallowsColor,
        start = Offset(headCx, hipY),
        end   = Offset(headCx - 35f * scale, hipY + 45f * scale),
        strokeWidth = sw, cap = StrokeCap.Round)

    if (errors < 6) return

    drawLine(GallowsColor,
        start = Offset(headCx, hipY),
        end   = Offset(headCx + 35f * scale, hipY + 45f * scale),
        strokeWidth = sw, cap = StrokeCap.Round)
}