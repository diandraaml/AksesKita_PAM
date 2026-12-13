package com.example.akseskita.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.akseskita.model.CommunityQuery
import com.example.akseskita.model.PlaceQuery
import com.example.akseskita.repository.CommunityRepository
import com.example.akseskita.repository.PlaceRepositoryProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {
    private val places = PlaceRepositoryProvider.repository
    private val communities = CommunityRepository()
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()
    private var placesJob: Job? = null
    private var communitiesJob: Job? = null

    fun refresh() {
        loadPlaces()
        loadCommunities()
    }

    fun loadPlaces() {
        placesJob?.cancel()
        placesJob = viewModelScope.launch {
            _uiState.update { it.copy(placesLoading = true, placesError = false) }
            try {
                val data = places.getPlaces(PlaceQuery(), 0, 6).getOrThrow().items
                _uiState.update { it.copy(places = data, placesLoading = false) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                _uiState.update { it.copy(placesLoading = false, placesError = true) }
            }
        }
    }

    fun loadCommunities() {
        communitiesJob?.cancel()
        communitiesJob = viewModelScope.launch {
            _uiState.update { it.copy(communitiesLoading = true, communitiesError = false) }
            try {
                val data = communities.list(CommunityQuery(mine = false), 0).take(3)
                _uiState.update { it.copy(communities = data, communitiesLoading = false) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                _uiState.update { it.copy(communitiesLoading = false, communitiesError = true) }
            }
        }
    }
}
