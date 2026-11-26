package com.projeto.catalogo.data.remote;

import com.google.gson.annotations.SerializedName;
import com.projeto.catalogo.model.ItemSalvo;

/** Um título retornado pela API do TMDB. */
public class TmdbResult {

    private static final String BASE_IMAGEM = "https://image.tmdb.org/t/p/w342";

    private int id;
    @SerializedName("media_type")
    private String mediaType;
    private String title;           // filmes
    private String name;            // séries
    @SerializedName("poster_path")
    private String posterPath;
    private String overview;
    @SerializedName("release_date")
    private String releaseDate;
    @SerializedName("first_air_date")
    private String firstAirDate;
    @SerializedName("vote_average")
    private double voteAverage;

    /** Apenas filmes e séries interessam (a busca múltipla também retorna pessoas). */
    public boolean ehFilmeOuSerie() {
        return ItemSalvo.TIPO_FILME.equals(mediaType) || ItemSalvo.TIPO_SERIE.equals(mediaType);
    }

    public ItemSalvo paraItem() {
        ItemSalvo item = new ItemSalvo();
        item.setTmdbId(id);
        item.setTipo(mediaType);
        item.setTitulo(title != null ? title : name);
        item.setPosterUrl(posterPath != null ? BASE_IMAGEM + posterPath : null);
        item.setSinopse(overview);
        String data = releaseDate != null ? releaseDate : firstAirDate;
        item.setAno(data != null && data.length() >= 4 ? data.substring(0, 4) : "");
        item.setNotaTmdb(voteAverage);
        return item;
    }
}
