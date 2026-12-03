package com.example.pam_12.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.pam_12.modeldata.DetailSiswa
import com.example.pam_12.modeldata.UIStateSiswa
import com.example.pam_12.modeldata.toDataSiswa
import com.example.pam_12.repositori.RepositoryDataSiswa

class EntryViewModel(private val repositoryDataSiswa: RepositoryDataSiswa) : ViewModel() {
    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa): Boolean {
        return with(uiState) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        errorMessage = null
        uiStateSiswa = UIStateSiswa(
            detailSiswa = detailSiswa,
            isEntryValid = validasiInput(detailSiswa)
        )
    }

    suspend fun insertSiswa(): Boolean {
        if (!validasiInput()) return false
        return try {
            val response = repositoryDataSiswa.postDataSiswa(uiStateSiswa.detailSiswa.toDataSiswa())
            if (response.isSuccessful) {
                errorMessage = null
                true
            } else {
                errorMessage = "Gagal menyimpan data (HTTP ${response.code()})"
                false
            }
        } catch (e: Exception) {
            errorMessage = "Gagal terhubung ke server: ${e.message}"
            false
        }
    }
}
