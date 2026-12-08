package com.example.akseskita.components

import com.example.akseskita.model.Community
import com.example.akseskita.model.Place

/**
 * HANYA untuk @Preview dan placeholder sementara.
 * Implementasi akhir wajib memakai data dari Supabase. Hapus penggunaan file ini saat fitur selesai.
 */
internal object PreviewData {
    val place = Place(
        id = "contoh-tempat",
        userId = "contoh-user",
        name = "Contoh Tempat Umum",
        category = "cafe_restaurant",
        address = "Jl. Contoh No. 1, Kota Malang",
        description = "Data contoh untuk pratinjau tampilan.",
        imageUrl = null,
        wheelchairRamp = true,
        accessibleLift = null,
        accessibleToilet = true,
        wideEntrance = true,
        guidingBlock = false,
        priorityParking = null
    )

    val community = Community(
        id = "contoh-komunitas",
        createdBy = "contoh-user",
        name = "Contoh Komunitas",
        description = "Ruang berbagi pengalaman dan informasi aksesibilitas.",
        imageUrl = null
    )
}
