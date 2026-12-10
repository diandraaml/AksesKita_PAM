package com.example.akseskita.screen.place

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.akseskita.components.BannerType
import com.example.akseskita.components.EmptyState
import com.example.akseskita.components.ErrorState
import com.example.akseskita.components.LoadingState
import com.example.akseskita.components.MessageBanner
import com.example.akseskita.components.PlaceImage
import com.example.akseskita.components.PreviewData
import com.example.akseskita.components.PrimaryButton
import com.example.akseskita.components.SecondaryButton
import com.example.akseskita.components.icon
import com.example.akseskita.model.FacilityInfo
import com.example.akseskita.model.FacilityStatus
import com.example.akseskita.model.Place
import com.example.akseskita.model.PlaceCategory
import com.example.akseskita.model.facilities
import com.example.akseskita.ui.theme.AkBackground
import com.example.akseskita.ui.theme.AkBorder
import com.example.akseskita.ui.theme.AkError
import com.example.akseskita.ui.theme.AkPrimary
import com.example.akseskita.ui.theme.AkPrimaryDark
import com.example.akseskita.ui.theme.AkPrimaryLight
import com.example.akseskita.ui.theme.AkSuccess
import com.example.akseskita.ui.theme.AkSurface
import com.example.akseskita.ui.theme.AkTextPrimary
import com.example.akseskita.ui.theme.AkTextSecondary
import com.example.akseskita.ui.theme.AksesKitaTheme
import com.example.akseskita.ui.theme.Dimens
import com.example.akseskita.viewmodel.PlaceDetailUiState
import com.example.akseskita.viewmodel.PlaceDetailViewModel
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Detail tempat berdasarkan ID dari database.
 *
 * [onSeeAllReviews], [onWriteReview], dan [reviewContent] adalah titik integrasi fitur ulasan
 * (Anggota 2). Bila [reviewContent] diisi, slot tersebut menggantikan tombol bawaan.
 */
@Composable
fun PlaceDetailScreen(
    placeId: String,
    onBack: () -> Unit,
    onSeeAllReviews: () -> Unit,
    onWriteReview: () -> Unit,
    onEditPlace: () -> Unit = {},
    onPlaceDeleted: () -> Unit = onBack,
    reviewContent: (@Composable ColumnScope.() -> Unit)? = null,
    viewModel: PlaceDetailViewModel = viewModel(factory = PlaceDetailViewModel.factory(placeId))
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnDeleted by rememberUpdatedState(onPlaceDeleted)

    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) currentOnDeleted()
    }

    PlaceDetailContent(
        state = state,
        onBack = onBack,
        onRetry = viewModel::retry,
        onEditPlace = onEditPlace,
        onConfirmDelete = viewModel::deletePlace,
        onDismissDeleteError = viewModel::clearDeleteError,
        onSeeAllReviews = onSeeAllReviews,
        onWriteReview = onWriteReview,
        reviewContent = reviewContent
    )
}

@Composable
fun PlaceDetailContent(
    state: PlaceDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onEditPlace: () -> Unit,
    onConfirmDelete: () -> Unit,
    onDismissDeleteError: () -> Unit,
    onSeeAllReviews: () -> Unit,
    onWriteReview: () -> Unit,
    reviewContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AkBackground)
    ) {
        PlaceTopBar(title = "Detail Tempat", onBack = onBack, backEnabled = !state.isDeleting)

        val place = state.place
        when {
            state.isLoading && place == null -> LoadingState(message = "Memuat detail tempat…")
            state.notFound -> EmptyState(
                title = "Tempat tidak ditemukan",
                message = "Tempat ini mungkin sudah dihapus oleh kontributornya.",
                actionLabel = "Kembali ke daftar",
                onAction = onBack
            )
            place == null -> ErrorState(
                title = "Detail tempat gagal dimuat",
                message = state.errorMessage ?: "Terjadi kendala. Coba lagi.",
                onRetry = onRetry
            )
            else -> PlaceDetailBody(
                place = place,
                state = state,
                onEditPlace = onEditPlace,
                onDeleteClick = {
                    onDismissDeleteError()
                    showDeleteDialog = true
                },
                onSeeAllReviews = onSeeAllReviews,
                onWriteReview = onWriteReview,
                reviewContent = reviewContent
            )
        }
    }

    if (showDeleteDialog && state.place != null) {
        AlertDialog(
            onDismissRequest = { if (!state.isDeleting) showDeleteDialog = false },
            icon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = AkError) },
            title = { Text("Hapus tempat ini?") },
            text = {
                Text(
                    "\"${state.place.name}\" beserta fotonya akan dihapus permanen dari AksesKita. " +
                            "Tindakan ini tidak dapat dibatalkan."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onConfirmDelete()
                    },
                    enabled = !state.isDeleting
                ) { Text("Hapus", color = AkError) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }, enabled = !state.isDeleting) {
                    Text("Batal")
                }
            },
            containerColor = AkSurface
        )
    }
}

