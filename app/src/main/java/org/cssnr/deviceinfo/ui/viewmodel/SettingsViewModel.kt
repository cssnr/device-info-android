package org.cssnr.deviceinfo.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.cssnr.deviceinfo.data.SettingsRepository
import org.cssnr.deviceinfo.data.ThemeMode

data class SettingsState(
    val dynamicColor: Boolean = true,
    val seedHue: Float = SettingsRepository.DEFAULT_SEED_HUE,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val pureBlack: Boolean = false,
    val copyKeyAndValue: Boolean = true,
    val crashReporting: Boolean = true,
    val crashDisableCount: Int = 0,
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)

    val settings: StateFlow<SettingsState?> = combine(
        combine(
            settingsRepository.dynamicColor,
            settingsRepository.seedHue,
            settingsRepository.themeMode,
        ) { dynamicColor, seedHue, themeMode ->
            Triple(dynamicColor, seedHue, themeMode)
        },
        combine(
            settingsRepository.pureBlack,
            settingsRepository.copyKeyAndValue,
        ) { pureBlack, copyKeyAndValue ->
            pureBlack to copyKeyAndValue
        },
        settingsRepository.crashReporting,
        settingsRepository.crashDisableCount,
    ) { appearance, application, crashReporting, crashDisableCount ->
        SettingsState(
            dynamicColor = appearance.first,
            seedHue = appearance.second,
            themeMode = appearance.third,
            pureBlack = application.first,
            copyKeyAndValue = application.second,
            crashReporting = crashReporting,
            crashDisableCount = crashDisableCount,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null,
    )

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDynamicColor(enabled)
        }
    }

    fun setSeedHue(hue: Float) {
        viewModelScope.launch {
            settingsRepository.setSeedHue(hue)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun setPureBlack(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setPureBlack(enabled)
        }
    }

    fun setCopyKeyAndValue(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setCopyKeyAndValue(enabled)
        }
    }

    fun setCrashReporting(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setCrashReporting(enabled)
        }
    }

    fun confirmCrashReportingDisable() {
        viewModelScope.launch {
            settingsRepository.confirmCrashReportingDisable()
        }
    }
}