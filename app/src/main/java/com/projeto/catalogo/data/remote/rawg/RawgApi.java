package com.projeto.catalogo.data.remote.rawg;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface RawgApi {

    @GET("games")
    Call<RawgResponse> jogosEmAlta(@Query("key") String apiKey,
                                   @Query("ordering") String ordering,
                                   @Query("page_size") int pageSize);

    @GET("games")
    Call<RawgResponse> jogosPorGenero(@Query("genres") String generoSlug,
                                      @Query("key") String apiKey,
                                      @Query("page_size") int pageSize);

    @GET("games")
    Call<RawgResponse> buscarJogos(@Query("search") String query,
                                   @Query("key") String apiKey,
                                   @Query("page_size") int pageSize);

    @GET("games/{id}")
    Call<RawgGameResult> detalhesJogo(@Path("id") int id,
                                      @Query("key") String apiKey);
}
