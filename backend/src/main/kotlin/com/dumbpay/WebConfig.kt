package com.dumbpay

import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration
class WebConfig : WebMvcConfigurer {
    private val pages = mapOf(
        "/signin" to "signin",
        "/signup" to "signup",
        "/how-it-works" to "how-it-works",
        "/card" to "card-product",
        "/business" to "business",
        "/security" to "security",
        "/help" to "help",
        "/wallet" to "wallet",
        "/wallet/activity" to "activity",
        "/wallet/activity/{id}" to "activity-detail",
        "/wallet/pay" to "pay",
        "/wallet/split" to "split",
        "/wallet/friends" to "friends",
        "/wallet/card" to "card",
        "/wallet/statements" to "statements",
        "/wallet/notifications" to "notifications",
        "/wallet/settings" to "settings",
    )

    override fun addViewControllers(registry: ViewControllerRegistry) {
        pages.forEach { (path, page) -> registry.addViewController(path).setViewName("forward:/$page.html") }
    }
}
