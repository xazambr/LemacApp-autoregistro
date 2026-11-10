package com.example.lemacapp.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class RecordatorioReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        NotificationHelper.crearCanalNotificacion(context)
        NotificationHelper.mostrarNotificacionGenerica(context)
    }
}