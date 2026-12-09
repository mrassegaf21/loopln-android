package com.loopln.app.navigation

sealed class Route(val path: String) {
    object Welcome : Route("welcome")
    object Name : Route("name")
    object Home : Route("home")
    object Split : Route("split")
    object Places : Route("places")
    object Diary : Route("diary")
    object HangoutPlanner : Route("hangout_planner")
    object Wishlist : Route("wishlist")
    object RandomPicker : Route("random_picker")
    object MiniPolling : Route("mini_polling")
    object MemoryRecap : Route("memory_recap")
    object Photos : Route("photos")
}