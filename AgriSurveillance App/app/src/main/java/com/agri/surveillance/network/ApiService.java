package com.agri.surveillance.network;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import java.util.Map;

public interface ApiService {

    @GET("status")
    Call<Map<String, String>> getStatus();

    @Multipart
    @POST("detect")
    Call<Map<String, String>> detect(
            @Part MultipartBody.Part image
    );

    @POST("command")
    Call<Map<String, String>> sendCommand(
            @Body Map<String, String> command
    );
}