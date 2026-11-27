#!/usr/bin/env python3
"""compose_dashboard.py <res-dir> <java-dir> <here>

Phase 3b: the home dashboard. In landscape the right pane shows the cards (version + Play, memory, system, friends) on
top of the launcher's own custom background (image, GIF or looping video chosen in Settings) or, without one, a purple
gradient. In portrait the cards sit at the top of the side menu. Only real data and real actions are shown.
"""
import os
import shutil
import sys

res, java, here = sys.argv[1:4]

shutil.copy(os.path.join(here, "compose", "BlockCometDashboard.kt"), os.path.join(java, "bc", "BlockCometDashboard.kt"))

# ---- texts -------------------------------------------------------------------------------------------------------------
EN = """<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="blockcomet_dash_change_version">Change version</string>
    <string name="blockcomet_dash_memory">Memory used</string>
    <string name="blockcomet_dash_system">System</string>
    <string name="blockcomet_dash_friends_hint">Add friends with a friend code and share yours.</string>
</resources>
"""
AR = """<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="blockcomet_dash_change_version">تغيير الإصدار</string>
    <string name="blockcomet_dash_memory">الذاكرة المستخدمة</string>
    <string name="blockcomet_dash_system">النظام</string>
    <string name="blockcomet_dash_friends_hint">أضف أصدقاءك بكود الصديق وشارك كودك.</string>
</resources>
"""
os.makedirs(os.path.join(res, "values-ar"), exist_ok=True)
open(os.path.join(res, "values", "blockcomet_dashboard.xml"), "w", encoding="utf-8").write(EN)
open(os.path.join(res, "values-ar", "blockcomet_dashboard.xml"), "w", encoding="utf-8").write(AR)

# ---- the purple gradient behind the cards ------------------------------------------------------------------------------
open(os.path.join(res, "drawable", "bg_blockcomet_hero.xml"), "w", encoding="utf-8").write("""<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <gradient
        android:angle="270"
        android:startColor="#4C2A9A"
        android:centerColor="#1E1245"
        android:endColor="#0F0B1E"
        android:type="linear" />
</shape>
""")

# ---- the right pane: same background views as before, the two buttons are replaced by the Compose cards -----------------
LAYOUT = """<?xml version="1.0" encoding="utf-8"?>
<!-- Default content of the right pane in the two-pane landscape main menu (BlockComet dashboard) -->
<FrameLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/bg_blockcomet_hero">

    <!-- Custom background, loaded by RightPaneHomeFragment. An image or a GIF... -->
    <ImageView
        android:id="@+id/right_pane_wallpaper"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:contentDescription="@null"
        android:scaleType="centerCrop"
        android:visibility="gone" />

    <!-- ...or a looping muted video -->
    <com.kdt.mcgui.CenterCropVideoView
        android:id="@+id/right_pane_wallpaper_video"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:visibility="gone" />

    <!-- The cards, drawn by Jetpack Compose (bc/BlockCometDashboard.kt) -->
    <androidx.compose.ui.platform.ComposeView
        android:id="@+id/home_dashboard"
        android:layout_width="match_parent"
        android:layout_height="match_parent" />
</FrameLayout>
"""
path = os.path.join(res, "layout", "fragment_right_pane_home.xml")
assert os.path.isfile(path), "missing " + path
open(path, "w", encoding="utf-8").write(LAYOUT)

# ---- RightPaneHomeFragment: the wiki/social buttons moved into the Compose pills --------------------------------------
path = os.path.join(java, "fragments", "RightPaneHomeFragment.java")
s = open(path, encoding="utf-8").read()
start = "        View newsButton = view.findViewById(R.id.news_button_pane);"
end = "v -> Tools.openURL(requireActivity(), getString(R.string.social_media_invite)));\n"
assert s.count(start) == 1 and s.count(end) == 1, "RightPaneHomeFragment changed, anchors not found"
a = s.index(start)
b = s.index(end) + len(end)
assert a < b
s = s[:a] + ("        androidx.compose.ui.platform.ComposeView dashboard = view.findViewById(R.id.home_dashboard);\n"
             "        git.artdeell.mojo.bc.BlockCometDashboard.screen(dashboard);\n") + s[b:]
open(path, "w", encoding="utf-8").write(s)
print("dashboard: done")
