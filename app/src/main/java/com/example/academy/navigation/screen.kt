package com.educationcenter.app.navigation

sealed class Screen(val route: String) {
    data object Screen1 : Screen("screen1")
    data object Screen2 : Screen("screen2")
    data object Screen3 : Screen("screen3")
    data object Screen4 : Screen("screen4")
    data object Screen5 : Screen("screen5")
    data object Screen6 : Screen("screen6")
    data object Screen7 : Screen("screen7")
    data object Screen8 : Screen("screen8")
}