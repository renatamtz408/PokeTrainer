package com.example.poketrainer.data.repository

import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.PokeApiService
import com.example.poketrainer.data.remote.dto.PageResponse
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.data.remote.dto.UpdateTrainerRequest
import com.example.poketrainer.data.safeApiCall
import kotlinx.coroutines.flow.Flow

class TrainerRepository(
    private val api: PokeApiService,
    private val tokenManager: TokenManager,
) {

    val trainerId: Flow<Int?> = tokenManager.trainerId //guarda el id actual

    suspend fun getTrainers(page: Int = 1): ApiResult<PageResponse<TrainerDto>> {
        return safeApiCall { api.getTrainers(page) }//lista de entrenadores
    }

    suspend fun getTrainer(id: Int): ApiResult<TrainerDto> {
        val result = safeApiCall { api.getTrainer(id) }
        return when (result) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }//consulta 1 entrenador con su id
    }

    suspend fun updateTrainer(id: Int, request: UpdateTrainerRequest): ApiResult<TrainerDto> {
        val result = safeApiCall { api.updateTrainer(id, request) }
        return when (result) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun deleteTrainer(id: Int): ApiResult<Unit> {
        return when (val result = safeApiCall { api.deleteTrainer(id) }) {
            is ApiResult.Success -> ApiResult.Success(Unit)
            is ApiResult.Error -> result
        }
    }
}
