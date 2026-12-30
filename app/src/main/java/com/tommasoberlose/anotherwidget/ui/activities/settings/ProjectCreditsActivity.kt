package com.tommasoberlose.anotherwidget.ui.activities.settings

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.tommasoberlose.anotherwidget.databinding.ActivityProjectCreditsBinding

/** Static project and fork attribution screen. */
class ProjectCreditsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProjectCreditsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProjectCreditsBinding.inflate(layoutInflater)
        binding.actionBack.setOnClickListener { finish() }
        setContentView(binding.root)
    }
}
