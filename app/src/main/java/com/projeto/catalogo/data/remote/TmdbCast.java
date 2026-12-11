package com.projeto.catalogo.data.remote;

import com.google.gson.annotations.SerializedName;

public class TmdbCast {

    private int id;
    private String name;
    private String character;

    @SerializedName("profile_path")
    private String profilePath;

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCharacter() {
        return character;
    }

    public String getProfileUrl() {
        if (profilePath == null || profilePath.isEmpty()) return null;
        return "https://image.tmdb.org/t/p/w185" + profilePath;
    }
}
