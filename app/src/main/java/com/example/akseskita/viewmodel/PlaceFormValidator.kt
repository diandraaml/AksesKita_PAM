package com.example.akseskita.viewmodel

/** Aturan validasi form tempat (dipakai Tambah dan Edit). */
object PlaceFormValidator {
    const val NAME_MIN = 3
    const val NAME_MAX = 100
    const val ADDRESS_MIN = 10
    const val ADDRESS_MAX = 250
    const val DESCRIPTION_MIN = 20
    const val DESCRIPTION_MAX = 1000
    const val NOTES_MAX = 500

    fun validate(state: PlaceFormUiState): PlaceFormErrors {
        val name = state.name.trim()
        val address = state.address.trim()
        val description = state.description.trim()
        val notes = state.accessibilityNotes.trim()

        return PlaceFormErrors(
            image = if (!state.hasImage) "Foto tempat wajib dipilih." else null,
            name = when {
                name.isEmpty() -> "Nama tempat wajib diisi."
                name.length < NAME_MIN -> "Nama tempat minimal $NAME_MIN karakter."
                name.length > NAME_MAX -> "Nama tempat maksimal $NAME_MAX karakter."
                else -> null
            },
            category = if (state.category == null) "Pilih salah satu kategori tempat." else null,
            address = when {
                address.isEmpty() -> "Alamat lengkap wajib diisi."
                address.length < ADDRESS_MIN -> "Alamat terlalu singkat. Tulis minimal $ADDRESS_MIN karakter."
                address.length > ADDRESS_MAX -> "Alamat maksimal $ADDRESS_MAX karakter."
                else -> null
            },
            description = when {
                description.isEmpty() -> "Deskripsi tempat wajib diisi."
                description.length < DESCRIPTION_MIN ->
                    "Deskripsi terlalu singkat. Tulis minimal $DESCRIPTION_MIN karakter."
                description.length > DESCRIPTION_MAX -> "Deskripsi maksimal $DESCRIPTION_MAX karakter."
                else -> null
            },
            facilities = if (state.facilities.values.all { it == null }) {
                "Tandai minimal satu fasilitas sebagai \"Ada\" atau \"Tidak ada\"."
            } else null,
            notes = if (notes.length > NOTES_MAX) "Catatan maksimal $NOTES_MAX karakter." else null
        )
    }
}
