package com.projeto.catalogo.model;

import androidx.room.Entity;

import java.io.Serializable;

/** Entidade de relacionamento para sistema de seguidores. */
@Entity(tableName = "seguidores", primaryKeys = {"seguidorId", "seguidoId"})
public class Seguidor implements Serializable {

    private long seguidorId; // ID de quem está seguindo
    private long seguidoId;  // ID de quem está sendo seguido
    private long dataCriacao;

    public Seguidor() {
    }

    public Seguidor(long seguidorId, long seguidoId) {
        this.seguidorId = seguidorId;
        this.seguidoId = seguidoId;
        this.dataCriacao = System.currentTimeMillis();
    }

    public long getSeguidorId() {
        return seguidorId;
    }

    public void setSeguidorId(long seguidorId) {
        this.seguidorId = seguidorId;
    }

    public long getSeguidoId() {
        return seguidoId;
    }

    public void setSeguidoId(long seguidoId) {
        this.seguidoId = seguidoId;
    }

    public long getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(long dataCriacao) {
        this.dataCriacao = dataCriacao;
    }
}
