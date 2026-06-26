package com.studyflow.data.network;

import com.studyflow.model.OllamaRequest;
import com.studyflow.model.OllamaResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface OllamaApiService {

    @POST("api/generate")
    Call<OllamaResponse> generate(@Body OllamaRequest request);
}
