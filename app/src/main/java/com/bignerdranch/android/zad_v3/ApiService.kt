package com.bignerdranch.android.zad_v3
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

object ApiService {
    private const val API_KEY = "6fb5458bf9f84e2c87d7066f15b77fbf"
    private const val BASE_URL = "https://api.spoonacular.com/"

    private val api = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(SpoonacularApi::class.java)

    suspend fun searchRecipes(query: String): List<Recipe> {
        val response = api.searchRecipes(API_KEY, query, 5)
        return response.results.map { Recipe(it.id, it.title, it.image) }
    }

    suspend fun getRecipeDetails(id: Int): RecipeDetail {
        return api.getRecipeDetails(id, API_KEY)
    }
}

interface SpoonacularApi {
    @GET("recipes/complexSearch")
    suspend fun searchRecipes(
        @Query("apiKey") apiKey: String,
        @Query("query") query: String,
        @Query("number") number: Int
    ): RecipeSearchResponse

    @GET("recipes/{id}/information")
    suspend fun getRecipeDetails(
        @Path("id") id: Int,
        @Query("apiKey") apiKey: String
    ): RecipeDetail
}

data class RecipeSearchResponse(val results: List<RecipeResult>)
data class RecipeResult(val id: Int, val title: String, val image: String)

data class RecipeDetail(
    val id: Int,
    val title: String,
    val image: String,
    val nutrition: Nutrition
) {
    fun toRecipe(): Recipe {
        val calories = nutrition.nutrients.find { it.name == "Calories" }?.amount?.toInt() ?: 0
        return Recipe(id, title, image, calories)
    }
}

data class Nutrition(val nutrients: List<Nutrient>)
data class Nutrient(val name: String, val amount: Double)