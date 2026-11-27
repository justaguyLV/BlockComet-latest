package git.artdeell.mojo.bc

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import git.artdeell.mojo.R
import git.artdeell.mojo.Tools
import git.artdeell.mojo.instances.DisplayInstance
import git.artdeell.mojo.instances.Instance
import kotlinx.coroutines.delay
import java.util.Locale

/** What the fragments hand to Compose: the instance list state and the actions of the home screen. */
object HomeBridge {
    @JvmStatic var state: InstanceBarState? = null
    @JvmStatic var actions: HomeActions? = null
    @JvmStatic var onPlay: Runnable? = null
    @JvmStatic var onEdit: Runnable? = null
    @JvmStatic var onCreate: Runnable? = null

    @JvmStatic
    fun set(s: InstanceBarState, a: HomeActions, play: Runnable, edit: Runnable, create: Runnable) {
        state = s; actions = a; onPlay = play; onEdit = edit; onCreate = create
    }

    @JvmStatic
    fun clear() {
        state = null; actions = null; onPlay = null; onEdit = null; onCreate = null
    }
}

object BlockCometDashboard {
    /** The landscape right pane: cards on top of the background (custom image/GIF/video, or the purple gradient). */
    @JvmStatic
    fun screen(view: ComposeView) {
        view.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        view.setContent { BlockCometTheme { DashboardPane() } }
    }
}

@Composable
private fun DashboardPane() {
    val state = HomeBridge.state ?: return
    val actions = HomeBridge.actions ?: return
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HomePills(actions)
        Spacer(Modifier.size(24.dp))
        DashboardCards(state, translucent = true, showPlay = true)
    }
}

/** Version card (with Play), memory and system cards, friends card. Everything here is real data or a real action. */
@Composable
internal fun DashboardCards(state: InstanceBarState, translucent: Boolean, showPlay: Boolean) {
    val ctx = LocalContext.current
    val base = MaterialTheme.colorScheme.surfaceContainerHigh
    val card = if (translucent) base.copy(alpha = 0.9f) else base
    val current = state.items.getOrNull(state.selected)
    val d = describe(ctx, current)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(card).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (current != null) {
                    InstanceIcon(current, 64.dp)
                    Spacer(Modifier.width(14.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        d.title ?: stringResource(R.string.create_instance),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    if (d.subtitle != null) {
                        Text(
                            d.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (showPlay) {
                    OutlinedButton(
                        onClick = { HomeBridge.onEdit?.run() },
                        shape = RoundedCornerShape(16.dp)
                    ) { Text(stringResource(R.string.blockcomet_dash_change_version), maxLines = 1) }
                }
            }
            if (showPlay) {
                Button(
                    onClick = { HomeBridge.onPlay?.run() },
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                ) {
                    Text(stringResource(R.string.main_play).uppercase(), style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MemoryCard(Modifier.weight(1f), card)
            SystemCard(Modifier.weight(1f), card)
        }

        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(card)
                .clickable { HomeBridge.actions?.onFriends?.run() }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(painterResource(R.drawable.ic_px_friends), contentDescription = null, modifier = Modifier.size(36.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.friends_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    stringResource(R.string.blockcomet_dash_friends_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MemoryCard(modifier: Modifier, color: Color) {
    val ctx = LocalContext.current
    var used by remember { mutableLongStateOf(0L) }
    var total by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        while (true) {
            val info = ActivityManager.MemoryInfo()
            am.getMemoryInfo(info)
            total = info.totalMem
            used = info.totalMem - info.availMem
            delay(3000)
        }
    }
    Column(
        modifier.clip(RoundedCornerShape(24.dp)).background(color).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            stringResource(R.string.blockcomet_dash_memory),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            formatBytes(used) + " / " + formatBytes(total),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
        LinearProgressIndicator(
            progress = { if (total > 0) (used.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f },
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun SystemCard(modifier: Modifier, color: Color) {
    val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: ""
    Column(
        modifier.clip(RoundedCornerShape(24.dp)).background(color).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            stringResource(R.string.blockcomet_dash_system),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            "Android " + Build.VERSION.RELEASE,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
        Text(
            abi,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

private fun formatBytes(bytes: Long): String {
    val gb = bytes / (1024.0 * 1024.0 * 1024.0)
    return if (gb >= 1.0) String.format(Locale.US, "%.1f GB", gb)
    else String.format(Locale.US, "%d MB", bytes / (1024 * 1024))
}

private class InstanceDescription(val title: String?, val subtitle: String?)

/** "Meteor 1.20.1" / "Minecraft 1.20.1 • Fabric", worked out from the instance's own name and version id */
private fun describe(ctx: Context, d: DisplayInstance?): InstanceDescription {
    if (d == null) return InstanceDescription(null, null)
    val name = Tools.validOrNullString(d.name)
    val id = Tools.validOrNullString(d.versionId)
    val loader = when {
        id == null -> null
        id.startsWith("fabric-loader", ignoreCase = true) -> "Fabric"
        id.startsWith("quilt-loader", ignoreCase = true) -> "Quilt"
        id.contains("neoforge", ignoreCase = true) -> "NeoForge"
        id.contains("forge", ignoreCase = true) -> "Forge"
        id.contains("optifine", ignoreCase = true) -> "OptiFine"
        else -> null
    }
    val game = when {
        id == null -> null
        Instance.VERSION_LATEST_RELEASE.equals(id, ignoreCase = true) -> ctx.getString(R.string.profiles_latest_release)
        Instance.VERSION_LATEST_SNAPSHOT.equals(id, ignoreCase = true) -> ctx.getString(R.string.profiles_latest_snapshot)
        loader == "Fabric" || loader == "Quilt" -> id.substringAfterLast('-')
        else -> id
    }
    val title = name ?: game?.let { "Minecraft $it" }
    val subtitle = when {
        game == null -> null
        name == null -> loader
        loader != null -> "Minecraft $game \u2022 $loader"
        else -> "Minecraft $game"
    }
    return InstanceDescription(title, subtitle)
}
