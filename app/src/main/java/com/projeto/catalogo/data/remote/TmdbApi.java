package com.projeto.catalogo.data.remote;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface TmdbApi {

    @GET("search/multi")
    Call<TmdbResponse> buscar(@Query("query") String texto,
                              @Query("api_key") String chave,
                              @Query("language") String idioma);

    @GET("trending/all/week")
    Call<TmdbResponse> emAlta(@Query("api_key") String chave,
                              @Query("language") String idioma);
}
