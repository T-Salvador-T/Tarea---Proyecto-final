// Request.kt
package edu.udb.sv

import java.util.Date

data class Request(
    var id: String = "", // ← CAMBIA 'val' por 'var'
    val userId: String = "",
    val petId: String = "",
    val petName: String = "",
    val petType: String = "", // "dog" o "cat"
    val userName: String = "",
    val userEmail: String = "",
    val userPhone: String = "",
    val userAddress: String = "",
    val reason: String = "",
    val status: String = "pending", // pending, approved, rejected
    val createdAt: Long = Date().time,
    val processedAt: Long? = null,
    val processedBy: String? = null
) {
    // Constructor sin parámetros necesario para Firebase
    constructor() : this("", "", "", "", "", "", "", "", "", "", "pending", Date().time, null, null)
}