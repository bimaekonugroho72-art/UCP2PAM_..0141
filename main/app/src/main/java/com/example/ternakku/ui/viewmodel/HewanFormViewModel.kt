package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.Resource
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanFormUiState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia",
    val isLoading: Boolean = false,   // memuat data saat edit
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false
)

class HewanFormViewModel(private val repository: HewanRepository) : ViewModel() {

    private val _state = MutableStateFlow(HewanFormUiState())
    val state: StateFlow<HewanFormUiState> = _state.asStateFlow()

    private var loadedId: Int? = null

    /** Dipanggil saat mode edit; id = -1 berarti mode tambah. */
    fun load(id: Int) {
        if (id == -1 || loadedId == id) return
        loadedId = id
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            when (val r = repository.getById(id)) {
                is Resource.Success -> _state.update {
                    it.copy(
                        isLoading = false,
                        nama = r.data.nama,
                        jenis = r.data.jenis,
                        tanggalLahir = r.data.tanggalLahir.orEmpty().take(10),
                        harga = r.data.harga.toString(),
                        status = r.data.status
                    )
                }
                is Resource.Error -> {
                    loadedId = null
                    _state.update { it.copy(isLoading = false, errorMessage = r.message) }
                }
            }
        }
    }

    fun onNamaChange(v: String) = _state.update { it.copy(nama = v, errorMessage = null) }
    fun onJenisChange(v: String) = _state.update { it.copy(jenis = v, errorMessage = null) }
    fun onTanggalChange(v: String) = _state.update { it.copy(tanggalLahir = v, errorMessage = null) }
    fun onHargaChange(v: String) = _state.update { it.copy(harga = v.filter(Char::isDigit), errorMessage = null) }
    fun onStatusChange(v: String) = _state.update { it.copy(status = v) }

    fun save(id: Int) {
        val s = _state.value
        val hargaInt = s.harga.toIntOrNull()
        val error = when {
            s.nama.isBlank() -> "Nama hewan wajib diisi"
            s.jenis.isBlank() -> "Jenis hewan wajib diisi"
            hargaInt == null || hargaInt <= 0 -> "Harga harus berupa angka lebih dari 0"
            else -> null
        }
        if (error != null) {
            _state.update { it.copy(errorMessage = error) }
            return
        }
        val request = HewanRequest(
            nama = s.nama.trim(),
            jenis = s.jenis.trim(),
            tanggalLahir = s.tanggalLahir.ifBlank { null },
            harga = hargaInt!!,
            status = s.status
        )
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, errorMessage = null) }
            val result = if (id == -1) repository.create(request) else repository.update(id, request)
            when (result) {
                is Resource.Success -> _state.update { it.copy(isSaving = false, isSaved = true) }
                is Resource.Error -> _state.update { it.copy(isSaving = false, errorMessage = result.message) }
            }
        }
    }
}
