package it.ludology.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val Ink = Color(0xFF202044)
private val Purple = Color(0xFF7657F6)
private val Mint = Color(0xFFBDF5D5)
private val Orange = Color(0xFFFFB45C)
private val Sky = Color(0xFFB9E6FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LudologyApp() }
    }
}

data class Game(val name: String, val detail: String, val emoji: String, val color: Color)

@Composable
fun LudologyApp() {
    var page by remember { mutableStateOf("home") }
    var selectedGame by remember { mutableStateOf("Autobus colorati") }
    var coins by remember { mutableIntStateOf(120) }
    var lives by remember { mutableIntStateOf(3) }
    val games = listOf(
        Game("Autobus colorati", "Libera gli autobus e raccogli i passeggeri", "🚌", Orange),
        Game("Porte colorate", "Porta ogni blocco all'uscita giusta", "🟦", Sky),
        Game("Sudoku", "Completa la griglia senza ripetizioni", "🔢", Mint),
        Game("Mini cruciverba", "Indovina le parole", "✏️", Color(0xFFFFD5E4)),
        Game("Sfida matematica", "Trova il numero mancante", "➗", Color(0xFFE0D5FF))
    )
    MaterialTheme(colorScheme = lightColorScheme(primary = Purple, background = Color(0xFFF7F6FC))) {
        Scaffold(
            containerColor = Color(0xFFF7F6FC),
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf("home" to "Giochi", "rewards" to "Premi", "wallet" to "Portafoglio", "profile" to "Profilo").forEach { (key, label) ->
                        NavigationBarItem(
                            selected = page == key,
                            onClick = { page = key },
                            icon = { Icon(when(key) { "home" -> Icons.Default.SportsEsports; "rewards" -> Icons.Default.CardGiftcard; "wallet" -> Icons.Default.AccountBalanceWallet; else -> Icons.Default.Person }, null) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp).verticalScroll(rememberScrollState())) {
                when (page) {
                    "home" -> HomeScreen(games, coins, onPlay = { selectedGame = it; page = "game" }, onRewards = { page = "rewards" })
                    "game" -> GameScreen(selectedGame, coins, lives,
                        onBack = { page = "home" },
                        onWin = { coins += 5; lives = 3 },
                        onLose = { lives = 0 },
                        onContinue = { coins = (coins - 20).coerceAtLeast(0); lives = 1 })
                    "rewards" -> RewardsScreen(coins, onWatch = { coins += 10 })
                    "wallet" -> WalletScreen(coins)
                    else -> ProfileScreen()
                }
            }
        }
    }
}

@Composable
fun HomeScreen(games: List<Game>, coins: Int, onPlay: (String) -> Unit, onRewards: () -> Unit) {
    Spacer(Modifier.height(18.dp))
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Column {
            Text("Ciao, giocatore! 👋", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
            Text("Oggi è una buona giornata per giocare", color = Color.Gray, fontSize = 12.sp)
        }
        Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
            Text("🪙 $coins", Modifier.padding(horizontal = 12.dp, vertical = 9.dp), color = Ink, fontWeight = FontWeight.Bold)
        }
    }
    Spacer(Modifier.height(18.dp))
    Surface(color = Purple, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().clickable { onRewards() }) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Bonus video", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                Text("Guarda un video dimostrativo e ricevi +10 monete", color = Color.White.copy(alpha=.9f), fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Text("SCOPRI I PREMI  →", color = Mint, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
            Text("🎁", fontSize = 42.sp)
        }
    }
    Spacer(Modifier.height(20.dp))
    Text("Scegli il tuo gioco", fontSize = 19.sp, color = Ink, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(10.dp))
    // Elenco verticale semplice: evita misurazioni complesse della griglia
    // e si adatta meglio agli schermi e alle personalizzazioni ColorOS.
    games.forEach { game ->
        Surface(
            color = game.color,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).clickable { onPlay(game.name) }
        ) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(game.emoji, fontSize = 34.sp, modifier = Modifier.padding(end = 14.dp))
                Column(Modifier.weight(1f)) {
                    Text(game.name, color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text(game.detail, color = Ink.copy(alpha=.7f), fontSize = 12.sp, lineHeight = 16.sp)
                }
                Icon(Icons.Default.ChevronRight, contentDescription = "Apri gioco", tint = Ink)
            }
        }
    }
}

