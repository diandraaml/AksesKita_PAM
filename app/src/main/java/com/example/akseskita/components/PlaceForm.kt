package com.example.akseskita.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.akseskita.model.FacilityType
import com.example.akseskita.model.PlaceCategory
import com.example.akseskita.ui.theme.AkBorder
import com.example.akseskita.ui.theme.AkBorderStrong
import com.example.akseskita.ui.theme.AkError
import com.example.akseskita.ui.theme.AkPrimary
import com.example.akseskita.ui.theme.AkPrimaryDark
import com.example.akseskita.ui.theme.AkSurface
import com.example.akseskita.ui.theme.AkSurfaceMuted
import com.example.akseskita.ui.theme.AkTextPrimary
import com.example.akseskita.ui.theme.AkTextSecondary
import com.example.akseskita.ui.theme.Dimens
import com.example.akseskita.viewmodel.PlaceFormUiState
import com.example.akseskita.viewmodel.PlaceFormValidator

/** Kumpulan callback form agar parameter Composable tetap ringkas. */
data class PlaceFormActions(
    val onPickImage: () -> Unit,
    val onClearNewImage: () -> Unit,
    val onNameChange: (String) -> Unit,
    val onCategoryChange: (PlaceCategory) -> Unit,
    val onAddressChange: (String) -> Unit,
    val onDescriptionChange: (String) -> Unit,
    val onFacilityChange: (FacilityType, Boolean?) -> Unit,
    val onNotesChange: (String) -> Unit,
    val onSubmit: () -> Unit
)

/**
 * Isi form tempat (dipakai halaman Tambah dan Edit). Tanpa scroll container sendiri:
 * pemanggil membungkusnya dengan Column + verticalScroll.
 */
@Composable
fun PlaceFormContent(
    state: PlaceFormUiState,
    submitLabel: String,
    actions: PlaceFormActions,
    modifier: Modifier = Modifier
) {
    val enabled = state.isFormEnabled
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Dimens.SpaceLg)) {
        Text(
            text = "Kolom bertanda * wajib diisi.",
            style = MaterialTheme.typography.bodySmall,
            color = AkTextSecondary
        )

        PlaceImagePicker(
            selectedImageUri = state.selectedImageUri,
            existingImageUrl = state.existingImageUrl,
            isChecking = state.isCheckingImage,
            errorMessage = state.fieldErrors.image,
            enabled = enabled,
            onPickImage = actions.onPickImage,
            onClearNewImage = actions.onClearNewImage
        )

        CustomTextField(
            value = state.name,
            onValueChange = actions.onNameChange,
            label = "Nama tempat *",
            placeholder = "Contoh: Perpustakaan Kota Malang",
            leadingIcon = Icons.Outlined.Storefront,
            errorMessage = state.fieldErrors.name,
            helperText = "${state.name.trim().length}/${PlaceFormValidator.NAME_MAX} karakter",
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            )
        )

        CategoryPicker(
            selected = state.category,
            errorMessage = state.fieldErrors.category,
            enabled = enabled,
            onSelected = actions.onCategoryChange
        )

        CustomTextField(
            value = state.address,
            onValueChange = actions.onAddressChange,
            label = "Alamat lengkap *",
            placeholder = "Nama jalan, nomor, kelurahan, kota",
            leadingIcon = Icons.Outlined.Place,
            errorMessage = state.fieldErrors.address,
            singleLine = false,
            minLines = 2,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
        )

        CustomTextField(
            value = state.description,
            onValueChange = actions.onDescriptionChange,
            label = "Deskripsi tempat *",
            placeholder = "Jelaskan jenis tempat dan suasananya secara singkat",
            leadingIcon = Icons.Outlined.Description,
            errorMessage = state.fieldErrors.description,
            helperText = "${state.description.trim().length}/${PlaceFormValidator.DESCRIPTION_MAX} karakter, minimal ${PlaceFormValidator.DESCRIPTION_MIN}",
            singleLine = false,
            minLines = 4,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
        )

        FacilityStatusPicker(
            values = state.facilities,
            errorMessage = state.fieldErrors.facilities,
            enabled = enabled,
            onChange = actions.onFacilityChange
        )

        CustomTextField(
            value = state.accessibilityNotes,
            onValueChange = actions.onNotesChange,
            label = "Catatan aksesibilitas (opsional)",
            placeholder = "Contoh: ramp ada di pintu samping, lift hanya sampai lantai 2",
            errorMessage = state.fieldErrors.notes,
            helperText = "${state.accessibilityNotes.trim().length}/${PlaceFormValidator.NOTES_MAX} karakter",
            singleLine = false,
            minLines = 3,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
        )

        state.submitError?.let { MessageBanner(message = it, type = BannerType.Error) }

        PrimaryButton(
            text = submitLabel,
            onClick = actions.onSubmit,
            isLoading = state.isSubmitting,
            enabled = !state.isCheckingImage && !state.isLoadingInitial && state.loadError == null
        )
    }
}

