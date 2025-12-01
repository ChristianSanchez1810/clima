package com.example.climavibe.utils

/**
 * Wrapper para datos que se exponen a través de LiveData y que deben ser tratados como eventos.
 * Esto previene problemas como mostrar un Toast varias veces en cambios de configuración.
 */
open class Event<out T>(private val content: T) {

    var hasBeenHandled = false
        private set // Permite la lectura externa pero no la escritura

    /**
     * Devuelve el contenido y previene que se vuelva a usar.
     */
    fun getContentIfNotHandled(): T? {
        return if (hasBeenHandled) {
            null
        } else {
            hasBeenHandled = true
            content
        }
    }

    /**
     * Devuelve el contenido, incluso si ya ha sido manejado.
     */
    fun peekContent(): T = content
}
