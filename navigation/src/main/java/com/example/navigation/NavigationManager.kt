package com.example.navigation

import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NavigationManager @Inject constructor(
    private val navDirection: NavDirection
) {

    var commands = MutableStateFlow(navDirection.default)

    fun navigate(
        directions: NavigationCommand
    ) {
        commands.value = directions
    }
}