package com.sample.edgedetection


import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(resId("activity_main", "layout"))
    }

    private fun resId(name: String, defType: String): Int =
        resources.getIdentifier(name, defType, packageName)
}
