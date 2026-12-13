package com.delminius.mdnotes

import android.app.Application
import com.delminius.mdnotes.core.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MdNotesApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MdNotesApp)
            modules(appModule)
        }
    }
}