@Composable
fun GameScreen(name: String, coins: Int, lives: Int, onBack: () -> Unit, onWin: () -> Unit, onLose: () -> Unit, onContinue: () -> Unit) {
    var solved by remember(name) { mutableStateOf(false) }
    var answer by remember(name) { mutableStateOf("") }
    var attempts by remember(name) { mutableIntStateOf(0) }
    var sudoku by remember(name) { mutableStateOf(List(9) { if (it in listOf(0,4,8)) (it+1).toString() else "" }) }
    var busStep by remember(name) { mutableIntStateOf(0) }
    Spacer(Modifier.height(14.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Indietro") }
        Text(name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
    }
    Text("Vite: ❤️ $lives     •     Monete: 🪙 $coins", color = Color.Gray)
    Spacer(Modifier.height(20.dp))
    when (name) {
        "Porte colorate" -> {
            DoorsGameScreen(
                onWin = {
                    solved = true
                    onWin()
                }
            )
        }
        "Sfida matematica" -> {
            Text("Completa il calcolo", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(24.dp))
            Text("  18 + 7 = ?", fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = Purple)
            OutlinedTextField(answer, { answer = it.filter(Char::isDigit).take(3) }, label = { Text("La tua risposta") })
            Button(onClick = { if (answer == "25") { solved = true; onWin() } else attempts++ }) { Text("Verifica") }
        }
        "Sudoku" -> {
            Text("Mini Sudoku dimostrativo 3×3", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("Completa le caselle vuote con 1, 2 o 3.", color = Color.Gray)
            Spacer(Modifier.height(14.dp))
            Column {
                for (r in 0..2) Row {
                    for (c in 0..2) {
                        val i = r*3+c
                        Surface(color = Color.White, shape = RoundedCornerShape(8.dp), modifier = Modifier.padding(3.dp).size(66.dp).clickable { sudoku = sudoku.toMutableList().also { it[i] = ((it[i].toIntOrNull() ?: 0)%3+1).toString() } }) {
                            Box(contentAlignment = Alignment.Center) { Text(sudoku[i].ifEmpty { "＋" }, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Purple) }
                        }
                    }
                }
            }
            Button(onClick = { if (sudoku == listOf("1","2","3","2","3","1","3","1","2")) { solved=true; onWin() } else attempts++ }) { Text("Controlla griglia") }
        }
        "Autobus colorati" -> {
            Text("Libera la fermata!", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("Tocca gli autobus nell'ordine che permette ai passeggeri di salire.", color = Color.Gray)
            Spacer(Modifier.height(28.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf("🚌","🚌","🚌").forEachIndexed { index, bus ->
                    Surface(color = listOf(Orange, Sky, Mint)[index], shape = RoundedCornerShape(18.dp), modifier = Modifier.size(82.dp).clickable { if (index == busStep) { busStep++; if (busStep == 3) { solved=true; onWin() } } else attempts++ }) {
                        Box(contentAlignment = Alignment.Center) { Text(if(index < busStep) "✓" else bus, fontSize = 32.sp) }
                    }
                }
            }
            Text("Autobus liberati: $busStep / 3", color = Ink, modifier = Modifier.padding(top=16.dp))
        }
        else -> {
            Text(if (name == "Porte colorate") "Abbina ogni blocco alla porta dello stesso colore" else "Mini cruciverba: completa la parola", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(18.dp))
            Text(if (name == "Porte colorate") "🔴   🟡   🔵     →     🚪🔴  🚪🟡  🚪🔵" else "Indizio: mezzo di trasporto con quattro ruote", color = Purple, fontSize = 18.sp)
            OutlinedTextField(answer, { answer = it }, label = { Text(if (name == "Porte colorate") "Scrivi ROSSO" else "Scrivi AUTO") })
            Button(onClick = { val ok = if(name=="Porte colorate") answer.equals("rosso",true) else answer.equals("auto",true); if(ok){solved=true;onWin()}else attempts++ }) { Text("Verifica") }
        }
    }
    Spacer(Modifier.height(16.dp))
    if (solved) {
        Surface(color = Mint, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Text("🎉 Complimenti! Hai completato la sfida: +5 monete demo.", Modifier.padding(16.dp), color = Ink, fontWeight = FontWeight.Bold)
        }
    } else if (attempts >= 3 || lives == 0) {
        Surface(color = Color(0xFFFFE0E0), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text("Partita terminata", fontWeight = FontWeight.Bold, color = Ink)
                Text("Nel prodotto finale potrai guardare un video premiato per continuare.")
                Button(onClick = onContinue, enabled = coins >= 20) { Text("Usa 20 monete demo e continua") }
            }
        }
    } else {
        Text("Errori: $attempts / 3", color = Color.Gray)
    }
}

@Composable
fun RewardsScreen(coins: Int, onWatch: () -> Unit) {
    Spacer(Modifier.height(22.dp))
    Text("Centro premi 🎁", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
    Text("I video pubblicitari saranno collegati in fase di integrazione.", color = Color.Gray)
    Spacer(Modifier.height(20.dp))
    Surface(color = Color.White, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Text("Video premiato", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("Esempio prototipo: +10 monete dopo la simulazione.", color = Color.Gray)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onWatch, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.PlayArrow, null); Text(" Simula video e ricevi 10 monete") }
            Text("Saldo attuale: $coins monete", color = Purple, fontWeight = FontWeight.Bold)
        }
    }
    Spacer(Modifier.height(14.dp))
    Text("Le monete di questa versione sono dimostrative e non convertibili in denaro.", fontSize = 12.sp, color = Color.Gray)
}

@Composable
fun WalletScreen(coins: Int) {
    Spacer(Modifier.height(24.dp))
    Text("Il mio portafoglio", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
    Spacer(Modifier.height(16.dp))
    Surface(color = Purple, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(22.dp)) {
            Text("Saldo demo", color = Color.White.copy(alpha=.85f))
            Text("🪙 $coins", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
            Text("Nessun prelievo disponibile nel prototipo", color = Color.White, fontSize = 12.sp)
        }
    }
    Spacer(Modifier.height(14.dp))
    Text("Per attivare premi in denaro serviranno un backend verificato, regole antifrode, soglie e condizioni di pagamento, oltre alla verifica legale e delle policy pubblicitarie.", color = Color.Gray)
}

@Composable
fun ProfileScreen() {
    Spacer(Modifier.height(24.dp))
    Text("Profilo giocatore", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
    Spacer(Modifier.height(18.dp))
    Surface(color = Color.White, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Text("👤  Giocatore demo", fontWeight = FontWeight.Bold, color = Ink)
            Text("Livello 1 • Esploratore", color = Color.Gray)
            Divider(Modifier.padding(vertical=12.dp))
            Text("Partite giocate: demo")
            Text("Classifica: in arrivo")
            Text("Impostazioni e assistenza: in arrivo")
        }
    }
}


@Composable
fun DoorsGameScreen(onWin: () -> Unit) {
    val colors = listOf(
        Color(0xFFE84C4F),
        Color(0xFFFFC247),
        Color(0xFF438BE8),
        Color(0xFF42B883),
        Color(0xFF9B62DB)
    )

    val names = listOf("ROSSO", "GIALLO", "BLU", "VERDE", "VIOLA")

    var level by remember { mutableIntStateOf(1) }
    var selected by remember { mutableIntStateOf(-1) }
    var errors by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    val levelColors = when (level) {
        1 -> listOf(2, 0, 1)
        2 -> listOf(3, 1, 0, 2)
        else -> listOf(4, 2, 0, 3, 1)
    }

    var remaining by remember(level) {
        mutableStateOf(levelColors)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "🚪 Porte colorate",
            fontSize = 25.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Ink
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Livello $level di 3",
            color = Purple,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Blocchi rimasti: ${remaining.size}",
            color = Ink
        )

        Spacer(Modifier.height(20.dp))

        Text(
            "1. Scegli un blocco",
            fontWeight = FontWeight.Bold,
            color = Ink
        )

        Spacer(Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            remaining.forEach { colorIndex ->
                Surface(
                    color = if (selected == colorIndex)
                        Purple else colors[colorIndex],
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .padding(4.dp)
                        .size(55.dp)
                        .clickable {
                            selected = colorIndex
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            "■",
                            fontSize = 27.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "2. Scegli la porta giusta",
            fontWeight = FontWeight.Bold,
            color = Ink
        )

        Spacer(Modifier.height(10.dp))

        colors.forEachIndexed { index, color ->
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable {
                        if (selected != -1 &&
                            remaining.contains(selected) &&
                            selected == index
                        ) {
                            remaining = remaining - selected
                            selected = -1

                            if (remaining.isEmpty()) {
                                if (level < 3) {
                                    level++
                                } else {
                                    finished = true
                                    onWin()
                                }
                            }
                        } else if (selected != -1) {
                            errors++
                            selected = -1
                        }
                    }
            ) {
                Row(
                    modifier = Modifier.padding(13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🚪", fontSize = 27.sp)
                    Spacer(Modifier.width(14.dp))
                    Box(
                        modifier = Modifier
                            .size(23.dp)
                            .background(color, CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        names[index],
                        color = Ink,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            "Errori: $errors",
            color = if (errors >= 3)
                Color.Red else Color.Gray
        )

        if (finished) {
            Text(
                "🏆 HAI VINTO! +5 MONETE",
                color = Purple,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
        } else {
            Text(
                "Abbina tutti i blocchi alle porte!",
                color = Color.Gray
            )
        }
    }
}

