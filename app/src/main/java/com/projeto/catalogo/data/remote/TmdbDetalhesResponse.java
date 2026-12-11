package com.projeto.catalogo.data.remote;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class TmdbDetalhesResponse {

    private int id;
    private String title;
    private String name;

    @SerializedName("backdrop_path")
    private String backdropPath;

    @SerializedName("poster_path")
    private String posterPath;

    private String overview;

    @SerializedName("vote_average")
    private double voteAverage;

    @SerializedName("release_date")
    private String releaseDate;

    @SerializedName("first_air_date")
    private String firstAirDate;

    private int runtime;

    @SerializedName("number_of_seasons")
    private int numberOfSeasons;

    private List<Genre> genres;

    private TmdbVideoResponse videos;

    private Credits credits;

    @SerializedName("watch/providers")
    private TmdbWatchProvidersResponse watchProviders;

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return title != null && !title.isEmpty() ? title : name;
    }

    public String getBackdropUrl() {
        if (backdropPath == null || backdropPath.isEmpty()) return null;
        return "https://image.tmdb.org/t/p/w780" + backdropPath;
    }

    public String getPosterUrl() {
        if (posterPath == null || posterPath.isEmpty()) return null;
        return "https://image.tmdb.org/t/p/w500" + posterPath;
    }

    public String getOverview() {
        return overview;
    }

    public double getVoteAverage() {
        return voteAverage;
    }

    public String getAno() {
        String data = releaseDate != null && !releaseDate.isEmpty() ? releaseDate : firstAirDate;
        if (data != null && data.length() >= 4) {
            return data.substring(0, 4);
        }
        return "";
    }

    public String getInfoDuracaoOuTemporadas() {
        if (runtime > 0) {
            int horas = runtime / 60;
            int minutos = runtime % 60;
            if (horas > 0) {
                return horas + "h " + minutos + "m";
            }
            return minutos + " min";
        } else if (numberOfSeasons > 0) {
            return numberOfSeasons + (numberOfSeasons == 1 ? " Temporada" : " Temporadas");
        }
        return "";
    }

    public List<Genre> getGenres() {
        return genres != null ? genres : new ArrayList<>();
    }

    public List<TmdbCast> getElencoPrincipal() {
        if (credits != null && credits.cast != null) {
            int limite = Math.min(10, credits.cast.size());
            return credits.cast.subList(0, limite);
        }
        return new ArrayList<>();
    }

    public TmdbWatchProvidersResponse.RegionProviders getProvedoresBrasil() {
        return watchProviders != null ? watchProviders.getBR() : null;
    }

    public String getTrailerKey() {
        if (videos != null && videos.getResults() != null) {
            for (TmdbVideoResult v : videos.getResults()) {
                if ("YouTube".equalsIgnoreCase(v.getSite()) &&
                        ("Trailer".equalsIgnoreCase(v.getType()) || "Teaser".equalsIgnoreCase(v.getType()))) {
                    return v.getKey();
                }
            }
            for (TmdbVideoResult v : videos.getResults()) {
                if ("YouTube".equalsIgnoreCase(v.getSite()) && v.getKey() != null) {
                    return v.getKey();
                }
            }
        }
        return null;
    }

    public static class Genre {
        private int id;
        private String name;

        public String getName() {
            return name;
        }
    }

    public static class Credits {
        private List<TmdbCast> cast;
    }
}
