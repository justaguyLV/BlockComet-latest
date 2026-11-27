package git.artdeell.mojo.bc

import android.content.Context
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.fragment.app.FragmentActivity
import git.artdeell.mojo.MojoApplication
import git.artdeell.mojo.R
import git.artdeell.mojo.Tools
import git.artdeell.mojo.extra.ExtraConstants
import git.artdeell.mojo.extra.ExtraCore
import git.artdeell.mojo.extra.ExtraListener
import git.artdeell.mojo.fragments.InstanceEditorFragment
import git.artdeell.mojo.fragments.ProfileTypeSelectFragment
import git.artdeell.mojo.instances.DisplayInstance
import git.artdeell.mojo.instances.Instance
import git.artdeell.mojo.instances.InstanceIconProvider
import git.artdeell.mojo.instances.Instances
import java.io.IOException

/** Everything the home screen can do. The fragment fills these in; Compose only draws and calls them. */
class HomeActions {
    var onWiki: Runnable? = null
    var onWikiLong: Runnable? = null
    var onSocial: Runnable? = null
    var onModStore: Runnable? = null
    var onControls: Runnable? = null
    var onFriends: Runnable? = null
    var onManage: Runnable? = null
    var onOpenDirectory: Runnable? = null
    var onInstallJar: Runnable? = null
    var onShareLogs: Runnable? = null
}

/**
 * The instance list of the bottom bar. It does what the old version spinner did: loads the instances in the
 * background, keeps the selection, saves it, and reloads when the launcher asks for it (REFRESH_VERSION_SPINNER).
 */
class InstanceBarState(private val context: Context) : ExtraListener<Boolean> {
    var items by mutableStateOf<List<DisplayInstance>>(emptyList())
        private set
    var selected by mutableIntStateOf(0)
        private set

    fun attach() {
        reloadProfiles()
        ExtraCore.addExtraListener(ExtraConstants.REFRESH_VERSION_SPINNER, this)
    }

    fun detach() {
        ExtraCore.removeExtraListenerFromValue(ExtraConstants.REFRESH_VERSION_SPINNER, this)
    }

    /** Reload the instances from disk, so created, renamed and deleted ones show up */
    fun reloadProfiles() {
        MojoApplication.sExecutorService.execute {
            try {
                val loaded = Instances.loadDisplay()
                Tools.runOnUiThread { apply(loaded) }
            } catch (e: IOException) {
                Tools.runOnUiThread { Tools.showError(context, e) }
            }
        }
    }

    private fun apply(loaded: Instances) {
        items = loaded.list
        selected = if (loaded.list.isEmpty()) 0 else loaded.selectedIndex.coerceIn(0, loaded.list.size - 1)
    }

    /** Select an instance AND save the choice, as the old spinner did */
    fun select(index: Int) {
        val instance = items.getOrNull(index) ?: return
        selected = index
        Instances.setSelectedInstance(instance)
    }

    fun openEditor(activity: FragmentActivity) {
        if (items.isEmpty()) createInstance(activity)
        else Tools.swapFragment(activity, InstanceEditorFragment::class.java, InstanceEditorFragment.TAG, null)
    }

    fun createInstance(activity: FragmentActivity) {
        Tools.swapFragment(activity, ProfileTypeSelectFragment::class.java, ProfileTypeSelectFragment.TAG, null)
    }

    override fun onValueSet(key: String, value: Boolean): Boolean {
        Tools.runOnUiThread { reloadProfiles() }
        ExtraCore.consumeValue(key)
        return false
    }
}

object BlockCometHome {
    @JvmStatic
    fun sidebar(view: ComposeView, actions: HomeActions, twoPane: Boolean) {
        view.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        view.setContent { BlockCometTheme { HomeSidebar(actions, twoPane) } }
    }

    @JvmStatic
    fun bar(view: ComposeView, state: InstanceBarState, twoPane: Boolean,
            onPlay: Runnable, onEdit: Runnable, onCreate: Runnable) {
        view.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        view.setContent {
            BlockCometTheme {
                InstanceBar(state, twoPane, { onPlay.run() }, { onEdit.run() }, { onCreate.run() })
            }
        }
    }
}

// ─── Sidebar ─────────────────────────────────────────────────────────────────────────────────────

@Composable
private fun HomeSidebar(a: HomeActions, twoPane: Boolean) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp)
    ) {
        BrandHeader()
        if (!twoPane) {
            // Portrait: the cards live here (in landscape they are in the right pane)
            val st = HomeBridge.state
            if (st != null) {
                Box(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    DashboardCards(st, translucent = false, showPlay = false)
                }
            }
            HomePills(a)
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
        }

        SectionLabel(stringResource(R.string.mcl_section_quick_actions))
        MenuRow(R.drawable.ic_add, stringResource(R.string.mcl_button_mod_store)) { a.onModStore?.run() }
        MenuRow(R.drawable.ic_px_gamepad, stringResource(R.string.mcl_option_customcontrol)) { a.onControls?.run() }
        MenuRow(R.drawable.ic_px_friends, stringResource(R.string.friends_title)) { a.onFriends?.run() }

        HorizontalDivider(Modifier.padding(vertical = 8.dp))

        SectionLabel(stringResource(R.string.mcl_section_instance_tools))
        MenuRow(R.drawable.ic_folder_managed, stringResource(R.string.mcl_button_manage_mods)) { a.onManage?.run() }
        MenuRow(R.drawable.ic_px_folder, stringResource(R.string.mcl_button_open_directory)) { a.onOpenDirectory?.run() }
        MenuRow(R.drawable.ic_px_java_run, stringResource(R.string.main_install_jar_file)) { a.onInstallJar?.run() }
        MenuRow(R.drawable.ic_px_sharelog, stringResource(R.string.main_share_logs)) { a.onShareLogs?.run() }
    }
}

