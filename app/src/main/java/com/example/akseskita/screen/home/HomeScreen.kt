package com.example.akseskita.screen.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.akseskita.components.AppLogo
import com.example.akseskita.components.PlaceImage
import com.example.akseskita.components.CommunityAvatar
import com.example.akseskita.model.Place
import com.example.akseskita.model.PlaceCategory
import com.example.akseskita.model.CommunityOverview
import com.example.akseskita.model.communityCategories
import com.example.akseskita.ui.theme.*
import com.example.akseskita.viewmodel.AuthViewModel
import com.example.akseskita.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    viewModel: AuthViewModel,
    onExplore: () -> Unit,
    onAddPlace: () -> Unit,
    onCommunities: () -> Unit,
    onProfile: () -> Unit,
    onPlaceClick: (String) -> Unit,
    onCommunityClick: (String) -> Unit,
    homeViewModel: HomeViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val auth by viewModel.uiState.collectAsStateWithLifecycle()
    val state by homeViewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(auth.user?.id) {
        if (auth.user != null) homeViewModel.refresh()
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AkBackground),
        contentPadding = PaddingValues(horizontal = Dimens.ScreenPadding, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                AppLogo(size = 40.dp)
                Spacer(Modifier.width(10.dp))
                Text("AksesKita", style = MaterialTheme.typography.titleLarge, color = AkPrimary)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = homeViewModel::refresh) {
                    Icon(Icons.Outlined.Refresh, "Muat ulang beranda", tint = AkPrimary)
                }
                IconButton(onClick = onProfile) {
                    Icon(Icons.Outlined.Person, "Buka profil", tint = AkPrimary)
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(if (auth.user?.firstName.isNullOrBlank()) "Halo!" else "Halo, ${auth.user?.firstName}!",
                    style = MaterialTheme.typography.headlineMedium, color = AkTextPrimary,
                    modifier = Modifier.semantics { heading() })
                Text("Temukan ruang yang lebih inklusif hari ini.", color = AkTextSecondary,
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
        item {
            Surface(shape = RoundedCornerShape(20.dp), color = AkPrimary) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Ruang untuk Semua", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Text("Jelajahi tempat, berbagi pengalaman, dan tumbuh bersama komunitas inklusif.",
                        color = Color.White, style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = onExplore, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = AkPrimary)) {
                        Text("Jelajahi sekarang")
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Akses Cepat", style = MaterialTheme.typography.titleMedium, color = AkTextPrimary,
                    modifier = Modifier.semantics { heading() })
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Shortcut("Cari Tempat", Icons.Outlined.Explore, onExplore, Modifier.weight(1f))
                    Shortcut("Tambah Tempat", Icons.Outlined.AddCircle, onAddPlace, Modifier.weight(1f))
                    Shortcut("Komunitas", Icons.Outlined.Groups, onCommunities, Modifier.weight(1f))
                }
            }
        }
        item { SectionTitle("Tempat Terbaru", onExplore) }
        item {
            when {
                state.placesLoading && state.places.isEmpty() -> HomeLoading()
                state.placesError && state.places.isEmpty() -> HomeNotice("Gagal memuat tempat.", "Coba lagi", homeViewModel::loadPlaces)
                state.places.isEmpty() -> HomeNotice("Belum ada tempat tersedia.", "Tambah tempat", onAddPlace)
                else -> LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.places, key = { it.id }) { place ->
                        HomePlaceCard(place) { onPlaceClick(place.id) }
                    }
                }
            }
        }
        if (state.placesError && state.places.isNotEmpty()) item {
            HomeNotice("Data tempat belum berhasil diperbarui.", "Coba lagi", homeViewModel::loadPlaces)
        }
        item { SectionTitle("Jelajahi Komunitas", onCommunities) }
        when {
            state.communitiesLoading && state.communities.isEmpty() -> item { HomeLoading() }
            state.communitiesError && state.communities.isEmpty() -> item {
                HomeNotice("Gagal memuat komunitas.", "Coba lagi", homeViewModel::loadCommunities)
            }
            state.communities.isEmpty() -> item {
                HomeNotice("Tidak ada komunitas baru untuk dijelajahi.", "Buka komunitas", onCommunities)
            }
            else -> items(state.communities, key = { it.id }) { community ->
                HomeCommunityCard(community) { onCommunityClick(community.id) }
            }
        }
        if (state.communitiesError && state.communities.isNotEmpty()) item {
            HomeNotice("Data komunitas belum berhasil diperbarui.", "Coba lagi", homeViewModel::loadCommunities)
        }
    }
}

@Composable
private fun SectionTitle(label: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleMedium, color = AkTextPrimary)
        TextButton(onClick = onClick) { Text("Lihat semua", color = AkPrimary) }
    }
}

@Composable
private fun Shortcut(label: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier) {
    Surface(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(14.dp),
        color = AkSurface, border = BorderStroke(1.dp, AkBorder)) {
        Column(Modifier.padding(horizontal = 6.dp, vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(shape = RoundedCornerShape(12.dp), color = AkPrimaryLight) {
                Icon(icon, null, Modifier.padding(10.dp).size(24.dp), tint = AkPrimary)
            }
            Text(label, textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium, color = AkTextPrimary)
        }
    }
}

@Composable
private fun HomePlaceCard(place: Place, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = Modifier.width(200.dp), shape = RoundedCornerShape(14.dp),
        color = AkSurface, border = BorderStroke(1.dp, AkBorder)) {
        Column {
            PlaceImage(place.imageUrl, null, Modifier.fillMaxWidth().height(112.dp))
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(PlaceCategory.labelOf(place.category), style = MaterialTheme.typography.labelMedium, color = AkPrimary)
                Text(place.name, style = MaterialTheme.typography.titleSmall, color = AkTextPrimary,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(place.address, style = MaterialTheme.typography.bodySmall, color = AkTextSecondary,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun HomeCommunityCard(community: CommunityOverview, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
        color = AkSurface, border = BorderStroke(1.dp, AkBorder)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CommunityAvatar(community.imageUrl, community.name)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(community.name, style = MaterialTheme.typography.titleSmall, color = AkTextPrimary)
                Text(communityCategories[community.category] ?: community.category,
                    style = MaterialTheme.typography.labelMedium, color = AkPrimary)
                Text("${community.memberCount} anggota", style = MaterialTheme.typography.bodySmall, color = AkTextSecondary)
            }
            Icon(Icons.Outlined.ChevronRight, null, tint = AkTextSecondary)
        }
    }
}

@Composable
private fun HomeLoading() {
    Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = AkPrimary, modifier = Modifier.size(28.dp))
    }
}

@Composable
private fun HomeNotice(message: String, action: String, onClick: () -> Unit) {
    Surface(shape = RoundedCornerShape(14.dp), color = AkSurface, border = BorderStroke(1.dp, AkBorder)) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Text(message, color = AkTextSecondary, style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onClick) { Text(action, color = AkPrimary) }
        }
    }
}
