package com.example.navigation

import androidx.navigation.NamedNavArgument
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NavDirection @Inject constructor() {
    val default = object : NavigationCommand {
        override val arguments = emptyList<NamedNavArgument>()
        override val destination = ""
    }

    val homeScreen = object : NavigationCommand {
        override val arguments = emptyList<NamedNavArgument>()
        override val destination = "home"
    }

    val startGame = object : NavigationCommand {
        override val arguments = emptyList<NamedNavArgument>()
        override val destination = "startGame"
    }

    val players = object : NavigationCommand {
        override val arguments = emptyList<NamedNavArgument>()
        override val destination = "players"
    }

    val playersRecords = object : NavigationCommand {
        override val arguments = emptyList<NamedNavArgument>()
        override val destination = "playersRecords"
    }

    val info = object : NavigationCommand {
        override val arguments = emptyList<NamedNavArgument>()
        override val destination = "info"
    }

}
