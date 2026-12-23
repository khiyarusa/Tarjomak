package com.tarjomak.app.core

/**
 * Kotlin mirror of the Rust contract. The generated UniFFI bindings are
 * produced by the native CI job; this small surface keeps UI wiring decoupled
 * from generated code and easy to fake in tests.
 */
interface CoreBridge {
    val contractVersion: Int
    val coreVersion: String
    fun hello(name: String): String
    fun isContractCompatible(peerVersion: Int): Boolean
}

object CoreContract {
    const val VERSION: Int = 1
}

/** Deterministic JVM implementation used when native libraries are not loaded in unit tests. */
class FakeCoreBridge : CoreBridge {
    override val contractVersion: Int = CoreContract.VERSION
    override val coreVersion: String = "fake-0.1.0"
    override fun hello(name: String): String {
        val trimmed = name.trim()
        return if (trimmed.isEmpty()) {
            "Hello from Tarjomak core"
        } else {
            "Hello, $trimmed, from Tarjomak core"
        }
    }

    override fun isContractCompatible(peerVersion: Int): Boolean = peerVersion == CoreContract.VERSION
}
