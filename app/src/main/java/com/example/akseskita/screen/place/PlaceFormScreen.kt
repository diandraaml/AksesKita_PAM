package com.example.akseskita.screen.place

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.akseskita.components.ErrorState
import com.example.akseskita.components.LoadingState
import com.example.akseskita.components.PlaceFormActions
import com.example.akseskita.components.PlaceFormContent
import com.example.akseskita.ui.theme.AkBackground
import com.example.akseskita.ui.theme.AkTextSecondary
import com.example.akseskita.ui.theme.Dimens
import com.example.akseskita.viewmodel.PlaceFormViewModel

/**
 * Kerangka bersama halaman Tambah dan Edit Tempat: Photo Picker, event sukses, dan
 * pemblokiran tombol kembali selama proses simpan (mencegah file yatim / submit ganda).
 */
@Composable
internal fun PlaceFormScreen(
    title: String,
    subtitle: String,
    submitLabel: String,
    successMessage: String,
    viewModel: PlaceFormViewModel,
    onBack: () -> Unit,
    onSaved: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val currentOnSaved by rememberUpdatedState(onSaved)

    // Android Photo Picker: tidak memerlukan izin penyimpanan.
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> viewModel.onImagePicked(uri) }

    LaunchedEffect(state.savedPlaceId) {
        val id = state.savedPlaceId ?: return@LaunchedEffect
        Toast.makeText(context, successMessage, Toast.LENGTH_SHORT).show()
        viewModel.onSavedHandled()
        currentOnSaved(id)
    }

    // Selama menyimpan, tombol kembali sistem tidak menutup halaman.
    BackHandler(enabled = state.isSubmitting) { }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AkBackground)
    ) {
        PlaceTopBar(title = title, onBack = onBack, backEnabled = !state.isSubmitting)

        when {
            state.isLoadingInitial -> LoadingState(message = "Memuat data tempat…")
            state.loadError != null -> ErrorState(
                title = "Form tidak dapat dibuka",
                message = state.loadError ?: "",
                onRetry = viewModel::retryLoad
            )
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Dimens.ScreenPadding)
                    .padding(bottom = Dimens.SpaceXxl)
            ) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AkTextSecondary,
                    modifier = Modifier.padding(bottom = Dimens.SpaceLg)
                )
                PlaceFormContent(
                    state = state,
                    submitLabel = submitLabel,
                    actions = PlaceFormActions(
                        onPickImage = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onClearNewImage = viewModel::onImageCleared,
                        onNameChange = viewModel::onNameChange,
                        onCategoryChange = viewModel::onCategoryChange,
                        onAddressChange = viewModel::onAddressChange,
                        onDescriptionChange = viewModel::onDescriptionChange,
                        onFacilityChange = viewModel::onFacilityChange,
                        onNotesChange = viewModel::onNotesChange,
                        onSubmit = viewModel::submit
                    )
                )
            }
        }
    }
}
