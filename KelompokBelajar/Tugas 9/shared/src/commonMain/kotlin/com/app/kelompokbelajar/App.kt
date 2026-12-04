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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.app.kelompokbelajar.ai.AsistenGemini
import com.app.kelompokbelajar.ai.AsistenLaporan
import com.app.kelompokbelajar.ai.AsistenPalsu
import com.app.kelompokbelajar.ai.SaranLaporan
import com.app.kelompokbelajar.ai.buatClientGemini
import com.app.kelompokbelajar.data.DriverFactory
import com.app.kelompokbelajar.data.KelompokApi
import com.app.kelompokbelajar.data.SumberKelompokOffline
import com.app.kelompokbelajar.data.buatClient
import com.app.kelompokbelajar.db.KelompokBelajarDb
import com.app.kelompokbelajar.nav.RuteAsisten
import com.app.kelompokbelajar.nav.RuteBeranda
import com.app.kelompokbelajar.nav.RuteDetail
import com.app.kelompokbelajar.nav.RuteForm
import com.app.kelompokbelajar.nav.RuteProfil
import com.app.kelompokbelajar.nav.TAB
import com.app.kelompokbelajar.nav.pindahTab
import com.app.kelompokbelajar.platform.PenyediaLokasi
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

@Composable
fun App(
    driverFactory: DriverFactory,
    penyediaLokasi: PenyediaLokasi,
    kunciGemini: String
) {
    MaterialTheme {
        val client = remember { buatClient() }
        val clientGemini = remember { buatClientGemini() }
        DisposableEffect(client, clientGemini) {
            onDispose {
                client.close()
                clientGemini.close()
            }
        }
        val db = remember(driverFactory) { KelompokBelajarDb(driverFactory.createDriver()) }
        val sumber = remember(client, db) {
            SumberKelompokOffline(db, KelompokApi(client))
        }
        val asisten: AsistenLaporan = remember(kunciGemini, clientGemini) {
            if (kunciGemini.isBlank()) AsistenPalsu()
            else AsistenGemini(clientGemini, kunciGemini)
        }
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
                        val vm = viewModel { DaftarViewModel(sumber) }
                        DaftarScreen(
                            vm = vm,
                            bukaDetail = { id -> nav.navigate(RuteDetail(id)) },
                            bukaForm = { nav.navigate(RuteForm) }
                        )
                    }
                    composable<RuteDetail> { entry ->
                        val id = entry.toRoute<RuteDetail>().id
                        val vm = viewModel(key = "detail-$id") {
                            DetailViewModel(id, sumber)
                        }
                        val state by vm.uiState.collectAsState()
                        LayarDetail(
                            state = state,
                            kembali = { nav.popBackStack() },
                            cobaLagi = vm::muat
                        )
                    }
                    composable<RuteForm> {
                        val vm = viewModel {
                            FormKelompokViewModel(sumber, db.drafQueries, penyediaLokasi)
                        }
                        LaunchedEffect(saranDipakai) {
                            saranDipakai?.let { saran ->
                                vm.terapkanSaran(saran)
                                saranDipakai = null
                            }
                        }
                        FormKelompokScreen(
                            vm = vm,
                            selesai = { nav.popBackStack() }
                        )
                    }
                    composable<RuteAsisten> {
                        val vm = viewModel { AsistenViewModel(asisten) }
                        LayarAsisten(
                            vm = vm,
                            memakaiPalsu = kunciGemini.isBlank(),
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
}
