package com.app.kelompokbelajar.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import com.app.kelompokbelajar.model.Status
import com.app.kelompokbelajar.platform.PenyediaLokasiPalsu
import com.app.kelompokbelajar.uji.AsistenLangsung
import com.app.kelompokbelajar.uji.PenyimpanDrafUji
import com.app.kelompokbelajar.uji.SumberUji
import com.app.kelompokbelajar.uji.contohDraf
import com.app.kelompokbelajar.uji.contohKelompok
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Uji UI memakai Compose test. Setiap uji menekan atau mengisi komponen
 * sungguhan, bukan memanggil ViewModel langsung.
 */
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class LayarUiTest {

    @BeforeTest
    fun sebelum() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun sesudah() {
        Dispatchers.resetMain()
    }

    @Test
    fun formTombolSimpanMengikutiValidasi() = runComposeUiTest {
        val viewModel = FormKelompokViewModel(
            sumber = SumberUji(),
            draf = PenyimpanDrafUji(contohDraf()),
            penyediaLokasi = PenyediaLokasiPalsu()
        )
        setContent {
            MaterialTheme {
                FormKelompokScreen(selesai = {}, vm = viewModel)
            }
        }

        onNodeWithTag("tombolSimpan").assertIsEnabled()

        onNodeWithTag("kolomNama").performTextClearance()
        onNodeWithTag("tombolSimpan").assertIsNotEnabled()
    }

    @Test
    fun daftarMenampilkanJumlahAktifDanMembukaDetail() = runComposeUiTest {
        var dibuka: Int? = null
        val state = DaftarUiState(
            kelompok = listOf(
                contohKelompok(1, nama = "Belajar ASD"),
                contohKelompok(
                    2,
                    status = Status.Selesai("Materi selesai"),
                    nama = "Kelompok Selesai"
                )
            ),
            memuat = false
        )
        setContent {
            MaterialTheme {
                LayarDaftar(
                    state = state,
                    bukaDetail = { dibuka = it },
                    bukaForm = {},
                    cobaLagi = {}
                )
            }
        }

        onNodeWithText("1 kelompok aktif").assertIsDisplayed()
        onNodeWithText("Belajar ASD").performClick()

        assertEquals(1, dibuka)
    }

    @Test
    fun asistenTombolAktifSetelahDeskripsiDiisi() = runComposeUiTest {
        val viewModel = AsistenViewModel(AsistenLangsung())
        setContent {
            MaterialTheme {
                LayarAsisten(
                    memakaiPalsu = false,
                    onPakaiSaran = {},
                    onIsiManual = {},
                    vm = viewModel
                )
            }
        }

        onNodeWithTag("tombolMintaSaran").assertIsNotEnabled()

        onNodeWithTag("deskripsiAsisten").performTextInput("butuh teman belajar ASD")
        onNodeWithTag("tombolMintaSaran").assertIsEnabled()
    }

    @Test
    fun detailMenampilkanDataKelompok() = runComposeUiTest {
        setContent {
            MaterialTheme {
                LayarDetail(
                    state = DetailUiState.Ada(contohKelompok(1, nama = "Belajar ASD")),
                    kembali = {},
                    cobaLagi = {}
                )
            }
        }

        onNodeWithText("Belajar ASD").assertIsDisplayed()
        onNodeWithText("Lokasi: GKU 1").assertIsDisplayed()
    }
}
