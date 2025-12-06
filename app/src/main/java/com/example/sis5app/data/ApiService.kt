package com.example.sis5app.data
import retrofit2.http.GET
import retrofit2.http.Query
data class QuoteApiModel(
    val _id: String,
    val content: String,
    val author: String
)
data class QuotesResponse(
    val count: Int,
    val totalCount: Int,
    val page: Int,
    val totalPages: Int,
    val results: List<QuoteApiModel>
)

interface ApiService {

    @GET("quotes")
    suspend fun getQuotes(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 30
    ): QuotesResponse
}
