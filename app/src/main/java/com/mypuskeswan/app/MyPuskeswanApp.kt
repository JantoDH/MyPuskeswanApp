package com.mypuskeswan.app

import android.app.Application
import com.mypuskeswan.app.data.RetrofitClient

class MyPuskeswanApp : Application() {
    override fun onCreate() {
        super.onCreate()
        RetrofitClient.init(this)
    }
}
