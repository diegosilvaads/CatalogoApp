package com.projeto.catalogo.data.remote;

import com.google.gson.annotations.SerializedName;

public class TmdbProvider {

    @SerializedName("provider_id")
    private int providerId;

    @SerializedName("provider_name")
    private String providerName;

    @SerializedName("logo_path")
    private String logoPath;

    public int getProviderId() {
        return providerId;
    }

    public String getProviderName() {
        return providerName;
    }

    public String getLogoUrl() {
        if (logoPath == null || logoPath.isEmpty()) return null;
        return "https://image.tmdb.org/t/p/w92" + logoPath;
    }
}