@Composable
private fun PlaceImagePicker(
    selectedImageUri: Uri?,
    existingImageUrl: String?,
    isChecking: Boolean,
    errorMessage: String?,
    enabled: Boolean,
    onPickImage: () -> Unit,
    onClearNewImage: () -> Unit
) {
    val hasPreview = selectedImageUri != null || !existingImageUrl.isNullOrBlank()
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)) {
        Text(
            text = "Foto tempat *",
            style = MaterialTheme.typography.titleMedium,
            color = AkTextPrimary,
            modifier = Modifier.semantics { heading() }
        )
        Surface(
            onClick = onPickImage,
            enabled = enabled && !isChecking,
            shape = RoundedCornerShape(Dimens.CardRadius),
            color = AkSurfaceMuted,
            border = BorderStroke(1.dp, if (errorMessage != null) AkError else AkBorderStrong),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .semantics {
                    contentDescription = if (hasPreview) "Foto tempat sudah dipilih. Ketuk untuk mengganti foto."
                    else "Pilih foto tempat dari galeri"
                }
        ) {
            Box(contentAlignment = Alignment.Center) {
                when {
                    selectedImageUri != null -> AsyncImage(
                        model = selectedImageUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    !existingImageUrl.isNullOrBlank() -> PlaceImage(
                        imageUrl = existingImageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                    else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.AddPhotoAlternate,
                            contentDescription = null,
                            tint = AkPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.size(Dimens.SpaceSm))
                        Text("Pilih foto tempat", style = MaterialTheme.typography.labelLarge, color = AkPrimary)
                    }
                }
                if (isChecking) {
                    CircularProgressIndicator(color = AkPrimary, modifier = Modifier.size(32.dp))
                }
            }
        }
        Text(
            text = errorMessage ?: "Format JPG, PNG, atau WEBP. Ukuran maksimal 5 MB.",
            style = MaterialTheme.typography.bodySmall,
            color = if (errorMessage != null) AkError else AkTextSecondary
        )
        if (hasPreview) {
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)) {
                OutlinedButton(
                    onClick = onPickImage,
                    enabled = enabled && !isChecking,
                    border = BorderStroke(1.dp, AkPrimary)
                ) {
                    Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(Dimens.SpaceXs))
                    Text("Ganti foto")
                }
                if (selectedImageUri != null && !existingImageUrl.isNullOrBlank()) {
                    TextButton(onClick = onClearNewImage, enabled = enabled) {
                        Text("Pakai foto lama")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryPicker(
    selected: PlaceCategory?,
    errorMessage: String?,
    enabled: Boolean,
    onSelected: (PlaceCategory) -> Unit
) {
    // Kategori lama (tidak lagi ditawarkan) tetap ditampilkan bila sedang dipakai tempat ini.
    val options = PlaceCategory.selectableEntries +
        listOfNotNull(selected?.takeIf { !it.selectable })
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)) {
        Text(
            text = "Kategori tempat *",
            style = MaterialTheme.typography.titleMedium,
            color = AkTextPrimary,
            modifier = Modifier.semantics { heading() }
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceXs)
        ) {
            options.forEach { category ->
                AkFilterChip(
                    label = category.label,
                    selected = category == selected,
                    onClick = { if (enabled) onSelected(category) }
                )
            }
        }
        if (errorMessage != null) {
            Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = AkError)
        }
    }
}

/**
 * Status tiap fasilitas: Ada / Tidak ada / Belum tahu.
 * "Belum tahu" disimpan sebagai null sehingga aplikasi tidak mengklaim fasilitas yang tidak diketahui.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FacilityStatusPicker(
    values: Map<FacilityType, Boolean?>,
    errorMessage: String?,
    enabled: Boolean,
    onChange: (FacilityType, Boolean?) -> Unit
) {
    val choices: List<Pair<String, Boolean?>> = listOf("Ada" to true, "Tidak ada" to false, "Belum tahu" to null)
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)) {
        Text(
            text = "Fasilitas aksesibilitas *",
            style = MaterialTheme.typography.titleMedium,
            color = AkTextPrimary,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = "Tandai sesuai kondisi yang kamu ketahui. Pilih \"Belum tahu\" bila tidak yakin.",
            style = MaterialTheme.typography.bodySmall,
            color = AkTextSecondary
        )
        FacilityType.entries.forEach { type ->
            val current = values[type]
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Dimens.ControlRadius))
                    .background(AkSurface)
                    .padding(Dimens.SpaceMd),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(type.icon(), contentDescription = null, tint = AkPrimaryDark, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(Dimens.SpaceSm))
                    Text(type.label, style = MaterialTheme.typography.bodyLarge, color = AkTextPrimary)
                }
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    choices.forEachIndexed { index, (label, value) ->
                        SegmentedButton(
                            selected = current == value,
                            onClick = { onChange(type, value) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = choices.size),
                            enabled = enabled,
                            icon = {},
                            label = { Text(label, maxLines = 1) },
                            modifier = Modifier.semantics { contentDescription = "${type.label}: $label" }
                        )
                    }
                }
            }
        }
        if (errorMessage != null) {
            Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = AkError)
        }
    }
}

/** Garis tepi tipis untuk kartu informasi di halaman tempat. */
internal val PlaceSectionBorder = BorderStroke(1.dp, AkBorder)
