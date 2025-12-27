package com.example.navigation

import androidx.navigation.NamedNavArgument
import kotlinx.serialization.Serializable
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
}
