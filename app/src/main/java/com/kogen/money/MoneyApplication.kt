package com.kogen.money

import android.app.Application
import com.kogen.money.di.setApplicationContext

class MoneyApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        setApplicationContext(this)
    }
}
