package com.victorious.akbaracademy.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.victorious.akbaracademy.ui.screens.HomeScreen
import com.victorious.akbaracademy.ui.screens.LearnScreen
import com.victorious.akbaracademy.ui.screens.QiblaScreen
import com.victorious.akbaracademy.ui.screens.QuranScreen
import com.victorious.akbaracademy.ui.screens.SettingsScreen
import com.victorious.akbaracademy.ui.screens.SourcesScreen
import com.victorious.akbaracademy.ui.theme.Cyan
import com.victorious.akbaracademy.ui.theme.NeonGreen
import com.victorious.akbaracademy.ui.theme.Muted
import com.victorious.akbaracademy.ui.theme.NightLine
import com.victorious.akbaracademy.ui.theme.NightRaised

private enum class Tab(val label: String, val icon: ImageVector) {
    TODAY("Today", Icons.Filled.Home),
    QURAN("Quran", QuranIcon),
    LEARN("Learn", Icons.Filled.Edit),
    QIBLA("Qibla", Icons.Filled.Place),
    SETTINGS("Settings", Icons.Filled.Settings),
    SOURCES("Sources", Icons.Filled.Info),
}

@Composable
fun AkbarApp(vm: MainViewModel = viewModel(), quranVm: QuranViewModel = viewModel(), learnVm: LearnViewModel = viewModel()) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val locating by vm.locating.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOfTab() }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            vm.clearMessage()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            NavigationBar(containerColor = NightRaised) {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Icon(t.icon, contentDescription = t.label) },
                        label = { Text(t.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonGreen,
                            selectedTextColor = NeonGreen,
                            indicatorColor = NightLine,
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            val s = settings
            if (s == null) {
                CircularProgressIndicator(color = Cyan, modifier = Modifier.align(Alignment.Center))
            } else {
                when (tab) {
                    Tab.TODAY -> HomeScreen(
                        s,
                        onSetLocation = { tab = Tab.SETTINGS },
                        book = quranVm.book.collectAsStateWithLifecycle().value,
                        medina = learnVm.medina.collectAsStateWithLifecycle().value,
                    )
                    Tab.QURAN -> QuranScreen(quranVm)
                    Tab.LEARN -> LearnScreen(learnVm, quranVm.book.collectAsStateWithLifecycle().value)
                    Tab.QIBLA -> QiblaScreen(s, onSetLocation = { tab = Tab.SETTINGS })
                    Tab.SETTINGS -> SettingsScreen(s, vm, locating)
                    Tab.SOURCES -> SourcesScreen()
                }
            }
        }
    }
}

private fun mutableStateOfTab() = androidx.compose.runtime.mutableStateOf(Tab.TODAY)
