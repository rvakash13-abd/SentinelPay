package com.example.devhoursapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.devhoursapp.databinding.ActivityDetailBinding

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val title = intent.getStringExtra("title")
        val description = intent.getStringExtra("description")

        binding.detailTitle.text = title
        binding.detailDescription.text = description
    }
}
