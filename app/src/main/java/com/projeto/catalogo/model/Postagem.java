package com.projeto.catalogo.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

/** Publicação ou resenha postada por um usuário na rede social. */
@Entity(tableName = "postagens")
public class Postagem implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long usuarioId;
    @NonNull
    private String nomeUsuario = "";
    private String avatarUsuario = "";

    private int tmdbId;
    private String tipo = "";
    private String tituloFilme = "";
    private String posterUrl = "";

    @NonNull
    private String texto = "";
    private String imagemPostagemUrl = "";
    private float nota;
    private boolean temSpoiler;
    private long dataCriacao;

    public Postagem() {
        this.dataCriacao = System.currentTimeMillis();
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

    public int getTmdbId() {
        return tmdbId;
    }

    public void setTmdbId(int tmdbId) {
        this.tmdbId = tmdbId;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getTituloFilme() {
        return tituloFilme;
    }

    public void setTituloFilme(String tituloFilme) {
        this.tituloFilme = tituloFilme;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    @NonNull
    public String getTexto() {
        return texto;
    }

    public void setTexto(@NonNull String texto) {
        this.texto = texto;
    }

    public String getImagemPostagemUrl() {
        return imagemPostagemUrl;
    }

    public void setImagemPostagemUrl(String imagemPostagemUrl) {
        this.imagemPostagemUrl = imagemPostagemUrl;
    }

    public float getNota() {
        return nota;
    }

    public void setNota(float nota) {
        this.nota = nota;
    }

    public boolean isTemSpoiler() {
        return temSpoiler;
    }

    public void setTemSpoiler(boolean temSpoiler) {
        this.temSpoiler = temSpoiler;
    }

    public long getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(long dataCriacao) {
        this.dataCriacao = dataCriacao;
    }
}
