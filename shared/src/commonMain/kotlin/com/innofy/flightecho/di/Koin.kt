package com.innofy.flightecho.di

import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.includes

fun initKoin(config: KoinAppDeclaration? = null, modules: List<Module> = emptyList()) {
    startKoin {
        includes(config)
        modules(modules)
    }
}