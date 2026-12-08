package com.projeto.catalogo.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

/** Comentário em uma publicação da rede social. */
@Entity(tableName = "comentarios_postagem")
public class ComentarioPostagem implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long postagemId;
    private long usuarioId;

    @NonNull
    private String nomeUsuario = "";

    @NonNull
    private String texto = "";

    private long dataCriacao;

    public ComentarioPostagem() {
        this.dataCriacao = System.currentTimeMillis();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getPostagemId() {
        return postagemId;
    }

    public void setPostagemId(long postagemId) {
        this.postagemId = postagemId;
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

    @NonNull
    public String getTexto() {
        return texto;
    }

    public void setTexto(@NonNull String texto) {
        this.texto = texto;
    }

    public long getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(long dataCriacao) {
        this.dataCriacao = dataCriacao;
    }
}
