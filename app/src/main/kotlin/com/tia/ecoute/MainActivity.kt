package com.tia.ecoute

import android.Manifest
import android.app.RecoverableSecurityException
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.IntentSenderRequest
import com.tia.ecoute.data.Track
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.tia.ecoute.ui.TiaRoot
import com.tia.ecoute.ui.TiaTheme

class MainActivity : ComponentActivity() {

    private val vm: MainViewModel by viewModels()

    private val permLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            vm.hasPermission = hasAudioPermission()
            if (vm.hasPermission) vm.refresh()
        }

    private var pendingDelete: List<Track> = emptyList()

    private val deleteLauncher =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { res ->
            val list = pendingDelete
            pendingDelete = emptyList()
            if (res.resultCode == RESULT_OK && list.isNotEmpty()) {
                if (Build.VERSION.SDK_INT < 30) {
                    list.forEach {
                        try {
                            contentResolver.delete(it.uri, null, null)
                        } catch (_: Exception) {
                        }
                    }
                }
                vm.onFilesDeleted(list.map { it.id }.toSet())
            }
        }

    private fun deleteTracks(list: List<Track>) {
        pendingDelete = list
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                val pi = MediaStore.createDeleteRequest(contentResolver, list.map { it.uri })
                deleteLauncher.launch(IntentSenderRequest.Builder(pi.intentSender).build())
            } else {
                var done = true
                for (t in list) {
                    try {
                        contentResolver.delete(t.uri, null, null)
                    } catch (e: SecurityException) {
                        if (Build.VERSION.SDK_INT >= 29 && e is RecoverableSecurityException) {
                            deleteLauncher.launch(IntentSenderRequest.Builder(e.userAction.actionIntent.intentSender).build())
                            done = false
                            break
                        } else {
                            throw e
                        }
                    }
                }
                if (done) {
                    pendingDelete = emptyList()
                    vm.onFilesDeleted(list.map { it.id }.toSet())
                }
            }
        } catch (e: Exception) {
            pendingDelete = emptyList()
            Toast.makeText(this, "Suppression impossible : ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun audioPermission(): String =
        if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
        else Manifest.permission.READ_EXTERNAL_STORAGE

    private fun hasAudioPermission(): Boolean =
        ContextCompat.checkSelfPermission(this, audioPermission()) == PackageManager.PERMISSION_GRANTED

    private fun requestPermissions() {
        val list = mutableListOf(audioPermission())
        if (Build.VERSION.SDK_INT >= 33) list.add(Manifest.permission.POST_NOTIFICATIONS)
        if (Build.VERSION.SDK_INT <= 28) list.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        permLauncher.launch(list.toTypedArray())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        vm.deleter = { deleteTracks(it) }
        vm.hasPermission = hasAudioPermission()
        vm.connect()
        if (vm.hasPermission) vm.refresh()
        setContent {
            TiaTheme {
                TiaRoot(vm) { requestPermissions() }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        vm.hasPermission = hasAudioPermission()
        if (vm.hasPermission) vm.refresh()
    }

    override fun onStop() {
        vm.persist()
        super.onStop()
    }
}
