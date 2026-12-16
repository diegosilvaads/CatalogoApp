package com.projeto.catalogo.data.remote.rawg;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/** Cliente Retrofit para consumir a RAWG Video Games API. */
public final class RawgClient {

    private static final String BASE_URL = "https://api.rawg.io/api/";
    public static final String RAWG_KEY = "9b646271c77f48039c3ad8bc9d2551cf"; // Chave pública de demonstração RAWG

    private static RawgApi api;

    private RawgClient() {
    }

    public static RawgApi getApi() {
        if (api == null) {
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            api = retrofit.create(RawgApi.class);
        }
        return api;
    }
}
