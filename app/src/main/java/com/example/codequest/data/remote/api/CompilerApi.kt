package com.example.codequest.data.remote.api

import com.example.codequest.domain.model.CodeExecutionResult
import com.example.codequest.domain.model.CodeSubmissionRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface CompilerApi {

    @POST("v2/execute")
    suspend fun executeCode(
        @Body request: CodeSubmissionRequest
    ): Response<CodeExecutionResult>
}
