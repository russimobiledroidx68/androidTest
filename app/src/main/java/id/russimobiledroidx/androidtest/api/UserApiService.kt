package id.russimobiledroidx.androidtest.api

import id.russimobiledroidx.androidtest.model.User
import retrofit2.Response
import retrofit2.http.GET

interface UserApiService {
    @GET("users")
    suspend fun getUsers(): Response<List<User>>
}