@Composable
private fun PlaceDetailBody(
    place: Place,
    state: PlaceDetailUiState,
    onEditPlace: () -> Unit,
    onDeleteClick: () -> Unit,
    onSeeAllReviews: () -> Unit,
    onWriteReview: () -> Unit,
    reviewContent: (@Composable ColumnScope.() -> Unit)?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.ScreenPadding)
            .padding(bottom = Dimens.SpaceXxl),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceLg)
    ) {
        PlaceImage(
            imageUrl = place.imageUrl,
            contentDescription = "Foto ${place.name}",
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(Dimens.CardRadius))
        )

        // Identitas tempat
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)) {
            Text(
                text = PlaceCategory.labelOf(place.category),
                style = MaterialTheme.typography.labelLarge,
                color = AkPrimaryDark,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(AkPrimaryLight)
                    .padding(horizontal = Dimens.SpaceSm, vertical = Dimens.SpaceXs)
            )
            Text(
                text = place.name,
                style = MaterialTheme.typography.headlineMedium,
                color = AkTextPrimary,
                modifier = Modifier.semantics { heading() }
            )
            InfoRow(icon = Icons.Outlined.Place, text = place.address)
        }

        if (state.isDeleting) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(color = AkPrimary, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(Dimens.SpaceSm))
                Text("Menghapus tempat…", style = MaterialTheme.typography.bodyMedium, color = AkTextSecondary)
            }
        }
        state.deleteError?.let { MessageBanner(message = it, type = BannerType.Error) }

        if (state.isOwner) {
            OwnerActions(enabled = !state.isDeleting, onEdit = onEditPlace, onDelete = onDeleteClick)
        }

        FacilitySection(place = place)

        MessageBanner(
            message = "Informasi ini dibagikan oleh kontributor dan dapat berubah. " +
                    "Pastikan kembali kondisi di lokasi sesuai kebutuhanmu.",
            type = BannerType.Info
        )

        SectionCard(title = "Tentang tempat") {
            Text(
                text = place.description?.takeIf { it.isNotBlank() } ?: "Belum ada deskripsi.",
                style = MaterialTheme.typography.bodyLarge,
                color = AkTextPrimary
            )
        }

        place.accessibilityNotes?.takeIf { it.isNotBlank() }?.let { notes ->
            SectionCard(title = "Catatan aksesibilitas") {
                Text(notes, style = MaterialTheme.typography.bodyLarge, color = AkTextPrimary)
            }
        }

        // ---- Area integrasi fitur Ulasan (Anggota 2) ----
        SectionCard(title = "Ulasan aksesibilitas") {
            if (reviewContent != null) {
                reviewContent()
            } else {
                Text(
                    text = "Baca pengalaman pengunjung lain atau bagikan pengalamanmu tentang aksesibilitas tempat ini.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AkTextSecondary
                )
                SecondaryButton(text = "Lihat ulasan", onClick = onSeeAllReviews)
                PrimaryButton(text = "Tulis ulasan", onClick = onWriteReview)
            }
        }

        SectionCard(title = "Informasi kontributor") {
            val contributor = when {
                place.userId == null -> "Akun kontributor sudah tidak aktif"
                state.contributorName != null -> "Ditambahkan oleh ${state.contributorName}"
                else -> "Ditambahkan oleh kontributor AksesKita"
            }
            InfoRow(icon = Icons.Outlined.Person, text = contributor)
            val updated = formatPlaceDate(place.updatedAt)
            val created = formatPlaceDate(place.createdAt)
            when {
                updated != null -> InfoRow(icon = Icons.Outlined.Schedule, text = "Terakhir diperbarui $updated")
                created != null -> InfoRow(icon = Icons.Outlined.Schedule, text = "Ditambahkan $created")
            }
        }
    }
}

