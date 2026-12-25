package id.vinzz.dynamicisland

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        IslandNotification.createChannel(this)
        setContent {
            MaterialTheme {
                var overlayAllowed by remember { mutableStateOf(Settings.canDrawOverlays(this)) }
                var enabled by remember { mutableStateOf(IslandPrefs.isEnabled(this)) }
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically)
                    ) {
                        Text("Dynamic Island", style = MaterialTheme.typography.headlineMedium)
                        Text("Tahap 1 • Pil dan kontrol ON/OFF")
                        Surface(
                            modifier = Modifier.width(190.dp).height(42.dp),
                            shape = RoundedCornerShape(50),
                            color = androidx.compose.ui.graphics.Color.Black
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(if (enabled) "Dynamic Island aktif" else "Dynamic Island", color = androidx.compose.ui.graphics.Color.White)
                            }
                        }
                        Text(
                            if (overlayAllowed) "Izin tampil di atas aplikasi: sudah aktif"
                            else "Izin tampil di atas aplikasi: belum aktif"
                        )
                        Button(onClick = {
                            if (!Settings.canDrawOverlays(this@MainActivity)) {
                                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:$packageName"))
                                startActivity(intent)
                            } else {
                                overlayAllowed = true
                            }
                        }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (overlayAllowed) "Izin overlay sudah diberikan" else "1. Beri izin overlay")
                        }
                        Button(
                            onClick = {
                                overlayAllowed = Settings.canDrawOverlays(this@MainActivity)
                                if (overlayAllowed) {
                                    IslandPrefs.setEnabled(this@MainActivity, true)
                                    val intent = Intent(this@MainActivity, IslandService::class.java)
                                    ContextCompat.startForegroundService(this@MainActivity, intent)
                                    enabled = true
                                }
                            },
                            enabled = overlayAllowed && !enabled,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("ON • Tampilkan pil") }
                        OutlinedButton(
                            onClick = {
                                stopService(Intent(this@MainActivity, IslandService::class.java))
                                IslandPrefs.setEnabled(this@MainActivity, false)
                                enabled = false
                            },
                            enabled = enabled,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("OFF • Matikan semua") }
                        Text(
                            "Untuk mematikan: tekan OFF. Tile dapat ditambahkan dari panel Setelan Cepat.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            "Catatan: Android dapat meminta izin notifikasi saat aplikasi pertama kali dijalankan. Izin itu hanya untuk pemberitahuan bahwa layanan sedang aktif.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Status izin diperiksa kembali saat layar aplikasi dibuka.
    }
}
