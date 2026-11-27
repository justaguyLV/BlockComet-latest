#!/usr/bin/env python3
"""compose_create.py <res-dir> <java-dir> <here>

Phase 2: the "create an instance" screen (vanilla, OptiFine, Fabric, Quilt, Forge, NeoForge, modpack, BTA) is drawn
by Jetpack Compose. Every button still calls the same fragment as before.
"""
import os
import shutil
import sys

res, java, here = sys.argv[1:4]

dest = os.path.join(java, "bc")
os.makedirs(dest, exist_ok=True)
shutil.copy(os.path.join(here, "compose", "BlockCometCreate.kt"), os.path.join(dest, "BlockCometCreate.kt"))

LAYOUT = """<?xml version="1.0" encoding="utf-8"?>
<!-- BlockComet "create instance" screen. Drawn by Jetpack Compose, see bc/BlockCometCreate.kt -->
<androidx.compose.ui.platform.ComposeView
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/create_root"
    android:layout_width="match_parent"
    android:layout_height="match_parent" />
"""
path = os.path.join(res, "layout", "fragment_profile_type.xml")
assert os.path.isfile(path), "missing " + path
open(path, "w", encoding="utf-8").write(LAYOUT)

path = os.path.join(java, "fragments", "ProfileTypeSelectFragment.java")
s = open(path, encoding="utf-8").read()
a = s.index("    @Override\n    public void onViewCreated(")
b = s.rindex("}")
assert a < b

NEW = '''    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        androidx.compose.ui.platform.ComposeView root = view.findViewById(R.id.create_root);
        git.artdeell.mojo.bc.CreateActions actions = new git.artdeell.mojo.bc.CreateActions();
        actions.setOnVanilla(() -> {
            try {
                Instance instance = Instances.createDefaultInstance();
                Instances.setSelectedInstance(instance);
                ExtraCore.setValue(ExtraConstants.REFRESH_VERSION_SPINNER, true);
                Tools.swapFragment(requireActivity(), InstanceEditorFragment.class,
                        InstanceEditorFragment.TAG, new Bundle(1));
            } catch (IOException e) {
                Tools.showError(view.getContext(), e);
            }
        });
        // NOTE: Special care needed! If you wll decide to add these to the back stack, please read
        // the comment in FabricInstallFragment.onDownloadFinished() and amend the code
        // in FabricInstallFragment.onDownloadFinished() and ModVersionListFragment.onDownloadFinished()
        actions.setOnOptiFine(() -> Tools.swapFragment(requireActivity(), OptiFineInstallFragment.class,
                OptiFineInstallFragment.TAG, null));
        actions.setOnFabric(() -> Tools.swapFragment(requireActivity(), FabricInstallFragment.class,
                FabricInstallFragment.TAG, null));
        actions.setOnForge(() -> Tools.swapFragment(requireActivity(), ForgeInstallFragment.class,
                ForgeInstallFragment.TAG, null));
        actions.setOnModpack(() -> Tools.swapFragment(requireActivity(), SearchModFragment.class,
                SearchModFragment.TAG, null));
        actions.setOnQuilt(() -> Tools.swapFragment(requireActivity(), QuiltInstallFragment.class,
                QuiltInstallFragment.TAG, null));
        actions.setOnBta(() -> Tools.swapFragment(requireActivity(), BTAInstallFragment.class,
                BTAInstallFragment.TAG, null));
        actions.setOnNeoForge(() -> Tools.swapFragment(requireActivity(), NeoforgeInstallFragment.class,
                NeoforgeInstallFragment.TAG, null));
        actions.setOnLegacyFabric(() -> Tools.swapFragment(requireActivity(), LegacyFabricInstallFragment.class,
                LegacyFabricInstallFragment.TAG, null));
        git.artdeell.mojo.bc.BlockCometCreate.screen(root, actions);
    }
'''
s = s[:a] + NEW + s[b:]
open(path, "w", encoding="utf-8").write(s)
print("compose create screen: done")
