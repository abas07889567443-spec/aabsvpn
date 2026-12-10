package com.abas.vpn

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var isConnected = false
    private var pulseAnimator: AnimatorSet? = null

    private lateinit var btnPower: LinearLayout
    private lateinit var vPulseRing: View
    private lateinit var tvPowerState: TextView
    private lateinit var tvPowerHint: TextView
    private lateinit var tvStatus: TextView
    private lateinit var etVlessConfig: EditText

    private val defaultVlessUrl =
        "vless://51a0af77-a60c-4d9b-81a4-f50e1b38d90b@87.120.106.70:8443?path=%2F&security=tls&encryption=none&insecure=0&host=vlann.pages.dev&fp=chrome&ech=udp%3A%2F%2F149.112.112.112%3A9953&type=ws&allowInsecure=0&sni=vlann.pages.dev#Turkey-TR"

    private val vpnPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            activateVpn()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnPower = findViewById(R.id.btnPower)
        vPulseRing = findViewById(R.id.vPulseRing)
        tvPowerState = findViewById(R.id.tvPowerState)
        tvPowerHint = findViewById(R.id.tvPowerHint)
        tvStatus = findViewById(R.id.tvStatus)
        etVlessConfig = findViewById(R.id.etVlessConfig)

        etVlessConfig.setText(defaultVlessUrl)
        startIdleAnimation()

        btnPower.setOnClickListener {
            if (!isConnected) {
                val prepareIntent = VpnService.prepare(this)
                if (prepareIntent != null) {
                    vpnPermissionLauncher.launch(prepareIntent)
                } else {
                    activateVpn()
                }
            } else {
                deactivateVpn()
            }
        }
    }

    private fun startIdleAnimation() {
        pulseAnimator?.cancel()
        val scaleX = ObjectAnimator.ofFloat(vPulseRing, View.SCALE_X, 0.95f, 1.06f).apply {
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            duration = 1600
        }
        val scaleY = ObjectAnimator.ofFloat(vPulseRing, View.SCALE_Y, 0.95f, 1.06f).apply {
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            duration = 1600
        }
        val alpha = ObjectAnimator.ofFloat(vPulseRing, View.ALPHA, 0.45f, 0.9f).apply {
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            duration = 1600
        }
        pulseAnimator = AnimatorSet().apply {
            interpolator = AccelerateDecelerateInterpolator()
            playTogether(scaleX, scaleY, alpha)
            start()
        }
    }

    private fun startConnectedAnimation() {
        pulseAnimator?.cancel()
        val scaleX = ObjectAnimator.ofFloat(vPulseRing, View.SCALE_X, 1.0f, 1.18f).apply {
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            duration = 850
        }
        val scaleY = ObjectAnimator.ofFloat(vPulseRing, View.SCALE_Y, 1.0f, 1.18f).apply {
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            duration = 850
        }
        val alpha = ObjectAnimator.ofFloat(vPulseRing, View.ALPHA, 0.6f, 1.0f).apply {
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            duration = 850
        }
        pulseAnimator = AnimatorSet().apply {
            interpolator = AccelerateDecelerateInterpolator()
            playTogether(scaleX, scaleY, alpha)
            start()
        }
    }

    private fun activateVpn() {
        val intent = Intent(this, MyVpnService::class.java).apply {
            action = MyVpnService.ACTION_START
            putExtra("VLESS_CONFIG", etVlessConfig.text.toString().trim())
        }
        startService(intent)

        isConnected = true
        tvPowerState.text = "متصل"
        tvPowerHint.text = "اضغط لقطع الاتصال"
        tvStatus.text = "الحالة: متصل ومحمّي • Turkey (TR)"
        tvStatus.setTextColor(0xFF42E8FF.toInt())
        startConnectedAnimation()
    }

    private fun deactivateVpn() {
        val intent = Intent(this, MyVpnService::class.java).apply {
            action = MyVpnService.ACTION_STOP
        }
        startService(intent)

        isConnected = false
        tvPowerState.text = "اتصال"
        tvPowerHint.text = "اضغط للتشغيل"
        tvStatus.text = "الحالة: غير متصل • بانتظار التشغيل"
        tvStatus.setTextColor(0xFFB84DFF.toInt())
        startIdleAnimation()
    }

    override fun onDestroy() {
        pulseAnimator?.cancel()
        super.onDestroy()
    }
}
