package com.example.akseskita.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.akseskita.model.FacilityType
import com.example.akseskita.model.PlaceCategory
import com.example.akseskita.model.PlaceSortOption
import com.example.akseskita.ui.theme.AkBorderStrong
import com.example.akseskita.ui.theme.AkPrimary
import com.example.akseskita.ui.theme.AkPrimaryDark
import com.example.akseskita.ui.theme.AkPrimaryLight
import com.example.akseskita.ui.theme.AkSurface
import com.example.akseskita.ui.theme.AkTextPrimary
import com.example.akseskita.ui.theme.AkTextSecondary
import com.example.akseskita.ui.theme.Dimens

/** Kolom pencarian nama atau lokasi tempat. */
@Composable
fun PlaceSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    CustomTextField(
        value = value,
        onValueChange = onValueChange,
        label = "Cari nama atau lokasi",
        placeholder = "Contoh: perpustakaan, Lowokwaru",
        leadingIcon = Icons.Outlined.Search,
        modifier = modifier,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = {
            focusManager.clearFocus()
            onSearch()
        }),
        trailingIcon = if (value.isNotEmpty()) {
            {
                IconButton(onClick = onClear) {
                    Icon(Icons.Outlined.Close, contentDescription = "Hapus kata kunci pencarian")
                }
            }
        } else null
    )
}

/** Filter kategori (pilih satu, atau "Semua"). */
@Composable
fun CategoryFilterRow(
    selected: PlaceCategory?,
    onSelected: (PlaceCategory?) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = Dimens.ScreenPadding)
) {
    val options: List<PlaceCategory?> = listOf(null) + PlaceCategory.selectableEntries
    LazyRow(
        modifier = modifier.semantics { contentDescription = "Filter kategori tempat" },
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
    ) {
        items(options, key = { it?.key ?: "all" }) { category ->
            val isSelected = category == selected
            AkFilterChip(
                label = category?.label ?: "Semua",
                selected = isSelected,
                onClick = { onSelected(category) }
            )
        }
    }
}

/** Baris tombol filter fasilitas + urutan. */
@Composable
fun PlaceFilterActions(
    selectedFacilities: Set<FacilityType>,
    sort: PlaceSortOption,
    onOpenFacilityFilter: () -> Unit,
    onSortSelected: (PlaceSortOption) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val facilityLabel = if (selectedFacilities.isEmpty()) "Fasilitas" else "Fasilitas (${selectedFacilities.size})"
        AkFilterChip(
            label = facilityLabel,
            selected = selectedFacilities.isNotEmpty(),
            onClick = onOpenFacilityFilter,
            leadingIcon = Icons.Outlined.Tune,
            stateText = if (selectedFacilities.isEmpty()) "belum ada filter fasilitas"
            else "${selectedFacilities.size} fasilitas dipilih"
        )
        SortMenuButton(sort = sort, onSortSelected = onSortSelected)
    }
}

@Composable
private fun SortMenuButton(sort: PlaceSortOption, onSortSelected: (PlaceSortOption) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        AkFilterChip(
            label = "Urutkan: ${sort.label}",
            selected = false,
            onClick = { expanded = true },
            leadingIcon = Icons.AutoMirrored.Outlined.Sort,
            stateText = "Buka pilihan urutan"
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = AkSurface
        ) {
            PlaceSortOption.entries.forEach { option ->
                val isSelected = option == sort
                DropdownMenuItem(
                    text = { Text(option.label, color = AkTextPrimary) },
                    onClick = {
                        expanded = false
                        onSortSelected(option)
                    },
                    trailingIcon = if (isSelected) {
                        { Icon(Icons.Outlined.Check, contentDescription = "Dipilih", tint = AkPrimary) }
                    } else null,
                    modifier = Modifier.heightIn(min = Dimens.MinTouchTarget)
                )
            }
        }
    }
}

/**
 * Bottom sheet filter fasilitas. Pilihan sementara baru diterapkan setelah menekan "Terapkan",
 * sehingga tidak memicu request database berulang setiap centang.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacilityFilterSheet(
    initialSelection: Set<FacilityType>,
    onApply: (Set<FacilityType>) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by rememberSaveable { mutableStateOf(initialSelection.map { it.name }.toSet()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AkSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenPadding)
                .navigationBarsPadding()
        ) {
            Text(
                text = "Filter fasilitas aksesibilitas",
                style = MaterialTheme.typography.titleLarge,
                color = AkTextPrimary,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(Modifier.size(Dimens.SpaceXs))
            Text(
                text = "Tampilkan tempat yang tercatat memiliki SEMUA fasilitas yang dipilih.",
                style = MaterialTheme.typography.bodyMedium,
                color = AkTextSecondary
            )
            Spacer(Modifier.size(Dimens.SpaceMd))
            FacilityType.entries.forEach { type ->
                val checked = type.name in draft
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = Dimens.MinTouchTarget)
                        .toggleable(
                            value = checked,
                            role = Role.Checkbox,
                            onValueChange = { isChecked ->
                                draft = if (isChecked) draft + type.name else draft - type.name
                            }
                        )
                        .padding(vertical = Dimens.SpaceXs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = null,
                        colors = CheckboxDefaults.colors(checkedColor = AkPrimary, uncheckedColor = AkBorderStrong)
                    )
                    Spacer(Modifier.width(Dimens.SpaceMd))
                    Icon(type.icon(), contentDescription = null, tint = AkPrimaryDark, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(Dimens.SpaceSm))
                    Text(type.label, style = MaterialTheme.typography.bodyLarge, color = AkTextPrimary)
                }
            }
            Spacer(Modifier.size(Dimens.SpaceLg))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { draft = emptySet() },
                    enabled = draft.isNotEmpty(),
                    modifier = Modifier.heightIn(min = Dimens.MinTouchTarget)
                ) { Text("Hapus pilihan") }
                PrimaryButton(
                    text = "Terapkan",
                    onClick = {
                        onApply(FacilityType.entries.filter { it.name in draft }.toSet())
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.size(Dimens.SpaceLg))
        }
    }
}

/** FilterChip dengan warna AksesKita dan status terpilih yang dibacakan TalkBack. */
@Composable
fun AkFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    stateText: String? = null
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        modifier = modifier.semantics {
            stateDescription = stateText ?: if (selected) "Dipilih" else "Tidak dipilih"
        },
        leadingIcon = when {
            leadingIcon != null -> {
                { Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp)) }
            }
            selected -> {
                { Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
            }
            else -> null
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = AkSurface,
            labelColor = AkTextPrimary,
            iconColor = AkTextSecondary,
            selectedContainerColor = AkPrimaryLight,
            selectedLabelColor = AkPrimaryDark,
            selectedLeadingIconColor = AkPrimaryDark
        )
    )
}
