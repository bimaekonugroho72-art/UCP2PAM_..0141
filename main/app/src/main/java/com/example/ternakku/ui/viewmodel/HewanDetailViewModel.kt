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

data class HewanDetailUiState(
    val isLoading: Boolean = false,
    val hewan: Hewan? = null,
    val errorMessage: String? = null,
    val isDeleting: Boolean = false,
    val isDeleted: Boolean = false
)

class HewanDetailViewModel(private val repository: HewanRepository) : ViewModel() {

    private val _state = MutableStateFlow(HewanDetailUiState())
    val state: StateFlow<HewanDetailUiState> = _state.asStateFlow()

    fun load(id: Int) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = it.hewan == null, errorMessage = null) }
            when (val r = repository.getById(id)) {
                is Resource.Success -> _state.update { it.copy(isLoading = false, hewan = r.data) }
                is Resource.Error -> _state.update { it.copy(isLoading = false, errorMessage = r.message) }
            }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            _state.update { it.copy(isDeleting = true, errorMessage = null) }
            when (val r = repository.delete(id)) {
                is Resource.Success -> _state.update { it.copy(isDeleting = false, isDeleted = true) }
                is Resource.Error -> _state.update { it.copy(isDeleting = false, errorMessage = r.message) }
            }
        }
    }
}
