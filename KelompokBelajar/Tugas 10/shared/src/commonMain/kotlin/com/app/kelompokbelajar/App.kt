package com.app.kelompokbelajar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.app.kelompokbelajar.ai.SaranLaporan
import com.app.kelompokbelajar.di.KonfigurasiAplikasi
import com.app.kelompokbelajar.di.dataModule
import com.app.kelompokbelajar.di.uiModule
import com.app.kelompokbelajar.nav.RuteAsisten
import com.app.kelompokbelajar.nav.RuteBeranda
import com.app.kelompokbelajar.nav.RuteDetail
import com.app.kelompokbelajar.nav.RuteForm
import com.app.kelompokbelajar.nav.RuteProfil
import com.app.kelompokbelajar.nav.TAB
import com.app.kelompokbelajar.nav.pindahTab
import com.app.kelompokbelajar.ui.AsistenViewModel
import com.app.kelompokbelajar.ui.DaftarScreen
import com.app.kelompokbelajar.ui.DaftarViewModel
import com.app.kelompokbelajar.ui.DetailViewModel
import com.app.kelompokbelajar.ui.FormKelompokScreen
import com.app.kelompokbelajar.ui.FormKelompokViewModel
import com.app.kelompokbelajar.ui.KepalaAplikasi
import com.app.kelompokbelajar.ui.LayarAsisten
import com.app.kelompokbelajar.ui.LayarDetail
import com.app.kelompokbelajar.ui.LayarProfil
import org.koin.compose.KoinApplication
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.Module
import org.koin.core.parameter.parametersOf

/**
 * Titik awal aplikasi. Modul platform diisi dari titik masuk tiap target
 * (Android, Desktop, iOS) karena isinya berbeda: DriverFactory, PenyediaLokasi,
 * dan kunci API.
 */
@Composable
fun App(modulPlatform: Module) {
    KoinApplication(
        application = {
            modules(dataModule, uiModule, modulPlatform)
        }
    ) {
        MaterialTheme {
            LaporKampusApp()
        }
    }
}

@Composable
private fun LaporKampusApp() {
    val konfigurasi = getKoin().get<KonfigurasiAplikasi>()
    var saranDipakai by remember { mutableStateOf<SaranLaporan?>(null) }
    val nav = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val entry by nav.currentBackStackEntryAsState()
                TAB.forEach { tab ->
                    NavigationBarItem(
                        selected = entry?.destination?.hasRoute(tab.rute::class) == true,
                        onClick = { pindahTab(nav, tab.rute) },
                        icon = { Icon(tab.ikon, contentDescription = null) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            KepalaAplikasi()

            NavHost(
                navController = nav,
                startDestination = RuteBeranda,
                modifier = Modifier.weight(1f)
            ) {
                composable<RuteBeranda> {
                    val vm = koinViewModel<DaftarViewModel>()
                    DaftarScreen(
                        vm = vm,
                        bukaDetail = { id -> nav.navigate(RuteDetail(id)) },
                        bukaForm = { nav.navigate(RuteForm) }
                    )
                }
                composable<RuteDetail> { entry ->
                    val id = entry.toRoute<RuteDetail>().id
                    val vm = koinViewModel<DetailViewModel> { parametersOf(id) }
                    val state by vm.uiState.collectAsState()
                    LayarDetail(
                        state = state,
                        kembali = { nav.popBackStack() },
                        cobaLagi = vm::muat
                    )
                }
                composable<RuteForm> {
                    val vm = koinViewModel<FormKelompokViewModel>()
                    LaunchedEffect(saranDipakai) {
                        saranDipakai?.let { saran ->
                            vm.terapkanSaran(saran)
                            saranDipakai = null
                        }
                    }
                    FormKelompokScreen(
                        selesai = { nav.popBackStack() },
                        vm = vm
                    )
                }
                composable<RuteAsisten> {
                    val vm = koinViewModel<AsistenViewModel>()
                    LayarAsisten(
                        vm = vm,
                        memakaiPalsu = konfigurasi.kunciGemini.isBlank(),
                        onPakaiSaran = { saran ->
                            saranDipakai = saran
                            nav.navigate(RuteForm)
                        },
                        onIsiManual = { nav.navigate(RuteForm) }
                    )
                }
                composable<RuteProfil> {
                    LayarProfil()
                }
            }
        }
    }
}
