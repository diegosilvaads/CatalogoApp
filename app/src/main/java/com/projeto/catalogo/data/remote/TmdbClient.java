package com.projeto.catalogo.data.remote;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class TmdbClient {

    private static TmdbApi api;

    private TmdbClient() {
    }

    public static synchronized TmdbApi getApi() {
        if (api == null) {
            api = new Retrofit.Builder()
                    .baseUrl("https://api.themoviedb.org/3/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(TmdbApi.class);
        }
        return api;
    }
}
