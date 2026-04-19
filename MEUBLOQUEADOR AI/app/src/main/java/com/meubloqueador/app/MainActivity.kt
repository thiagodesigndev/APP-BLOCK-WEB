package com.meubloqueador.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.app.Activity

class MainActivity : Activity() {

    private lateinit var statusText: TextView
    private lateinit var btnEnable: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(50, 50, 50, 50)
            setBackgroundColor(0xFF1A1A2E.toInt())
        }

        val title = TextView(this).apply {
            text = "Meu Bloqueador"
            textSize = 28f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 0, 0, 40)
        }

        val desc = TextView(this).apply {
            text = "Esta extensão bloqueia sites e apps de redes sociais para ajudar no controle de vícios."
            textSize = 16f
            setTextColor(0xFFAAAAAA.toInt())
            setPadding(0, 0, 0, 40)
        }

        statusText = TextView(this).apply {
            text = "Status: Serviço de acessibilidade não ativo"
            textSize = 14f
            setTextColor(0xFFE94560.toInt())
            setPadding(0, 0, 0, 30)
        }

        btnEnable = Button(this).apply {
            text = "Ativar Proteção"
            setBackgroundColor(0xFFE94560.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setOnClickListener { openAccessibilitySettings() }
        }

        val instrucoes = TextView(this).apply {
            text = "1. Clique em 'Ativar Proteção'\n2. Encontre 'Meu Bloqueador'\n3. Ative e permita acesso\n4. Retorne ao app"
            textSize = 12f
            setTextColor(0xFF666666.toInt())
            setPadding(0, 40, 0, 0)
        }

        layout.addView(title)
        layout.addView(desc)
        layout.addView(statusText)
        layout.addView(btnEnable)
        layout.addView(instrucoes)

        setContentView(layout)
    }

    override fun onResume() {
        super.onResume()
        checkServiceStatus()
    }

    private fun checkServiceStatus() {
        val serviceEnabled = isAccessibilityServiceEnabled(
            this,
            "com.meubloqueador.app.service.MyBlockerService"
        )

        if (serviceEnabled) {
            statusText.text = "Status: Proteção ATIVADA ✓"
            statusText.setTextColor(0xFF4CAF50.toInt())
            btnEnable.text = "Configurações do Android"
            btnEnable.setOnClickListener {
                startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = android.net.Uri.parse("package:$packageName")
                })
            }
        } else {
            statusText.text = "Status: Serviço de acessibilidade não ativo"
            statusText.setTextColor(0xFFE94560.toInt())
            btnEnable.text = "Ativar Proteção"
            btnEnable.setOnClickListener { openAccessibilitySettings() }
        }
    }

    private fun openAccessibilitySettings() {
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    private fun isAccessibilityServiceEnabled(context: android.content.Context, service: String): Boolean {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )
        return enabledServices?.contains(service) == true
    }
}