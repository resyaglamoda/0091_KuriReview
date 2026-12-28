package com.example.kurireview

import android.app.Application
import com.example.kurireview.di.AppContainer

class KuriReviewApplication : Application() {

    val container: AppContainer by lazy {
        AppContainer(this)
    }
}