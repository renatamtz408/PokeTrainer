package com.example.poketrainer.data

import com.example.poketrainer.data.remote.dto.ApiErrorResponse
import com.google.gson.Gson
import com.example.poketrainer.BuildConfig
import android.util.Log
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(
        val code: Int?,
        val message: String,
        val fieldErrors: Map<String, List<String>> = emptyMap(),
    ) : ApiResult<Nothing>
}

suspend fun <T> safeApiCall(call: suspend () -> T): ApiResult<T> = try {
    ApiResult.Success(call())
} catch (e: HttpException) {
    val body = e.response()?.errorBody()?.string()
    val parsed = runCatching { Gson().fromJson(body, ApiErrorResponse::class.java) }.getOrNull()
    val message = when (e.code()) {
        401 -> parsed?.message ?: "Sesión expirada, inicia sesión de nuevo"
        403 -> "No tienes permiso para esta acción"
        404 -> "Recurso no encontrado"
        422 -> parsed?.message ?: "Revisa los datos del formulario"
        429 -> "Demasiados intentos, espera un minuto"
        else -> "Error del servidor (" + e.code() + ")"
    }
    ApiResult.Error(e.code(), message, parsed?.errors.orEmpty())
} catch (e: IOException) {
    if (BuildConfig.DEBUG) {
        Log.w("PokeTrainerNetwork", "${e.javaClass.simpleName}: ${e.message}")
    }
    val message = when (e) {
        is UnknownHostException -> "No se encontró el servidor. Revisa tu conexión y la URL de la API."
        is SocketTimeoutException -> "El servidor tardó demasiado en responder. Intenta de nuevo."
        is SSLException -> "No se pudo establecer una conexión segura con el servidor."
        else -> "No se pudo conectar con el servidor. Revisa tu conexión e intenta de nuevo."
    }
    ApiResult.Error(null, message)
}
