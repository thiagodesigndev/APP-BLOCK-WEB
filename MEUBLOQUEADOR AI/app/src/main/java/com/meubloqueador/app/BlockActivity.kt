package com.meubloqueador.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import com.meubloqueador.app.databinding.ActivityBlockBinding
import com.meubloqueador.app.service.MyBlockerService

class BlockActivity : Activity() {

    private lateinit var binding: ActivityBlockBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )

        binding = ActivityBlockBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val reason = intent.getStringExtra("block_reason") ?: "Conteúdo bloqueado"
        binding.textReason.text = reason

        binding.buttonExit.setOnClickListener {
            goHome()
        }

        binding.buttonClose.setOnClickListener {
            goHome()
        }
    }

    private fun goHome() {
        MyBlockerService.isActivityVisible = false

        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)
        finish()
    }

    override fun onBackPressed() {
        goHome()
    }

    override fun onDestroy() {
        super.onDestroy()
        MyBlockerService.isActivityVisible = false
    }
}