#!/usr/bin/env python3
"""compose_home.py <res-dir> <java-dir> <here>

Replaces the old XML home screen (side menu, instance spinner, edit and play buttons) with Jetpack Compose.
Nothing is removed: every button and every action of the old screen is called from the new one. This runs after
every other step, so the old files are already patched by them (Friends button, About page, Arabic, ...) and the
handlers those steps installed are re-created here.
"""
import os
import shutil
import sys

res, java, here = sys.argv[1:4]

# ---- 1. the Kotlin files -------------------------------------------------------------------------------------------
dest = os.path.join(java, "bc")
os.makedirs(dest, exist_ok=True)
for name in os.listdir(os.path.join(here, "compose")):
    if name.endswith(".kt"):
        shutil.copy(os.path.join(here, "compose", name), os.path.join(dest, name))

# ---- 2. the two layouts --------------------------------------------------------------------------------------------
PORTRAIT = """<?xml version="1.0" encoding="utf-8"?>
<!-- BlockComet home screen (portrait). The content is drawn by Jetpack Compose, see bc/BlockCometHome.kt -->
<LinearLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/fragment_menu_main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="?attr/colorSurface">

    <androidx.compose.ui.platform.ComposeView
        android:id="@+id/left_sidebar"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1" />

    <androidx.compose.ui.platform.ComposeView
        android:id="@+id/bottom_bar"
        android:layout_width="match_parent"
        android:layout_height="wrap_content" />
</LinearLayout>
"""

LANDSCAPE = """<?xml version="1.0" encoding="utf-8"?>
<!--
    BlockComet two-pane landscape home screen. The side menu and the bottom bar are drawn by Jetpack Compose
    (bc/BlockCometHome.kt); every screen opened from them still shows in the right pane.
-->
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/fragment_menu_main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/colorSurfaceContainer">

    <androidx.constraintlayout.widget.Guideline
        android:id="@+id/pane_guideline"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:orientation="vertical"
        app:layout_constraintGuide_percent="0.33" />

    <androidx.compose.ui.platform.ComposeView
        android:id="@+id/left_sidebar"
        android:layout_width="0dp"
        android:layout_height="0dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toStartOf="@id/pane_guideline"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <!-- Replaces the sidebar while Browse/Manage Content is open, see ContentPickerFragment -->
    <FrameLayout
        android:id="@+id/left_pane_container"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:visibility="gone"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toStartOf="@id/pane_guideline"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <FrameLayout
        android:id="@+id/right_pane_container"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:layout_marginStart="4dp"
        android:layout_marginTop="8dp"
        android:layout_marginEnd="8dp"
        android:layout_marginBottom="8dp"
        android:background="@drawable/bg_right_pane"
        android:clipToOutline="true"
        app:layout_constraintBottom_toTopOf="@id/bottom_bar"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toEndOf="@id/pane_guideline"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_goneMarginBottom="8dp" />

    <androidx.compose.ui.platform.ComposeView
        android:id="@+id/bottom_bar"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="4dp"
        android:layout_marginEnd="8dp"
        android:layout_marginBottom="4dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toEndOf="@id/pane_guideline" />

</androidx.constraintlayout.widget.ConstraintLayout>
"""

for folder, text in (("layout", PORTRAIT), ("layout-land", LANDSCAPE)):
    path = os.path.join(res, folder, "fragment_launcher.xml")
    assert os.path.isfile(path), "missing " + path
    open(path, "w", encoding="utf-8").write(text)

# ---- 3. MainMenuFragment: new view code, same logic ------------------------------------------------------------------
path = os.path.join(java, "fragments", "MainMenuFragment.java")
s = open(path, encoding="utf-8").read()


def swap(old, new, count=1):
    global s
    assert s.count(old) == count, "anchor not found %d time(s) in MainMenuFragment.java:\n%s" % (count, old)
    s = s.replace(old, new)


