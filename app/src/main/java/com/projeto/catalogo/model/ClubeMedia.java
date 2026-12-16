package com.projeto.catalogo.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

/** Entidade representando um Clube do Filme/Série/Jogo. */
@Entity(tableName = "clubes")
public class ClubeMedia implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    private String nomeClube = "";

    private long usuarioCriadorId;
    private int tmdbId;
    private String tipoMedia = "";
    private String tituloMedia = "";
    private String posterUrl = "";
    private String prazoData = "";
    private int progressoTotal = 100;
    private long dataCriacao;

    public ClubeMedia() {
        this.dataCriacao = System.currentTimeMillis();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @NonNull
    public String getNomeClube() {
        return nomeClube;
    }

    public void setNomeClube(@NonNull String nomeClube) {
        this.nomeClube = nomeClube;
    }

    public long getUsuarioCriadorId() {
        return usuarioCriadorId;
    }

    public void setUsuarioCriadorId(long usuarioCriadorId) {
        this.usuarioCriadorId = usuarioCriadorId;
    }

    public int getTmdbId() {
        return tmdbId;
    }

    public void setTmdbId(int tmdbId) {
        this.tmdbId = tmdbId;
    }

    public String getTipoMedia() {
        return tipoMedia;
    }

    public void setTipoMedia(String tipoMedia) {
        this.tipoMedia = tipoMedia;
    }

    public String getTituloMedia() {
        return tituloMedia;
    }

    public void setTituloMedia(String tituloMedia) {
        this.tituloMedia = tituloMedia;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    public String getPrazoData() {
        return prazoData;
    }

    public void setPrazoData(String prazoData) {
        this.prazoData = prazoData;
    }

    public int getProgressoTotal() {
        return progressoTotal;
    }

    public void setProgressoTotal(int progressoTotal) {
        this.progressoTotal = progressoTotal;
    }

    public long getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(long dataCriacao) {
        this.dataCriacao = dataCriacao;
    }
}
