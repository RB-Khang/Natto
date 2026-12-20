package dev.natto.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/**
 * The four tabs (2026-12-20 refocus): Đọc (reading, chapters with an end) · Hợp âm (chords →
 * arpeggios) · Modes · Luyện tai (sight-singing / ear). No daily session, no review schedule.
 */
enum class Tab(val label: S, val icon: Int) {
    READ(S.TAB_READ, R.drawable.ic_tab_pieces),
    CHORDS(S.TAB_CHORDS, R.drawable.ic_tab_chords),
    MODES(S.TAB_MODES, R.drawable.ic_tab_modes),
    EAR(S.TAB_EAR, R.drawable.ic_tab_ear),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NattoApp(
    sound: dev.natto.app.audio.Sound = dev.natto.app.audio.SilentSound(),
    store: StateStore = androidx.compose.runtime.remember { StateStore(null) },
) {
    val lang = store.state.value.language
    var tab by rememberSaveable { mutableStateOf(Tab.READ) }
    NattoTheme {
        CompositionLocalProvider(LocalLang provides lang, LocalSound provides sound, LocalStore provides store) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Ink.paper,
                topBar = {
                    CenterAlignedTopAppBar(
                        title = { Text(t(tab.label), style = androidx.compose.material3.MaterialTheme.typography.titleLarge) },
                        actions = {
                            // VI / EN: shows the language you switch TO; the description says what it does.
                            val desc = t(S.LANG_SWITCH)
                            TextButton(onClick = { store.update { it.copy(lang = (if (lang == Lang.VI) Lang.EN else Lang.VI).name) } },
                                modifier = Modifier.semantics { contentDescription = desc }) {
                                Text(if (lang == Lang.VI) "EN" else "VI", color = Ink.persimmon)
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Ink.paper),
                    )
                },
                bottomBar = {
                    NavigationBar(containerColor = Ink.paperDeep) {
                        Tab.entries.forEach { tb ->
                            NavigationBarItem(
                                selected = tab == tb,
                                onClick = { if (tab != tb) sound.stop(); tab = tb },
                                icon = { Icon(painterResource(tb.icon), contentDescription = null) },
                                label = { Text(t(tb.label)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Ink.persimmonDeep, selectedTextColor = Ink.persimmonDeep,
                                    indicatorColor = Ink.persimmonTint, unselectedIconColor = Ink.muted, unselectedTextColor = Ink.muted,
                                ),
                            )
                        }
                    }
                },
            ) { inner ->
                Box(Modifier.padding(inner).fillMaxSize()) {
                    when (tab) {
                        Tab.READ -> ReadingHome()
                        Tab.CHORDS -> TheoryScreen()
                        Tab.MODES -> ModesScreen()
                        Tab.EAR -> EarScreen()
                    }
                }
            }
        }
    }
}

private fun <T> mutableStateOf(v: T) = androidx.compose.runtime.mutableStateOf(v)
