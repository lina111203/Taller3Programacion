package com.edu.uptc.transaction.model

data class Transaccion(
    var id: Int,
    var clienteId: Int,
    var descripcion: String,
    var valor: Double
)

