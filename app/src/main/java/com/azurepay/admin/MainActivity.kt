package com.azurepay.admin

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private var lastPopup = 0L
    private val reminder = object : Runnable {
        override fun run() {
            val now = System.currentTimeMillis()
            if (now - lastPopup >= 120_000L) {
                lastPopup = now
                showReminder()
            }
            handler.postDelayed(this, 5_000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 40, 32, 40)
            setBackgroundColor(Color.rgb(10, 30, 62))
        }
        val title = TextView(this).apply {
            text = "AZURE PAY"
            textSize = 30f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Painel demonstrativo de pagamentos"
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 14, 0, 30)
        }
        val info = TextView(this).apply {
            text = "Lembretes locais a cada 2 minutos.\nNenhuma transação é realizada."
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        val pay = Button(this).apply {
            text = "REALIZAR PAGAMENTO (DEMONSTRAÇÃO)"
            setOnClickListener {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Azure Pay")
                    .setMessage("Demonstração: nenhum pagamento foi enviado ou realizado.")
                    .setPositiveButton("Entendi", null)
                    .show()
            }
        }
        val stop = Button(this).apply {
            text = "PAUSAR LEMBRETES"
            setOnClickListener {
                ReminderScheduler.cancel(this@MainActivity)
                handler.removeCallbacks(reminder)
                AlertDialog.Builder(this@MainActivity)
                    .setMessage("Lembretes pausados. Abra o app e toque em Ativar lembretes para reiniciar.")
                    .setPositiveButton("OK", null).show()
                (this@MainActivity.findViewById<LinearLayout>(android.R.id.content).getChildAt(0)
                    as? LinearLayout)?.let { }
            }
        }
        val start = Button(this).apply {
            text = "ATIVAR LEMBRETES"
            setOnClickListener {
                ReminderScheduler.schedule(this@MainActivity)
                handler.removeCallbacks(reminder)
                handler.post(reminder)
            }
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(info)
        root.addView(pay)
        root.addView(stop)
        root.addView(start)
        setContentView(root)

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }
        ReminderScheduler.schedule(this)
        handler.post(reminder)
    }

    private fun showReminder() {
        if (isFinishing || isDestroyed) return
        AlertDialog.Builder(this)
            .setTitle("Azure Pay")
            .setMessage("Seu lembrete de pagamento está disponível. Esta é apenas uma demonstração.")
            .setPositiveButton("Abrir painel", null)
            .setNegativeButton("Agora não", null)
            .show()
    }

    override fun onDestroy() {
        handler.removeCallbacks(reminder)
        super.onDestroy()
    }
}
