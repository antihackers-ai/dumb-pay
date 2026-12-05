package com.dumbpay

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class DumbPayApplication

fun main(arguments: Array<String>) {
    runApplication<DumbPayApplication>(*arguments)
}
