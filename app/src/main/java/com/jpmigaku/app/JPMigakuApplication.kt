package com.jpmigaku.app

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.jpmigaku.app.presentation.locale.AppLanguage
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class JPMigakuApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if (AppCompatDelegate.getApplicationLocales().isEmpty) {
            AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(AppLanguage.SPANISH.languageTag)
            )
        }
    }
}
