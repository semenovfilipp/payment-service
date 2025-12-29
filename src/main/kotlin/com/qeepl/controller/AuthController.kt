package com.qeepl.controller

import com.qeepl.dto.AuthRequestDto
import com.qeepl.dto.AuthResponseDto
import com.qeepl.security.JwtService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "API для аутентификации и получения JWT токенов")
class AuthController(
    private val authenticationManager: AuthenticationManager,
    private val userDetailsService: UserDetailsService,
    private val jwtService: JwtService
) {

    @PostMapping("/login")
    @Operation(
        summary = "Получить JWT токен",
        description = "Аутентифицирует пользователя и возвращает JWT токен для дальнейшего использования"
    )
    fun login(@Valid @RequestBody request: AuthRequestDto): ResponseEntity<AuthResponseDto> {
        try {
            authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken(request.username, request.password)
            )
        } catch (e: BadCredentialsException) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(null)
        }

        val userDetails = userDetailsService.loadUserByUsername(request.username)
        val token = jwtService.generateToken(userDetails)
        val roles = userDetails.authorities.map { it.authority }

        val response = AuthResponseDto(
            token = token,
            username = userDetails.username,
            roles = roles
        )

        return ResponseEntity.ok(response)
    }
}