swap("import com.kdt.mcgui.mcVersionSpinner;",
     "import androidx.compose.ui.platform.ComposeView;\n"
     "import git.artdeell.mojo.bc.BlockCometHome;\n"
     "import git.artdeell.mojo.bc.HomeActions;\n"
     "import git.artdeell.mojo.bc.InstanceBarState;")
swap("private mcVersionSpinner mVersionSpinner;", "private InstanceBarState mVersionSpinner;")
swap("        mVersionSpinner = null;\n    }",
     "        if (mVersionSpinner != null) mVersionSpinner.detach();\n        git.artdeell.mojo.bc.HomeBridge.clear();\n        mVersionSpinner = null;\n    }")

start_marker = "    @Override\n    public void onViewCreated("
end_marker = "    @Override\n    public void onDestroyView()"
a = s.index(start_marker)
b = s.index(end_marker)
assert a < b, "onViewCreated / onDestroyView order changed"

NEW = '''    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        // The side menu and the bottom bar are Jetpack Compose (see bc/BlockCometHome.kt)
        ComposeView sidebar = view.findViewById(R.id.left_sidebar);
        ComposeView bar = view.findViewById(R.id.bottom_bar);

        mRightPane = view.findViewById(R.id.right_pane_container);
        mBottomBar = bar;
        mLeftSidebar = sidebar;
        mLeftPaneContainer = view.findViewById(R.id.left_pane_container);
        getChildFragmentManager().addOnBackStackChangedListener(mBackStackListener);

        mVersionSpinner = new InstanceBarState(requireContext());
        mVersionSpinner.attach();

        FragmentManager childManager = getChildFragmentManager();
        if (isTwoPane()) {
            // Checked by presence and not by savedInstanceState, so a rotation keeps working
            if (childManager.findFragmentById(R.id.right_pane_container) == null) {
                childManager.beginTransaction()
                        .setReorderingAllowed(true)
                        // Not on the back stack, the home screen is the base and not a destination
                        .replace(R.id.right_pane_container, RightPaneHomeFragment.class, null,
                                RightPaneHomeFragment.TAG)
                        .commit();
            }
            mBackStackListener.onBackStackChanged();
        } else if (childManager.getBackStackEntryCount() > 0) {
            // The pane the screens were in is gone after rotating to portrait
            childManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        }

        HomeActions actions = new HomeActions();
        // About page (it replaced the old web link), long press opens the gamepad mapper
        actions.setOnWiki(() -> git.artdeell.mojo.BlockCometAbout.show(requireActivity()));
        actions.setOnWikiLong(() -> Tools.swapFragment(requireActivity(), GamepadMapperFragment.class,
                GamepadMapperFragment.TAG, null));
        actions.setOnSocial(() -> Tools.openURL(requireActivity(), getString(R.string.social_media_invite)));
        actions.setOnModStore(() -> showContentPicker(false));
        actions.setOnControls(() -> startActivity(new Intent(requireContext(), CustomControlsActivity.class)));
        actions.setOnFriends(() -> Tools.swapFragment(requireActivity(),
                git.artdeell.mojo.friends.FriendsFragment.class,
                git.artdeell.mojo.friends.FriendsFragment.TAG, null));
        actions.setOnManage(() -> showContentPicker(true));
        actions.setOnOpenDirectory(() -> openGameDirectory(requireContext()));
        actions.setOnInstallJar(this::runInstallerWithConfirmation);
        actions.setOnShareLogs(() -> shareLog(requireContext()));

        git.artdeell.mojo.bc.HomeBridge.set(mVersionSpinner, actions,
                () -> ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true),
                () -> mVersionSpinner.openEditor(requireActivity()),
                () -> mVersionSpinner.createInstance(requireActivity()));
        BlockCometHome.sidebar(sidebar, actions, isTwoPane());
        BlockCometHome.bar(bar, mVersionSpinner, isTwoPane(),
                () -> ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true),
                () -> mVersionSpinner.openEditor(requireActivity()),
                () -> mVersionSpinner.createInstance(requireActivity()));
    }

'''
s = s[:a] + NEW + s[b:]
open(path, "w", encoding="utf-8").write(s)
print("compose home: done")
