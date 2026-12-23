package com.resolutionfirepro.app

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.net.Uri
import android.os.IBinder
import android.os.RemoteException
import rikka.shizuku.Shizuku

object ShizukuManager {

    private const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
    private const val REQUEST_CODE_PERMISSION = 1001

    @Volatile
    private var service: IFireService? = null
    private var bound = false
    private var pendingCallback: ((Boolean) -> Unit)? = null

    private val userServiceArgs = Shizuku.UserServiceArgs(
        ComponentName(BuildConfig.APPLICATION_ID, FireService::class.java.name)
    )
        .daemon(false)
        .processNameSuffix("fire_service")
        .debuggable(false)
        .version(1)

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            if (binder != null) {
                service = IFireService.Stub.asInterface(binder)
                bound = true
                pendingCallback?.invoke(true)
                pendingCallback = null
            } else {
                pendingCallback?.invoke(false)
                pendingCallback = null
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            service = null
            bound = false
        }
    }

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == REQUEST_CODE_PERMISSION) {
            val granted = grantResult == PackageManager.PERMISSION_GRANTED
            pendingCallback?.invoke(granted)
            pendingCallback = null
        }
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        service = null
        bound = false
    }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        // Binder recebido
    }

    fun init(context: Context) {
        Shizuku.addRequestPermissionResultListener(permissionListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        Shizuku.addBinderReceivedListener(binderReceivedListener)
    }

    fun isShizukuInstalled(context: Context): Boolean {
        return try {
            context.packageManager.getPackageInfo(SHIZUKU_PACKAGE, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    fun isShizukuRunning(): Boolean {
        return try {
            Shizuku.pingBinder()
        } catch (e: Throwable) {
            false
        }
    }

    fun hasPermission(): Boolean {
        return try {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (e: Throwable) {
            false
        }
    }

    fun openShizuku(context: Context) {
        try {
            val intent = context.packageManager.getLaunchIntentForPackage(SHIZUKU_PACKAGE)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            } else {
                val marketIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=$SHIZUKU_PACKAGE")
                ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                context.startActivity(marketIntent)
            }
        } catch (e: Exception) {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$SHIZUKU_PACKAGE")
            ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            context.startActivity(webIntent)
        }
    }

    fun requestPermission(callback: (Boolean) -> Unit) {
        pendingCallback = callback
        if (!isShizukuRunning()) {
            callback(false)
            pendingCallback = null
            return
        }
        if (hasPermission()) {
            callback(true)
            pendingCallback = null
            return
        }
        try {
            Shizuku.requestPermission(REQUEST_CODE_PERMISSION)
        } catch (e: Throwable) {
            callback(false)
            pendingCallback = null
        }
    }

    fun bindService(context: Context, callback: (Boolean) -> Unit) {
        if (service != null && bound) {
            callback(true)
            return
        }
        pendingCallback = callback
        try {
            Shizuku.bindUserService(userServiceArgs, serviceConnection)
        } catch (e: Throwable) {
            pendingCallback?.invoke(false)
            pendingCallback = null
        }
    }

    fun execShell(command: String): String {
        val svc = service
        if (svc == null || !bound) {
            return "ERRO: Serviço Shizuku não conectado"
        }
        return try {
            svc.exec(command) ?: ""
        } catch (e: RemoteException) {
            "ERRO: ${e.message}"
        } catch (e: Throwable) {
            "ERRO: ${e.message}"
        }
    }

    fun isServiceReady(): Boolean = service != null && bound
}
