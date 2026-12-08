package com.projeto.catalogo.model;

import androidx.room.Entity;

import java.io.Serializable;

/** Entidade para curtidas em postagens da rede social. */
@Entity(tableName = "curtidas", primaryKeys = {"postagemId", "usuarioId"})
public class Curtida implements Serializable {

    private long postagemId;
    private long usuarioId;
    private long dataCriacao;

    public Curtida() {
    }

    public Curtida(long postagemId, long usuarioId) {
        this.postagemId = postagemId;
        this.usuarioId = usuarioId;
        this.dataCriacao = System.currentTimeMillis();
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

    public long getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(long dataCriacao) {
        this.dataCriacao = dataCriacao;
    }
}
