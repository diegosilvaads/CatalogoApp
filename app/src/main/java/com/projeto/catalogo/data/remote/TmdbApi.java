package com.projeto.catalogo.data.remote;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface TmdbApi {

    @GET("search/multi")
    Call<TmdbResponse> buscar(@Query("query") String texto,
                              @Query("api_key") String chave,
                              @Query("language") String idioma);

    @GET("trending/all/week")
    Call<TmdbResponse> emAlta(@Query("api_key") String chave,
                              @Query("language") String idioma);

    @GET("discover/movie")
    Call<TmdbResponse> descobrirFilmes(@Query("api_key") String chave,
                                       @Query("language") String idioma,
                                       @Query("watch_region") String regiao,
                                       @Query("with_watch_providers") String provedores,
                                       @Query("sort_by") String ordenacao);

    @GET("discover/movie")
    Call<TmdbResponse> descobrirFilmesPorGenero(@Query("api_key") String chave,
                                               @Query("language") String idioma,
                                               @Query("with_genres") String generoId,
                                               @Query("sort_by") String ordenacao);

    @GET("discover/tv")
    Call<TmdbResponse> descobrirSeriesPorGenero(@Query("api_key") String chave,
                                               @Query("language") String idioma,
                                               @Query("with_genres") String generoId,
                                               @Query("sort_by") String ordenacao);

    @GET("movie/{movie_id}")
    Call<TmdbDetalhesResponse> buscarDetalhesFilme(@Path("movie_id") int idFilme,
                                                  @Query("api_key") String chave,
                                                  @Query("language") String idioma,
                                                  @Query("append_to_response") String appendToResponse);

    @GET("tv/{tv_id}")
    Call<TmdbDetalhesResponse> buscarDetalhesSerie(@Path("tv_id") int idSerie,
                                                 @Query("api_key") String chave,
                                                 @Query("language") String idioma,
                                                 @Query("append_to_response") String appendToResponse);

    @GET("movie/{movie_id}/recommendations")
    Call<TmdbResponse> buscarRecomendacoesFilme(@Path("movie_id") int idFilme,
                                                @Query("api_key") String chave,
                                                @Query("language") String idioma);

    @GET("tv/{tv_id}/recommendations")
    Call<TmdbResponse> buscarRecomendacoesSerie(@Path("tv_id") int idSerie,
                                               @Query("api_key") String chave,
                                               @Query("language") String idioma);

    @GET("movie/{movie_id}/videos")
    Call<TmdbVideoResponse> buscarVideosFilme(@Path("movie_id") int idFilme,
                                              @Query("api_key") String chave,
                                              @Query("language") String idioma);

    @GET("tv/{tv_id}/videos")
    Call<TmdbVideoResponse> buscarVideosSerie(@Path("tv_id") int idSerie,
                                            @Query("api_key") String chave,
                                            @Query("language") String idioma);
}
