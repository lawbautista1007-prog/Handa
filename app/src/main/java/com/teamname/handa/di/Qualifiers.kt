package com.teamname.handa.di

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

/** DataStore that keeps local dev accounts (separate from the session store). */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AccountDataStore
