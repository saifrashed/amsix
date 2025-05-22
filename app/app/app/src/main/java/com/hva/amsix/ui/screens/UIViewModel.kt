package com.hva.amsix.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UIViewModel : ViewModel() {

    /**
     * State Flow for dynamically changing 'selected' attribute for bottom nav.
     */
    private val _bottomNavIndex = MutableStateFlow(0)
    val bottomNavIndex = _bottomNavIndex.asStateFlow()

    /**
     * Shared Flow for emitting Global UI events,
     */
    private val _sharedFlow = MutableSharedFlow<UIEvents>()
    val sharedFlow = _sharedFlow.asSharedFlow()


    /**
     * Emit navigation event
     */
    fun navigate(route: String) {
        viewModelScope.launch {
            _sharedFlow.emit(UIEvents.Navigate(route))
        }
    }

    /**
     * Emit goBack event
     */
    fun goBack(activated: Boolean) {
        viewModelScope.launch {
            _sharedFlow.emit(UIEvents.GoBack(activated))
        }
    }

    /**
     * Emit snackbar event
     */
    fun showSnackbar(message: String) {
        viewModelScope.launch {
            _sharedFlow.emit(UIEvents.ShowSnackbar(message))
        }
    }

    /**
     * Emit Click of bottom nav item
     */
    fun clickBottomNavItem(index: Int) {
        viewModelScope.launch {
            _bottomNavIndex.value = UIEvents.ClickBottomNavItem(index).index

        }
    }

    fun launchBiometrics(message: String) {
        viewModelScope.launch {
            _sharedFlow.emit(UIEvents.LaunchBiometrics(message))
        }
    }

    /**
     * Emit Darkmode event
     */
    fun enableDarkmode() {
        viewModelScope.launch {
            _sharedFlow.emit(UIEvents.EnableDarkMode(true))
        }
    }

    sealed class UIEvents {
        data class ShowSnackbar(val message: String) : UIEvents()
        data class Navigate(val route: String) : UIEvents()
        data class GoBack(val activated: Boolean) : UIEvents()
        data class ClickBottomNavItem(val index: Int) : UIEvents()
        data class LaunchBiometrics(val message: String) : UIEvents()
        data class EnableDarkMode(val enabled: Boolean) : UIEvents()
    }
}