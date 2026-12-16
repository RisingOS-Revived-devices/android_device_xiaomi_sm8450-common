/*
 * Copyright (C) 2026 acerhizmq
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource

import org.lineageos.settings.R
import org.lineageos.settings.network.NetworkUtils
import org.lineageos.settings.ui.components.ChipGroupCard
import org.lineageos.settings.ui.components.NoteText
import org.lineageos.settings.ui.components.PartsPage

@Composable
fun NetworkScreen(onBack: () -> Unit) {
    val algos = NetworkUtils.TCP_ALGORITHMS
    var tcp by remember { mutableStateOf(NetworkUtils.currentTcp()) }
    PartsPage(stringResource(R.string.network_title), onBack) {
        item {
            ChipGroupCard(
                stringResource(R.string.network_tcp_congestion),
                algos,
                algos.indexOf(tcp).coerceAtLeast(0),
            ) {
                tcp = algos[it]
                NetworkUtils.setTcp(algos[it])
            }
        }
        item { NoteText(stringResource(R.string.network_note)) }
    }
}
