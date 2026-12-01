package com.example.sgominutas.auth.domain

import com.example.sgominutas.core.session.Rol

data class Usuario(
    val uid: String,
    val nombre: String,
    val email: String,
    val rol: Rol,
    val activo: Boolean,
    val proveedor: String,
    val fechaAlta: String,
    val ultimoAcceso: String,
)
