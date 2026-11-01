package com.example.inventory.core.firebase.di

import com.example.inventory.core.firebase.remote.FirebaseRemoteDataSource
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val firebaseModule = module {
    single<FirebaseFirestore> { Firebase.firestore }

    singleOf(::FirebaseRemoteDataSource)
}