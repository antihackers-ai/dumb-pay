package com.dumbpay

import jakarta.servlet.http.Cookie
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class Sessions(private val store: WalletStore) {
    fun start(user: User, response: HttpServletResponse) {
        val token = UUID.randomUUID().toString()
        store.sessions[token] = user.id
        val cookie = Cookie(COOKIE_NAME, token)
        cookie.path = "/"
        cookie.isHttpOnly = true
        cookie.setAttribute("SameSite", "Lax")
        response.addCookie(cookie)
    }

    fun end(request: HttpServletRequest, response: HttpServletResponse) {
        token(request)?.let { store.sessions.remove(it) }
        val cookie = Cookie(COOKIE_NAME, "")
        cookie.path = "/"
        cookie.maxAge = 0
        response.addCookie(cookie)
    }

    fun currentUser(request: HttpServletRequest): User {
        val userId = token(request)?.let { store.sessions[it] } ?: throw failure(HttpStatus.UNAUTHORIZED, "Sign in to continue.")
        return store.users.getValue(userId)
    }

    private fun token(request: HttpServletRequest): String? = request.cookies?.firstOrNull { it.name == COOKIE_NAME }?.value

    companion object {
        const val COOKIE_NAME = "dp_session"
    }
}
