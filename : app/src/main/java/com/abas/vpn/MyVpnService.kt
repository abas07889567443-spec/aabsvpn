package com.abas.vpn

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor

class MyVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null

    companion object {
        const val ACTION_START = "com.abas.vpn.START"
        const val ACTION_STOP = "com.abas.vpn.STOP"
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val config = intent.getStringExtra("VLESS_CONFIG") ?: ""
                establishVpnTunnel(config)
            }
            ACTION_STOP -> {
                closeVpnTunnel()
                stopSelf()
            }
        }
        return START_STICKY
    }

    private fun establishVpnTunnel(vlessConfig: String) {
        if (vpnInterface != null) return
        val builder = Builder()
            .setSession("عباس غركان")
            .addAddress("10.10.0.2", 32)
            .addRoute("0.0.0.0", 0)
            .addDnsServer("1.1.1.1")
            .setMtu(1400)

        vpnInterface = builder.establish()
    }

    private fun closeVpnTunnel() {
        try {
            vpnInterface?.close()
            vpnInterface = null
        } catch (_: Exception) {
        }
    }

    override fun onDestroy() {
        closeVpnTunnel()
        super.onDestroy()
    }
}
