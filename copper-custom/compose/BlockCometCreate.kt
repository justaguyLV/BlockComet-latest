package git.artdeell.mojo.bc

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import git.artdeell.mojo.R

/** Every way of making an instance. The fragment fills these in; Compose only draws and calls them. */
class CreateActions {
    var onVanilla: Runnable? = null
    var onOptiFine: Runnable? = null
    var onFabric: Runnable? = null
    var onQuilt: Runnable? = null
    var onLegacyFabric: Runnable? = null
    var onForge: Runnable? = null
    var onNeoForge: Runnable? = null
    var onModpack: Runnable? = null
    var onBta: Runnable? = null
}

object BlockCometCreate {
    @JvmStatic
    fun screen(view: ComposeView, actions: CreateActions) {
        view.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        view.setContent { BlockCometTheme { CreateScreen(actions) } }
    }
}

@Composable
private fun CreateScreen(a: CreateActions) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        GroupTitle(stringResource(R.string.create_profile_vanilla_like_versions))
        TypeCard("V", stringResource(R.string.create_instance_vanilla)) { a.onVanilla?.run() }
        TypeCard("O", stringResource(R.string.mod_dl_install_optifine)) { a.onOptiFine?.run() }

        Spacer(Modifier.size(10.dp))
        GroupTitle(stringResource(R.string.create_profile_modded_versions))
        TypeCard("F", stringResource(R.string.modloader_dl_install_fabric_instance)) { a.onFabric?.run() }
        TypeCard("Q", stringResource(R.string.modloader_dl_install_quilt_instance)) { a.onQuilt?.run() }
        TypeCard("L", stringResource(R.string.modloader_dl_install_legacy_fabric_instance)) { a.onLegacyFabric?.run() }
        TypeCard("F", stringResource(R.string.modloader_dl_install_forge_instance)) { a.onForge?.run() }
        TypeCard("N", stringResource(R.string.modloader_dl_install_neoforge_instance)) { a.onNeoForge?.run() }
        TypeCard("M", stringResource(R.string.modpack_install_instance_button)) { a.onModpack?.run() }
        TypeCard("B", stringResource(R.string.create_bta_instance)) { a.onBta?.run() }
    }
}

@Composable
private fun GroupTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

@Composable
private fun TypeCard(letter: String, label: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                letter,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }
        Spacer(Modifier.width(16.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
