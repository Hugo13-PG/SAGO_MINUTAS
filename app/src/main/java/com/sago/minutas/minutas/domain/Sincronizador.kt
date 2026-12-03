package com.sago.minutas.minutas.domain

/**
 * Punto de entrada para subir las minutas locales pendientes.
 *
 * En WP16 la implementacion es un no-op; WP17 la conecta a WorkManager.
 */
interface Sincronizador {

    /** Encola la sincronizacion de las minutas con `pendienteSync = true`. */
    fun encolarSincronizacion()

    /** Reintento manual disparado desde el boton "Reintentar" de la lista. */
    fun reintentarPendientes()
}
