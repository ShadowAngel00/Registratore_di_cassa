package it.ecfop.bakerypos.data.remote

import it.ecfop.bakerypos.data.remote.dto.CashSessionCloseDto
import it.ecfop.bakerypos.data.remote.dto.CashSessionDto
import it.ecfop.bakerypos.data.remote.dto.CashSessionOpenDto
import it.ecfop.bakerypos.data.remote.dto.ProductDto
import it.ecfop.bakerypos.data.remote.dto.ReceiptCreateDto
import it.ecfop.bakerypos.data.remote.dto.ReceiptDto
import it.ecfop.bakerypos.data.remote.dto.TokenDto
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface BakeryApiService {

    @FormUrlEncoded
    @POST("auth/token")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String,
        @Field("grant_type") grantType: String = "password"
    ): TokenDto

    @GET("products")
    suspend fun getProducts(
        @Header("Authorization") authHeader: String
    ): List<ProductDto>

    @POST("cash-sessions/open")
    suspend fun openCashSession(
        @Header("Authorization") authHeader: String,
        @Body body: CashSessionOpenDto
    ): CashSessionDto

    @POST("cash-sessions/{sessionId}/close")
    suspend fun closeCashSession(
        @Header("Authorization") authHeader: String,
        @Path("sessionId") sessionId: Int,
        @Body body: CashSessionCloseDto
    ): CashSessionDto

    @POST("receipts")
    suspend fun createReceipt(
        @Header("Authorization") authHeader: String,
        @Body body: ReceiptCreateDto
    ): ReceiptDto
}
