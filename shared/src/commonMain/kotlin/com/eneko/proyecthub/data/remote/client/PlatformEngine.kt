package com.eneko.proyecthub.data.remote.client

import io.ktor.client.engine.HttpClientEngine

/**
 * Factoría `expect/actual` del engine HTTP por target.
 *
 *  - `androidMain` → OkHttp (mejor integración con el OS Android).
 *  - `jvmMain` → CIO (sin dependencias nativas, ideal para desktop).
 *  - `iosMain` (futuro) → Darwin.
 *
 * Aislar la elección del engine aquí permite que los entry points
 * (`MainActivity`, `Main.kt`) no necesiten importar Ktor. También facilita
 * el testing: en `commonTest` se pasa un `MockEngine` directamente a
 * `AppGraph(engine = MockEngine { ... })` sin tocar este código.
 */
expect fun defaultHttpClientEngine(): HttpClientEngine
