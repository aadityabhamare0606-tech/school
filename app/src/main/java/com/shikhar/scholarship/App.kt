package com.shikhar.scholarship

import android.app.Application
import com.shikhar.scholarship.data.Store

class ShikharApp : Application() {
    companion object {
        lateinit var store: Store
            private set
    }

    override fun onCreate() {
        super.onCreate()
        store = Store(this)
        com.shikhar.scholarship.ui.lang = store.lang.value
        // Refresh UI when language or premium changes.
        store.onChange = {}
    }
}
