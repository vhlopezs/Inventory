package com.example.inventory.core.supabase.di

import com.example.inventory.core.supabase.remote.SupabaseRemoteDataSource
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val supabaseModule = module {
    single {
        createSupabaseClient(
            supabaseKey = "sb_secret_b5VkkHSBNRMTGfNAXUNtuw_FYW_seQt",
            supabaseUrl = "https://mjehhkiydgvuijcoqsae.supabase.co"
        ) {
            install(Storage)
            install(Postgrest)
            install(Realtime)
        }
    }

    singleOf(::SupabaseRemoteDataSource)
}