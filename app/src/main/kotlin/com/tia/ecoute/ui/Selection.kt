package com.tia.ecoute.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.RemoveCircle
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tia.ecoute.Detail
import com.tia.ecoute.MainViewModel

/** Barre d'actions affichée en haut dès qu'au moins un titre est sélectionné (appui long sur un titre). */
@Composable
fun SelectionBar(vm: MainViewModel, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    AnimatedVisibility(
        visible = vm.selection.isNotEmpty(),
        modifier = modifier,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut()
    ) {
        val d = vm.detail
        Column(
            Modifier
                .fillMaxWidth()
                .background(SheetBg)
                .statusBarsPadding()
                .padding(bottom = 8.dp)
        ) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { vm.clearSelection() }) {
                    Icon(Icons.Rounded.Close, "Annuler la sélection", tint = Color.White)
                }
                Text(
                    "${vm.selection.size} sélectionné(s)",
                    color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { vm.selectAll(vm.selectableList) }) {
                    Text("Tout", color = Cyan, fontWeight = FontWeight.Bold)
                }
            }
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SelAction(Icons.Rounded.PlayArrow, "Lire") { vm.playSelected() }
                SelAction(Icons.Rounded.SkipNext, "Ensuite") { vm.playNextSelected() }
                SelAction(Icons.Rounded.QueueMusic, "File") { vm.enqueueSelected() }
                SelAction(Icons.Rounded.Favorite, "Favoris") { vm.favoriteSelected() }
                SelAction(Icons.Rounded.PlaylistAdd, "Playlist") { vm.playlistTargets = vm.selectedTracks }
                if (d is Detail.PlaylistD) {
                    SelAction(Icons.Rounded.RemoveCircle, "Retirer") { vm.removeSelectedFromPlaylist(d.id) }
                }
                SelAction(Icons.Rounded.Share, "Partager") { shareTracks(ctx, vm.selectedTracks) }
                SelAction(Icons.Rounded.VisibilityOff, "Masquer") { vm.hideSelected() }
                SelAction(Icons.Rounded.Delete, "Supprimer", Orange) { vm.askDeleteSelected() }
            }
        }
    }
}

@Composable
private fun SelAction(icon: ImageVector, label: String, tint: Color = Color.White, onClick: () -> Unit) {
    Column(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, label, tint = tint, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, color = if (tint == Color.White) TextLo else tint, fontSize = 11.sp, maxLines = 1)
    }
}
