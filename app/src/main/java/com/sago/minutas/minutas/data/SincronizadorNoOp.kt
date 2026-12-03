package com.sago.minutas.minutas.data

import com.sago.minutas.minutas.domain.Sincronizador
import javax.inject.Inject

/**
 * Implementacion temporal de WP16: aun no sube nada. WP17 la reemplaza por
 * una que encola `SyncPendientesWorker` en WorkManager.
 */
class SincronizadorNoOp @Inject constructor() : Sincronizador {

    override fun encolarSincronizacion() = Unit

    override fun reintentarPendientes() = Unit
}
