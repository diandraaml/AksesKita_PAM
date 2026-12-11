package com.example.akseskita.navigation

const val ARG_PLACE_ID = "placeId"
const val ARG_COMMUNITY_ID = "communityId"

sealed class Screen(val route: String) {
    // Autentikasi
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Register : Screen("register")

    // Halaman utama (bottom navigation)
    data object Home : Screen("home")
    data object PlaceList : Screen("place_list")
    data object CommunityList : Screen("community_list")
    data object Profile : Screen("profile")

    // Tempat
    data object AddPlace : Screen("add_place")
    data object EditPlace : Screen("edit_place/{$ARG_PLACE_ID}") {
        fun createRoute(placeId: String) = "edit_place/$placeId"
    }
    data object PlaceDetail : Screen("place_detail/{$ARG_PLACE_ID}") {
        fun createRoute(placeId: String) = "place_detail/$placeId"
    }

    // Ulasan (dibuka dari detail tempat)
    data object ReviewList : Screen("review_list/{$ARG_PLACE_ID}") {
        fun createRoute(placeId: String) = "review_list/$placeId"
    }
    data object AddReview : Screen("add_review/{$ARG_PLACE_ID}") {
        fun createRoute(placeId: String) = "add_review/$placeId"
    }

    // Komunitas
    data object EditCommunity : Screen("edit_community/{$ARG_COMMUNITY_ID}") {
        fun createRoute(id: String) = "edit_community/$id"
    }
    data object AddCommunity : Screen("add_community")
    data object CommunityDetail : Screen("community_detail/{$ARG_COMMUNITY_ID}") {
        fun createRoute(communityId: String) = "community_detail/$communityId"
    }
    data object Chat : Screen("chat/{$ARG_COMMUNITY_ID}") {
        fun createRoute(communityId: String) = "chat/$communityId"
    }
}
