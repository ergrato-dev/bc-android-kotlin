package dev.bitacora

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : ComponentActivity() {
    private val camera = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val session = Session(getSharedPreferences("session", MODE_PRIVATE))
        if (session.token == null) session.token = getString(R.string.sync_token)
        val status = TextView(this).apply { text = if (session.token == null) getString(R.string.not_paired) else getString(R.string.app_name) }
        val photo = Button(this).apply {
            setText(R.string.take_photo)
            setOnClickListener { camera.launch(Manifest.permission.CAMERA) }
        }
        val logOut = Button(this).apply {
            setText(R.string.log_out)
            setOnClickListener { sendBroadcast(Intent(WipeReceiver.ACTION).setPackage(packageName)) }
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            for (view in listOf(status, photo, logOut)) addView(view)
        })
    }
}
