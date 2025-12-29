package com.qeepl.dto

data class AuthResponseDto(
    val token: String,
    val username: String,
    val roles: List<String>
)
