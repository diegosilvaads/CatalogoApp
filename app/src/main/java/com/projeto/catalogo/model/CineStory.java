package com.projeto.catalogo.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

/** Entidade representando um CineStory com expiração de 24 horas. */
@Entity(tableName = "cine_stories")
public class CineStory implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long usuarioId;
    @NonNull
    private String nomeUsuario = "";
    private String avatarUsuario = "";

    private String midiaUrl = "";
    private String legenda = "";

    private int tmdbId;
    private String tipoMedia = "";
    private String tituloMedia = "";
    private String posterUrl = "";

    private long dataCriacao;
    private long expiraEm;

    public CineStory() {
        this.dataCriacao = System.currentTimeMillis();
        this.expiraEm = this.dataCriacao + (24 * 60 * 60 * 1000L); // 24 horas
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(long usuarioId) {
        this.usuarioId = usuarioId;
    }

    @NonNull
    public String getNomeUsuario() {
        return nomeUsuario;
    }

    public void setNomeUsuario(@NonNull String nomeUsuario) {
        this.nomeUsuario = nomeUsuario;
    }

    public String getAvatarUsuario() {
        return avatarUsuario;
    }

    public void setAvatarUsuario(String avatarUsuario) {
        this.avatarUsuario = avatarUsuario;
    }

    public String getMidiaUrl() {
        return midiaUrl;
    }

    public void setMidiaUrl(String midiaUrl) {
        this.midiaUrl = midiaUrl;
    }

    public String getLegenda() {
        return legenda;
    }

    public void setLegenda(String legenda) {
        this.legenda = legenda;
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

    public long getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(long dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public long getExpiraEm() {
        return expiraEm;
    }

    public void setExpiraEm(long expiraEm) {
        this.expiraEm = expiraEm;
    }
}
