package com.jeevabindu.app.data.remote

import com.jeevabindu.app.model.EmailRequest
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface EmailApiService {
    @POST("api/v1.0/email/send")
    suspend fun sendEmail(@Body request: EmailRequest): Response<ResponseBody>
}
