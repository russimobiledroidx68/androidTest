package id.russimobiledroidx.androidtest.repository

import id.russimobiledroidx.androidtest.BuildConfig
import id.russimobiledroidx.androidtest.api.UserApiService
import id.russimobiledroidx.androidtest.database.UserDao
import id.russimobiledroidx.androidtest.database.UserEntity
import id.russimobiledroidx.androidtest.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class UserRepository(private val userDao: UserDao) {

    private val apiService: UserApiService = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(UserApiService::class.java)

    fun getUsers(): Flow<Result<List<User>>> = flow {
        try {
            val cachedUsers = userDao.getAllUsers()
            if (cachedUsers.isNotEmpty()) {
                emit(Result.success(cachedUsers.map { User(it.id, it.name, it.email) }))
            }

            val response = apiService.getUsers()
            if (response.isSuccessful) {
                response.body()?.let { users ->
                    val userEntities = users.map { UserEntity(it.id, it.name, it.email) }
                    userDao.deleteAllUsers()
                    userDao.insertUsers(userEntities)
                    emit(Result.success(users))
                } ?: emit(Result.failure(Exception("Empty response")))
            } else {
                emit(Result.failure(Exception("API Error: ${response.code()}")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}