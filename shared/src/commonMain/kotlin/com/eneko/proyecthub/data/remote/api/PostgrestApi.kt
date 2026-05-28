package com.eneko.proyecthub.data.remote.api

import com.eneko.proyecthub.core.network.SupabaseConfig
import com.eneko.proyecthub.data.remote.client.PostgrestAccept
import com.eneko.proyecthub.data.remote.client.PostgrestPrefer
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody

/**
 * Base reutilizable por todas las APIs PostgREST específicas (`projects`,
 * `applications`, …). Encapsula los patrones recurrentes:
 *
 *  - GET con filtros estilo `?status=eq.validated&tech_stack=cs.{Kotlin,Ktor}`.
 *  - PATCH con `Prefer: return=representation` para recuperar la fila.
 *  - POST a la tabla (INSERT) y a `/rpc/...` (función).
 *
 * Cada repositorio extiende esta base, pasa el nombre de tabla y decodifica
 * en su propio DTO via los métodos `reified`.
 */
internal abstract class PostgrestApi(
    protected val client: HttpClient,
    protected val config: SupabaseConfig,
    protected val table: String,
) {
    protected val tableUrl: String get() = "${config.restBaseUrl}/$table"

    /**
     * GET sobre la tabla. `filters` es una lista de pares clave/valor ya
     * formateados estilo PostgREST (`"status" to "eq.validated"`,
     * `"tech_stack" to "cs.{Kotlin,Ktor}"`).
     */
    protected suspend inline fun <reified R> selectMany(
        filters: List<Pair<String, String>> = emptyList(),
        order: String? = null,
        rangeFrom: Int? = null,
        rangeTo: Int? = null,
        columns: String = "*",
        configure: HttpRequestBuilder.() -> Unit = {},
    ): List<R> = client.get(tableUrl) {
        parameter("select", columns)
        filters.forEach { (k, v) -> parameter(k, v) }
        order?.let { parameter("order", it) }
        if (rangeFrom != null && rangeTo != null) {
            header("Range-Unit", "items")
            header("Range", "$rangeFrom-$rangeTo")
        }
        configure()
    }.body()

    /** GET de una única fila esperando objeto JSON (no array). */
    protected suspend inline fun <reified R> selectSingle(
        filters: List<Pair<String, String>>,
        columns: String = "*",
    ): R = client.get(tableUrl) {
        parameter("select", columns)
        filters.forEach { (k, v) -> parameter(k, v) }
        header("Accept", PostgrestAccept.SINGLE_OBJECT)
    }.body()

    /**
     * INSERT devolviendo la fila ya escrita.
     *
     * `Prefer: return=representation` le pide a PostgREST que devuelva la fila
     * insertada. `Accept: application/vnd.pgrst.object+json` hace que la
     * devuelva como objeto JSON único (no array).
     *
     * ⚠️ `params=single-object` es un hint EXCLUSIVO de llamadas RPC `/rpc/...`.
     * No se incluye aquí: en operaciones de tabla PostgREST lo ignoraría en el
     * mejor caso, y en versiones más estrictas podría devolver un 400.
     */
    protected suspend inline fun <reified R> insertOne(payload: Any): R =
        client.post(tableUrl) {
            header("Prefer", PostgrestPrefer.RETURN_REPRESENTATION)
            header("Accept", PostgrestAccept.SINGLE_OBJECT)
            setBody(payload)
        }.body()

    /**
     * PATCH con filtros y body parcial. Devuelve la fila resultante.
     *
     * Mismo razonamiento que [insertOne]: solo `return=representation` en Prefer
     * y `Accept: application/vnd.pgrst.object+json` para recibir un objeto único.
     * Si el filtro + RLS no afectan ninguna fila, PostgREST responde 406 y
     * [runCatchingDomain] lo traduce a [DomainException.NotFound].
     */
    protected suspend inline fun <reified R> updateOne(
        filters: List<Pair<String, String>>,
        payload: Any,
    ): R = client.patch(tableUrl) {
        filters.forEach { (k, v) -> parameter(k, v) }
        header("Prefer", PostgrestPrefer.RETURN_REPRESENTATION)
        header("Accept", PostgrestAccept.SINGLE_OBJECT)
        setBody(payload)
    }.body()

    /** PATCH sin esperar respuesta (`Prefer: return=minimal`). */
    protected suspend fun updateNoReturn(
        filters: List<Pair<String, String>>,
        payload: Any,
    ) {
        client.patch(tableUrl) {
            filters.forEach { (k, v) -> parameter(k, v) }
            header("Prefer", PostgrestPrefer.RETURN_MINIMAL)
            setBody(payload)
        }
    }

    /** POST a `/rpc/<function>`. */
    protected suspend inline fun <reified R> rpc(function: String, params: Any): R =
        client.post("${config.restBaseUrl}/rpc/$function") { setBody(params) }.body()
}
