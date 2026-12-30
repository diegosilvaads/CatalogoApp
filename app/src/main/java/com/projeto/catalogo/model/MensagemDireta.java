package com.projeto.catalogo.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

/** Entidade representando uma Mensagem Direta (CineChat Privado). */
@Entity(tableName = "mensagens_diretas")
public class MensagemDireta implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long remetenteId;
    private long destinatarioId;

    @NonNull
    private String texto = "";

    private int tmdbId;
    private String tipoMedia = "";
    private String tituloMedia = "";
    private String posterUrl = "";

    private boolean lida;
    private long dataEnvio;

    public MensagemDireta() {
        this.dataEnvio = System.currentTimeMillis();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getRemetenteId() {
        return remetenteId;
    }

    public void setRemetenteId(long remetenteId) {
        this.remetenteId = remetenteId;
    }

    public long getDestinatarioId() {
        return destinatarioId;
    }

    public void setDestinatarioId(long destinatarioId) {
        this.destinatarioId = destinatarioId;
    }

    @NonNull
    public String getTexto() {
        return texto;
    }

    public void setTexto(@NonNull String texto) {
        this.texto = texto;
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

    public boolean isLida() {
        return lida;
    }

    public void setLida(boolean lida) {
        this.lida = lida;
    }

    public long getDataEnvio() {
        return dataEnvio;
    }

    public void setDataEnvio(long dataEnvio) {
        this.dataEnvio = dataEnvio;
    }
}
