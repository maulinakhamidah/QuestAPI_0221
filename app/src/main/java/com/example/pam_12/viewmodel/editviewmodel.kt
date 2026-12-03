package com.example.pam_12.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pam_12.modeldata.DetailSiswa
import com.example.pam_12.modeldata.UIStateSiswa
import com.example.pam_12.modeldata.toDataSiswa
import com.example.pam_12.modeldata.toUIStateSiswa
import com.example.pam_12.repositori.RepositoryDataSiswa
import com.example.pam_12.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch
import retrofit2.Response

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataSiswa: RepositoryDataSiswa
) : ViewModel() {

    private val idSiswa: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        viewModelScope.launch {
            try {
                uiStateSiswa = repositoryDataSiswa.getSatuSiswa(idSiswa)
                    .toUIStateSiswa(isEntryValid = true)
                errorMessage = null
            } catch (e: Exception) {
                errorMessage = "Gagal memuat data: ${e.message}"
            }
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        errorMessage = null
        uiStateSiswa = UIStateSiswa(
            detailSiswa = detailSiswa,
            isEntryValid = validasiInput(detailSiswa)
        )
    }

    private fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa): Boolean {
        return with(uiState) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }
}
