package it.ecfop.bakerypos.data.repository

import it.ecfop.bakerypos.data.remote.BakeryApiService
import it.ecfop.bakerypos.data.remote.dto.TokenDto

class AuthRepository(
    private val api: BakeryApiService
) {
    suspend fun login(username: String, password: String): TokenDto {
        return api.login(username, password)
    }
}
