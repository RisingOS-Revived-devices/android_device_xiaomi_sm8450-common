/*
 * Copyright (C) 2026 acerhizmq
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.network

import android.os.SystemProperties

import org.lineageos.settings.utils.FileUtils

object NetworkUtils {
    const val PROP_TCP = "persist.sys.parts.net.tcp_congestion"
    private const val TCP_NODE = "/proc/sys/net/ipv4/tcp_congestion_control"

    // The kernel builds in CUBIC and BBR (gki_defconfig CONFIG_TCP_CONG_CUBIC/BBR).
    val TCP_ALGORITHMS = listOf("cubic", "bbr")

    /** Current algorithm: the user's stored choice, else whatever the kernel runs now. */
    fun currentTcp(): String {
        val prop = SystemProperties.get(PROP_TCP, "")
        if (prop.isNotEmpty()) return prop
        return FileUtils.readOneLine(TCP_NODE)?.trim()?.takeIf { it.isNotEmpty() } ?: TCP_ALGORITHMS[0]
    }

    /**
     * Store the choice. The app can't write the net sysctl (no CAP_NET_ADMIN), so
     * init.xiaomi_sm8450.rc writes /proc/sys/net/ipv4/tcp_congestion_control as root on
     * this property, both at boot and when it changes.
     */
    fun setTcp(value: String) {
        SystemProperties.set(PROP_TCP, value)
    }
}
