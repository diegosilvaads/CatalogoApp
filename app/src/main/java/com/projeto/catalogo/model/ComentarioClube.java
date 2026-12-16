package com.projeto.catalogo.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

/** Comentário no chat do Clube protegido por nivel de progresso (trava anti-spoiler). */
@Entity(tableName = "comentarios_clube")
public class ComentarioClube implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long clubeId;
    private long usuarioId;
    @NonNull
    private String nomeUsuario = "";
    private String avatarUsuario = "";

    @NonNull
    private String texto = "";
    private int pontoProgresso; // Ex: Episódio 3 ou 40% (só visível para quem já chegou neste ponto)
    private long dataCriacao;

    public ComentarioClube() {
        this.dataCriacao = System.currentTimeMillis();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getClubeId() {
        return clubeId;
    }

    public void setClubeId(long clubeId) {
        this.clubeId = clubeId;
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

    @NonNull
    public String getTexto() {
        return texto;
    }

    public void setTexto(@NonNull String texto) {
        this.texto = texto;
    }

    public int getPontoProgresso() {
        return pontoProgresso;
    }

    public void setPontoProgresso(int pontoProgresso) {
        this.pontoProgresso = pontoProgresso;
    }

    public long getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(long dataCriacao) {
        this.dataCriacao = dataCriacao;
    }
}
