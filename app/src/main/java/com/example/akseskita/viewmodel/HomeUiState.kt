package com.example.akseskita.viewmodel

import com.example.akseskita.model.Place
import com.example.akseskita.model.CommunityOverview

data class HomeUiState(
    val places: List<Place> = emptyList(),
    val communities: List<CommunityOverview> = emptyList(),
    val placesLoading: Boolean = true,
    val communitiesLoading: Boolean = true,
    val placesError: Boolean = false,
    val communitiesError: Boolean = false
)
