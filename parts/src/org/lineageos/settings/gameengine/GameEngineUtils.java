/*
 * Copyright (C) 2026 acerhizmq
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.gameengine;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.SystemProperties;
import android.util.BoostFramework;

/** Switch for the perf HAL's game engine (QGPE), which raises performance when a game drops frames. */
public final class GameEngineUtils {

    // Read by the engine's thermal listener (perf/ThermalListener.cpp), so it survives a HAL restart
    private static final String PROP_ENABLED = "persist.sys.parts.qgpe";

    // Learning module hints that BoostFramework doesn't name
    private static final int VENDOR_HINT_APP_WORKLOAD_TYPE = 0x00001044;
    private static final int VENDOR_HINT_GAME_ACTION_DISABLE = 0x00001055;
    // The top byte says the app is installed (0 forgets it), the low bits carry its type
    private static final int WORKLOAD_TYPE_GAME = 1 << 24 | BoostFramework.WorkloadType.GAME;

    private GameEngineUtils() {}

    public static boolean isEnabled() {
        return SystemProperties.getBoolean(PROP_ENABLED, false);
    }

    public static void setEnabled(Context context, boolean enabled) {
        SystemProperties.set(PROP_ENABLED, enabled ? "1" : "0");
        // Also drops the boosts of a game that is open right now
        new BoostFramework().perfHint(VENDOR_HINT_GAME_ACTION_DISABLE, context.getPackageName(),
                -1, enabled ? 0 : 1);
        update(context);
    }

    /** Tells the engine which installed apps are games; it only acts on those. */
    public static void update(Context context) {
        if (!isEnabled()) return;
        new Thread(() -> {
            BoostFramework perf = new BoostFramework();
            for (ApplicationInfo info : context.getPackageManager().getInstalledApplications(0)) {
                reportGame(perf, info);
            }
        }, "GameEngine").start();
    }

    public static void onPackageAdded(Context context, String packageName) {
        if (!isEnabled()) return;
        try {
            reportGame(new BoostFramework(),
                    context.getPackageManager().getApplicationInfo(packageName, 0));
        } catch (PackageManager.NameNotFoundException e) {
            // Removed again
        }
    }

    private static void reportGame(BoostFramework perf, ApplicationInfo info) {
        if (info.category == ApplicationInfo.CATEGORY_GAME
                || (info.flags & ApplicationInfo.FLAG_IS_GAME) != 0) {
            perf.perfHint(VENDOR_HINT_APP_WORKLOAD_TYPE, info.packageName, -1, WORKLOAD_TYPE_GAME);
        }
    }
}
