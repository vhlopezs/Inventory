package com.example.inventory

import android.app.Application
import com.example.inventory.account.di.logoutModule
import com.example.inventory.core.firebase.di.firebaseModule
import com.example.inventory.core.supabase.di.supabaseModule
import com.example.inventory.create.di.createModule
import com.example.inventory.detail.di.detailModule
import com.example.inventory.edit.di.editModule
import com.example.inventory.home.di.homeModule
import com.example.inventory.login.di.loginModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.component.KoinComponent
import org.koin.core.context.startKoin

class InventoryApp : Application(), KoinComponent {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@InventoryApp)
            modules(
                firebaseModule,
                supabaseModule,
                createModule,
                homeModule,
                detailModule,
                editModule,
                loginModule,
                logoutModule
            )
        }
    }
}