/** Logo, name and tagline at the top of the side menu */
@Composable
private fun BrandHeader() {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(painterResource(R.drawable.ic_blockcomet), contentDescription = null, modifier = Modifier.size(52.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                "BlockComet",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                "Play \u2022 Connect \u2022 Share",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** About and Discord (Telegram in Russian and Ukrainian, as in the old launcher) */
@Composable
internal fun HomePills(a: HomeActions) {
    val ctx = LocalContext.current
    val lang = androidx.core.os.ConfigurationCompat.getLocales(ctx.resources.configuration).get(0)?.language ?: ""
    val socialIcon = if (lang == "ru" || lang == "uk") R.drawable.ic_telegram else R.drawable.ic_discord
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PillButton(R.drawable.ic_px_book, stringResource(R.string.mcl_tab_wiki), Modifier.weight(1f),
            onClick = { a.onWiki?.run() }, onLongClick = { a.onWikiLong?.run() })
        PillButton(socialIcon, stringResource(R.string.mcl_button_social_media), Modifier.weight(1f),
            onClick = { a.onSocial?.run() })
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 1.sp,
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 6.dp)
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MenuRow(icon: Int, label: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(painterResource(icon), contentDescription = null, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(16.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PillButton(icon: Int, label: String, modifier: Modifier, onClick: () -> Unit, onLongClick: (() -> Unit)? = null) {
    Row(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(painterResource(icon), contentDescription = null, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            label, style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

// ─── Bottom bar: instance, edit, play ────────────────────────────────────────────────────────────

@Composable
private fun InstanceBar(state: InstanceBarState, twoPane: Boolean, onPlay: () -> Unit, onEdit: () -> Unit, onCreate: () -> Unit) {
    val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val bg = if (twoPane) Modifier else Modifier.clip(shape).background(MaterialTheme.colorScheme.surfaceContainerHigh)
    Row(
        Modifier
            .fillMaxWidth()
            .then(bg)
            .padding(horizontal = if (twoPane) 0.dp else 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        InstanceSelector(state, onCreate, Modifier.weight(1f))
        if (!twoPane) {
            IconButton(onClick = onEdit) {
                Image(painterResource(R.drawable.ic_px_edit), contentDescription = null, modifier = Modifier.size(26.dp))
            }
            Button(
                onClick = onPlay,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.heightIn(min = 52.dp).widthIn(min = 112.dp)
            ) {
                Text(stringResource(R.string.main_play).uppercase(), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun InstanceSelector(state: InstanceBarState, onCreate: () -> Unit, modifier: Modifier) {
    var open by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    val current = state.items.getOrNull(state.selected)

    Box(modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .clickable { open = true }
                .padding(start = 14.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (current != null) {
                InstanceIcon(current, 32.dp)
                Spacer(Modifier.width(12.dp))
                Text(
                    instanceLabel(ctx, current),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            } else {
                Text(
                    stringResource(R.string.create_instance),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }
            Image(painterResource(R.drawable.spinner_arrow), contentDescription = null, modifier = Modifier.size(24.dp))
        }

        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            modifier = Modifier.widthIn(min = 260.dp).heightIn(max = 360.dp)
        ) {
            state.items.forEachIndexed { index, instance ->
                DropdownMenuItem(
                    text = {
                        Text(
                            instanceLabel(ctx, instance),
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            color = if (index == state.selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    leadingIcon = { InstanceIcon(instance, 28.dp) },
                    onClick = { open = false; state.select(index) }
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.create_instance)) },
                leadingIcon = { Image(painterResource(R.drawable.ic_add), contentDescription = null, modifier = Modifier.size(28.dp)) },
                onClick = { open = false; onCreate() }
            )
        }
    }
}

@Composable
internal fun InstanceIcon(instance: DisplayInstance, size: Dp) {
    val ctx = LocalContext.current
    val bitmap = remember(instance.key, instance.icon) {
        runCatching { InstanceIconProvider.fetchIcon(ctx.resources, instance).toBitmap().asImageBitmap() }.getOrNull()
    }
    if (bitmap != null) {
        // Pixel art: keep the pixels sharp
        Image(bitmap, contentDescription = null, modifier = Modifier.size(size), filterQuality = FilterQuality.None)
    } else {
        Spacer(Modifier.size(size))
    }
}

/** Same text the old list showed: "name - version", with the latest release/snapshot spelled out */
internal fun instanceLabel(ctx: Context, d: DisplayInstance): String {
    val name = Tools.validOrNullString(d.name)
    var version = Tools.validOrNullString(d.versionId)
    if (Instance.VERSION_LATEST_RELEASE.equals(version, ignoreCase = true)) {
        version = ctx.getString(R.string.profiles_latest_release)
    } else if (Instance.VERSION_LATEST_SNAPSHOT.equals(version, ignoreCase = true)) {
        version = ctx.getString(R.string.profiles_latest_snapshot)
    }
    return when {
        version == null && name != null -> name
        version != null && name == null -> version
        else -> "$name - $version"
    }
}
