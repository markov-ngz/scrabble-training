package scrabble.feature.training.ui.component

import android.view.LayoutInflater
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import ngz.markov.scrabbletraining.R
import scrabble.ui.theme.ScrabbleSpacing

/** Layout resource of a letter tile for a single letter. */
private fun letterTileLayout(letter: String): Int =
    when (letter.uppercase()) {
        "A" -> R.layout.tile_a
        "B" -> R.layout.tile_b
        "C" -> R.layout.tile_c
        "D" -> R.layout.tile_d
        "E" -> R.layout.tile_e
        "F" -> R.layout.tile_f
        "G" -> R.layout.tile_g
        "H" -> R.layout.tile_h
        "I" -> R.layout.tile_i
        "J" -> R.layout.tile_j
        "K" -> R.layout.tile_k
        "L" -> R.layout.tile_l
        "M" -> R.layout.tile_m
        "N" -> R.layout.tile_n
        "O" -> R.layout.tile_o
        "P" -> R.layout.tile_p
        "Q" -> R.layout.tile_q
        "R" -> R.layout.tile_r
        "S" -> R.layout.tile_s
        "T" -> R.layout.tile_t
        "U" -> R.layout.tile_u
        "V" -> R.layout.tile_v
        "W" -> R.layout.tile_w
        "X" -> R.layout.tile_x
        "Y" -> R.layout.tile_y
        "Z" -> R.layout.tile_z
        else -> R.layout.tile_a
    }

/** Row of letter tiles of a training draw. */
@Composable
fun DrawTiles(draw: List<String>) {
    val layoutInflater = LocalContext.current.getSystemService(LayoutInflater::class.java)!!
    Row(horizontalArrangement = Arrangement.spacedBy(ScrabbleSpacing.extraSmall)) {
        draw.forEach { letter ->
            AndroidView(
                modifier = Modifier.size(36.dp),
                factory = { layoutInflater.inflate(letterTileLayout(letter), null) },
            )
        }
    }
}
