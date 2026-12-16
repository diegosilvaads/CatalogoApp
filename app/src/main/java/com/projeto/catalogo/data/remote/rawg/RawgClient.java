package com.projeto.catalogo.data.remote.rawg;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/** Cliente Retrofit para consumir a RAWG Video Games API com User-Agent e cabeçalhos apropriados. */
public final class RawgClient {

    private static final String BASE_URL = "https://api.rawg.io/api/";
    public static final String RAWG_KEY = "9b646271c77f48039c3ad8bc9d2551cf";

    private static RawgApi api;

    private RawgClient() {
    }

    public static RawgApi getApi() {
        if (api == null) {
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(chain -> {
                        Request original = chain.request();
                        Request request = original.newBuilder()
                                .header("User-Agent", "MeuCatalogoApp/1.0 (Android)")
                                .header("Accept", "application/json")
                                .method(original.method(), original.body())
                                .build();
                        return chain.proceed(request);
                    })
                    .build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            api = retrofit.create(RawgApi.class);
        }
        return api;
    }
}
