package com.example.inventory.core.supabase.di

import com.example.inventory.core.supabase.remote.SupabaseAuthDataSource
import com.example.inventory.core.supabase.remote.SupabaseRemoteDataSource
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val supabaseModule = module {
    single {
        createSupabaseClient(
            supabaseKey = "sb_publishable_0Br922547JpLAnjYncS3eQ_HCMzzg0S",
            supabaseUrl = "https://mjehhkiydgvuijcoqsae.supabase.co"
        ) {
            install(Storage)
            install(Postgrest)
            install(Realtime)
            install(Auth)
        }
    }

    singleOf(::SupabaseRemoteDataSource)
    singleOf(::SupabaseAuthDataSource)
}