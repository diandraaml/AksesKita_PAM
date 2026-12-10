package com.example.akseskita.screen.place

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.akseskita.viewmodel.PlaceFormViewModel

/** Form tambah tempat + upload foto ke Supabase Storage (Anggota 1). */
@Composable
fun AddPlaceScreen(
    onBack: () -> Unit,
    onPlaceSaved: (placeId: String) -> Unit = { onBack() },
    viewModel: PlaceFormViewModel = viewModel(factory = PlaceFormViewModel.factory(placeId = null))
) {
    PlaceFormScreen(
        title = "Tambah Tempat",
        subtitle = "Bagikan informasi aksesibilitas tempat umum agar orang lain dapat merencanakan kunjungan dengan lebih tenang.",
        submitLabel = "Simpan tempat",
        successMessage = "Tempat berhasil ditambahkan.",
        viewModel = viewModel,
        onBack = onBack,
        onSaved = onPlaceSaved
    )
}
