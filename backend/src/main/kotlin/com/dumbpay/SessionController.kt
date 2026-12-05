package com.dumbpay

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

data class SignInRequest(val handle: String, val password: String)

@RestController
class SessionController(
    private val store: WalletStore,
    private val sessions: Sessions,
    private val walletController: WalletController,
) {
    @PostMapping("/api/session")
    fun signIn(@RequestBody signIn: SignInRequest, request: HttpServletRequest, response: HttpServletResponse): MeView {
        val user = store.findUser(signIn.handle)
        if (user == null || user.password != signIn.password) throw failure(HttpStatus.UNAUTHORIZED, "That username and password don't match.")
        sessions.start(user, response)
        return walletController.meView(user)
    }

    @DeleteMapping("/api/session")
    fun signOut(request: HttpServletRequest, response: HttpServletResponse) = sessions.end(request, response)

    @GetMapping("/demo")
    fun sampleAccount(@RequestParam(defaultValue = "/wallet") next: String, response: HttpServletResponse) {
        sessions.start(store.users.getValue("maya-chen"), response)
        response.sendRedirect(if (next.startsWith("/") && !next.startsWith("//")) next else "/wallet")
    }
}
