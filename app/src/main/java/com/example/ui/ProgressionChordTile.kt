package com.example.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chord.ChordVoicing
import com.example.chord.ProgressionChord
import com.example.ui.components.MiniChordDiagram
import com.example.ui.components.sketchBorder
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.InkBlack
import com.example.ui.theme.PaperCard
import com.example.ui.theme.PaperCream
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.PencilMedium

@Composable
fun ProgressionChordTile(
  chord: ProgressionChord,
  voicing: ChordVoicing?,
  selected: Boolean,
  locked: Boolean,
  isUk: Boolean,
  onClick: () -> Unit,
  onToggleLock: () -> Unit,
  modifier: Modifier = Modifier,
  seed: Int,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val bg = if (selected) InkBlack else PaperSurface
  val fg = if (selected) PaperCream else InkBlack
  val subFg = if (selected) PaperCream.copy(alpha = 0.78f) else PencilMedium

  Column(
    modifier = modifier
      .testTag("prog_chord_step_${chord.step}")
      .defaultMinSize(minHeight = 136.dp)
      .sketchBorder(
        fillColor = bg,
        strokeColor = InkBlack,
        strokeWidth = if (selected || locked) 1.8.dp else 1.25.dp,
        seed = seed,
      )
      .clickable(
        interactionSource = interactionSource,
        indication = ripple(color = if (selected) PaperCream else InkBlack),
        role = Role.Button,
        onClick = onClick,
      )
      .padding(horizontal = 4.dp, vertical = 5.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 2.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "${chord.step}",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = subFg,
      )
      Text(
        text = chord.roleTag,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
        color = subFg,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    val symbolSize = when {
      chord.symbol.length >= 8 -> 15.sp
      chord.symbol.length >= 6 -> 18.sp
      else -> 22.sp
    }
    Text(
      text = chord.symbol,
      style = MaterialTheme.typography.titleLarge.copy(
        fontFamily = CaveatFontFamily,
        fontSize = symbolSize,
        lineHeight = 23.sp,
      ),
      color = fg,
      maxLines = 1,
      softWrap = false,
      overflow = TextOverflow.Ellipsis,
    )

    if (voicing != null) {
      MiniChordDiagram(
        voicing = voicing,
        selected = selected,
        width = 54.dp,
        height = 54.dp,
      )
    }

    // Lock / Keep toggle pill at the bottom of the tile
    val lockBg = when {
      locked && selected -> PaperCream
      locked -> InkBlack
      selected -> PaperCream.copy(alpha = 0.14f)
      else -> PaperCard
    }
    val lockFg = when {
      locked && selected -> InkBlack
      locked -> PaperCream
      selected -> PaperCream.copy(alpha = 0.85f)
      else -> PencilMedium
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 2.dp)
        .testTag("prog_lock_step_${chord.step}")
        .defaultMinSize(minHeight = 30.dp)
        .sketchBorder(
          fillColor = lockBg,
          strokeColor = if (selected) PaperCream.copy(alpha = 0.7f) else InkBlack.copy(alpha = if (locked) 1f else 0.45f),
          strokeWidth = if (locked) 1.2.dp else 0.9.dp,
          overshoot = 1.dp,
          seed = seed + 40,
        )
        .clickable(role = Role.Switch, onClick = onToggleLock)
        .padding(horizontal = 4.dp, vertical = 4.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = if (locked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
        contentDescription = if (locked) {
          if (isUk) "Зняти закріплення" else "Unlock chord"
        } else {
          if (isUk) "Залишити акорд" else "Keep chord"
        },
        tint = lockFg,
        modifier = Modifier.size(13.dp),
      )
      if (locked) {
        Text(
          text = if (isUk) " Збер." else " Keep",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 9.5.sp,
          ),
          color = lockFg,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
fun ProgressionCompositionBar(
  selectedChord: ProgressionChord?,
  lockedCount: Int,
  isUk: Boolean,
  onSwapSelected: () -> Unit,
  onClearLocks: () -> Unit,
) {
  if (selectedChord == null && lockedCount == 0) return

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (selectedChord != null) {
      Row(
        modifier = Modifier
          .weight(1f)
          .testTag("prog_swap_selected_button")
          .defaultMinSize(minHeight = 44.dp)
          .sketchBorder(fillColor = PaperSurface, strokeWidth = 1.2.dp, seed = 360)
          .clickable(role = Role.Button, onClick = onSwapSelected)
          .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.Refresh,
          contentDescription = null,
          tint = InkBlack,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = if (isUk) {
            " Інший #${selectedChord.step} (${selectedChord.symbol})"
          } else {
            " Swap #${selectedChord.step} (${selectedChord.symbol})"
          },
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = InkBlack,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    if (lockedCount > 0) {
      Box(
        modifier = Modifier
          .testTag("prog_clear_locks_button")
          .defaultMinSize(minWidth = 48.dp, minHeight = 44.dp)
          .sketchBorder(fillColor = PaperCard, strokeWidth = 1.2.dp, seed = 362)
          .clickable(role = Role.Button, onClick = onClearLocks)
          .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = if (isUk) "Зняти ($lockedCount)" else "Unlock ($lockedCount)",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = InkBlack,
          maxLines = 1,
        )
      }
    }
  }
}
