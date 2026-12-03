package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppProjectEntity
import com.example.data.ProjectRepository
import com.example.model.TargetPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: ProjectRepository
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow<TargetPlatform?>(null)
    val selectedFilter: StateFlow<TargetPlatform?> = _selectedFilter.asStateFlow()

    val allProjects: StateFlow<List<AppProjectEntity>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredProjects: StateFlow<List<AppProjectEntity>> = combine(
        repository.allProjects,
        _selectedFilter
    ) { list, filter ->
        if (filter == null) list else list.filter { it.targetPlatform == filter.id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setFilter(platform: TargetPlatform?) {
        _selectedFilter.value = platform
    }

    suspend fun persistPickedIcon(uri: Uri): String? = repository.persistPickedIcon(uri)

    fun createProject(
        name: String,
        packageName: String,
        platform: TargetPlatform,
        iconPath: String?,
        blueprint: com.example.model.AppBlueprint = com.example.model.AppBlueprint.BLANK,
        onCreated: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val id = repository.createProject(name, packageName, platform, iconPath, blueprint)
            onCreated(id)
        }
    }

    fun deleteProject(id: Long) {
        viewModelScope.launch {
            repository.deleteProject(id)
        }
    }

    class Factory(private val repository: ProjectRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository) as T
        }
    }
}
