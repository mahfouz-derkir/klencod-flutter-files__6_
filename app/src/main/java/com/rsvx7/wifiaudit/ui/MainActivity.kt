package com.rsvx7.wifiaudit.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.wifi.WifiManager
import android.os.Bundle
import android.text.TextUtils
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.rsvx7.wifiaudit.R
import com.rsvx7.wifiaudit.data.KeyRepository
import com.rsvx7.wifiaudit.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val adapter = KeyAdapter()

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) prefillFromWifi()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvKeys.layoutManager = LinearLayoutManager(this)
        binding.rvKeys.adapter = adapter

        binding.btnAnalyze.setOnClickListener { analyze() }
        binding.btnClear.setOnClickListener {
            binding.etSsid.text?.clear()
            binding.etBssid.text?.clear()
            adapter.submit(emptyList())
            binding.tvStatus.text = getString(R.string.status_idle)
        }

        if (hasLocation()) prefillFromWifi() else requestLocation()
    }

    private fun hasLocation() = ContextCompat.checkSelfPermission(
        this, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    private fun requestLocation() = permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)

    @Suppress("DEPRECATION", "MissingPermission")
    private fun prefillFromWifi() {
        val wm = applicationContext.getSystemService(android.content.Context.WIFI_SERVICE) as? WifiManager ?: return
        val info = wm.connectionInfo ?: return
        if (!TextUtils.isEmpty(info.ssid)) {
            binding.etSsid.setText(info.ssid.trim('"'))
        }
        if (!TextUtils.isEmpty(info.bssid)) {
            binding.etBssid.setText(info.bssid)
        }
    }

    private fun analyze() {
        val ssid = binding.etSsid.text?.toString().orEmpty().trim()
        val bssid = binding.etBssid.text?.toString().orEmpty().trim()

        if (ssid.isEmpty()) {
            binding.etSsid.error = getString(R.string.err_ssid_required)
            return
        }
        binding.etSsid.error = null

        binding.btnAnalyze.isEnabled = false
        binding.progress.visibility = android.view.View.VISIBLE
        binding.tvStatus.text = getString(R.string.status_working)

        lifecycleScope.launch {
            val result = withContext(Dispatchers.Default) { KeyRepository.generate(ssid, bssid) }
            adapter.submit(result)
            binding.progress.visibility = android.view.View.GONE
            binding.btnAnalyze.isEnabled = true
            binding.tvStatus.text = getString(R.string.status_done, result.size)
        }
    }
}
