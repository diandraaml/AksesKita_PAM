package com.example.akseskita.screen.place

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.akseskita.viewmodel.PlaceFormViewModel

/**
 * Form edit tempat (hanya pembuat data). Otorisasi sebenarnya dijamin policy RLS
 * "places_update_own"; pemeriksaan di ViewModel hanya untuk pesan yang jelas di UI.
 */
@Composable
fun EditPlaceScreen(
    placeId: String,
    onBack: () -> Unit,
    onPlaceSaved: (placeId: String) -> Unit = { onBack() },
    viewModel: PlaceFormViewModel = viewModel(factory = PlaceFormViewModel.factory(placeId = placeId))
) {
    PlaceFormScreen(
        title = "Edit Tempat",
        subtitle = "Perbarui informasi tempat sesuai kondisi terbaru di lokasi.",
        submitLabel = "Simpan perubahan",
        successMessage = "Perubahan berhasil disimpan.",
        viewModel = viewModel,
        onBack = onBack,
        onSaved = onPlaceSaved
    )
}
