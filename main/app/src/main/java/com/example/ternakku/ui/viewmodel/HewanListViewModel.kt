package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.remote.Resource
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class StatusFilter(val label: String, val value: String?) {
    SEMUA("Semua", null),
    TERSEDIA("Tersedia", "tersedia"),
    TERJUAL("Terjual", "terjual")
}

data class HewanListUiState(
    val isLoading: Boolean = false,
    val items: List<Hewan> = emptyList(),
    val errorMessage: String? = null,
    val query: String = "",
    val filter: StatusFilter = StatusFilter.SEMUA,
    val message: String? = null // pesan sekali tampil (snackbar)
) {
    /** Search (nama/jenis) + filter status dilakukan di sisi klien agar responsif. */
    val visibleItems: List<Hewan>
        get() = items.filter { h ->
            val q = query.trim()
            val matchQuery = q.isEmpty() ||
                h.nama.contains(q, ignoreCase = true) ||
                h.jenis.contains(q, ignoreCase = true)
            val matchStatus = filter.value == null || h.status.equals(filter.value, ignoreCase = true)
            matchQuery && matchStatus
        }
}

class HewanListViewModel(private val repository: HewanRepository) : ViewModel() {

    private val _state = MutableStateFlow(HewanListUiState())
    val state: StateFlow<HewanListUiState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            when (val r = repository.getAll()) {
                is Resource.Success -> _state.update { it.copy(isLoading = false, items = r.data) }
                is Resource.Error -> _state.update { it.copy(isLoading = false, errorMessage = r.message) }
            }
        }
    }

    fun onQueryChange(value: String) = _state.update { it.copy(query = value) }
    fun onFilterChange(value: StatusFilter) = _state.update { it.copy(filter = value) }

    fun delete(id: Int) {
        viewModelScope.launch {
            when (val r = repository.delete(id)) {
                is Resource.Success -> {
                    _state.update { s -> s.copy(items = s.items.filterNot { it.id == id }, message = r.data) }
                }
                is Resource.Error -> _state.update { it.copy(message = r.message) }
            }
        }
    }

    fun consumeMessage() = _state.update { it.copy(message = null) }
}