@Composable
private fun OwnerActions(enabled: Boolean, onEdit: () -> Unit, onDelete: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)) {
        OutlinedButton(
            onClick = onEdit,
            enabled = enabled,
            border = BorderStroke(1.dp, AkPrimary),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = Dimens.MinTouchTarget)
        ) {
            Icon(Icons.Outlined.Edit, contentDescription = null, tint = AkPrimary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(Dimens.SpaceXs))
            Text("Edit tempat", color = AkPrimary)
        }
        OutlinedButton(
            onClick = onDelete,
            enabled = enabled,
            border = BorderStroke(1.dp, AkError),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = Dimens.MinTouchTarget)
        ) {
            Icon(Icons.Outlined.Delete, contentDescription = null, tint = AkError, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(Dimens.SpaceXs))
            Text("Hapus", color = AkError)
        }
    }
}

/** Hanya fasilitas yang tercatat (tersedia / tidak tersedia) yang ditampilkan sebagai daftar. */
@Composable
private fun FacilitySection(place: Place) {
    val all = place.facilities()
    val available = all.filter { it.status == FacilityStatus.AVAILABLE }
    val unavailable = all.filter { it.status == FacilityStatus.UNAVAILABLE }
    val unknown = all.filter { it.status == FacilityStatus.UNKNOWN }

    SectionCard(title = "Fasilitas aksesibilitas") {
        if (available.isEmpty() && unavailable.isEmpty()) {
            Text(
                text = "Belum ada fasilitas yang tercatat untuk tempat ini.",
                style = MaterialTheme.typography.bodyMedium,
                color = AkTextSecondary
            )
        }
        available.forEach { FacilityStatusRow(it) }
        unavailable.forEach { FacilityStatusRow(it) }
        if (unknown.isNotEmpty() && (available.isNotEmpty() || unavailable.isNotEmpty())) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    Icons.AutoMirrored.Outlined.HelpOutline,
                    contentDescription = null,
                    tint = AkTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(Dimens.SpaceSm))
                Text(
                    text = "Belum ada informasi: " + unknown.joinToString(", ") { it.type.label },
                    style = MaterialTheme.typography.bodySmall,
                    color = AkTextSecondary
                )
            }
        }
    }
}

@Composable
private fun FacilityStatusRow(info: FacilityInfo) {
    val isAvailable = info.status == FacilityStatus.AVAILABLE
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(info.type.icon(), contentDescription = null, tint = AkPrimaryDark, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(Dimens.SpaceMd))
        Text(
            text = info.type.label,
            style = MaterialTheme.typography.bodyLarge,
            color = AkTextPrimary,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = if (isAvailable) Icons.Outlined.CheckCircle else Icons.Outlined.Cancel,
            contentDescription = null,
            tint = if (isAvailable) AkSuccess else AkTextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(Dimens.SpaceXs))
        // Status juga ditulis sebagai teks: informasi tidak hanya bergantung pada warna/ikon.
        Text(
            text = info.status.label,
            style = MaterialTheme.typography.labelMedium,
            color = if (isAvailable) AkSuccess else AkTextSecondary
        )
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(Dimens.CardRadius),
        color = AkSurface,
        border = BorderStroke(1.dp, AkBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(Dimens.SpaceLg),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = AkTextPrimary,
                modifier = Modifier.semantics { heading() }
            )
            content()
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.Top, modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Icon(icon, contentDescription = null, tint = AkTextSecondary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(Dimens.SpaceSm))
        Text(text = text, style = MaterialTheme.typography.bodyMedium, color = AkTextSecondary)
    }
}

/** "2026-12-09T04:28:00.123+00:00" -> "9 Desember 2026" (zona waktu perangkat). */
private fun formatPlaceDate(value: String?): String? {
    if (value.isNullOrBlank()) return null
    return try {
        OffsetDateTime.parse(value)
            .atZoneSameInstant(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("id-ID")))
    } catch (e: Exception) {
        null
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun PlaceDetailPreview() {
    AksesKitaTheme {
        PlaceDetailContent(
            state = PlaceDetailUiState(isLoading = false, place = PreviewData.place, isOwner = true, contributorName = "Kamu"),
            onBack = {}, onRetry = {}, onEditPlace = {}, onConfirmDelete = {}, onDismissDeleteError = {},
            onSeeAllReviews = {}, onWriteReview = {}
        )
    }
}
