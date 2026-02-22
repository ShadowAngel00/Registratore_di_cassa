package it.ecfop.bakerypos

import android.app.Application
import it.ecfop.bakerypos.data.remote.BakeryApiService
import it.ecfop.bakerypos.data.repository.AuthRepository
import it.ecfop.bakerypos.data.repository.ProductsRepository
import it.ecfop.bakerypos.data.repository.SalesRepository
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ServiceLocator {
    private var token: String? = null

    fun setToken(value: String) {
        token = value
    }

    fun getToken(): String {
        return token.orEmpty()
    }

    lateinit var api: BakeryApiService
        private set
    lateinit var authRepository: AuthRepository
        private set
    lateinit var productsRepository: ProductsRepository
        private set
    lateinit var salesRepository: SalesRepository
        private set
}

class BakeryPosApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val client = OkHttpClient.Builder().build()
        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:8000/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val api = retrofit.create(BakeryApiService::class.java)
        val tokenProvider = { ServiceLocator.getToken() }
        ServiceLocator.api = api
        ServiceLocator.authRepository = AuthRepository(api)
        ServiceLocator.productsRepository = ProductsRepository(api, tokenProvider)
        ServiceLocator.salesRepository = SalesRepository(api, tokenProvider)
    }
}
