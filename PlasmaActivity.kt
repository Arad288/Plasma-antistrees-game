package com.example.mysimpleapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.mysimpleapp.databinding.ActivityPlasmaBinding

class PlasmaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPlasmaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlasmaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // optional: set intensity from code
        binding.plasmaView.setIntensity(1.0f)
    }
}
