package com.example.taxizoom;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface YandexTaxiApi {
    @GET("v2/route")
    Call<YandexRouteResponse> calculateRoute(
            @Query("apikey") String apiKey,
            @Query("clid") String clid,
            @Query("rll") String routePoints,
            @Query("lang") String language
    );
}