package com.projeto.catalogo.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

/** Entidade para alertas e notificações sociais em tempo real. */
@Entity(tableName = "notificacoes")
public class Notificacao implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long usuarioIdDestino; // Quem recebe a notificação
    private long usuarioIdOrigem;  // Quem fez a ação
    @NonNull
    private String nomeUsuarioOrigem = "";

    @NonNull
    private String mensagem = "";
    @NonNull
    private String tipo = ""; // "curtida", "comentario", "seguindo"

    private long postagemId;
    private boolean lida;
    private long dataCriacao;

    public Notificacao() {
        this.dataCriacao = System.currentTimeMillis();
        this.lida = false;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUsuarioIdDestino() {
        return usuarioIdDestino;
    }

    public void setUsuarioIdDestino(long usuarioIdDestino) {
        this.usuarioIdDestino = usuarioIdDestino;
    }

    public long getUsuarioIdOrigem() {
        return usuarioIdOrigem;
    }

    public void setUsuarioIdOrigem(long usuarioIdOrigem) {
        this.usuarioIdOrigem = usuarioIdOrigem;
    }

    @NonNull
    public String getNomeUsuarioOrigem() {
        return nomeUsuarioOrigem;
    }

    public void setNomeUsuarioOrigem(@NonNull String nomeUsuarioOrigem) {
        this.nomeUsuarioOrigem = nomeUsuarioOrigem;
    }

    @NonNull
    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(@NonNull String mensagem) {
        this.mensagem = mensagem;
    }

    @NonNull
    public String getTipo() {
        return tipo;
    }

    public void setTipo(@NonNull String tipo) {
        this.tipo = tipo;
    }

    public long getPostagemId() {
        return postagemId;
    }

    public void setPostagemId(long postagemId) {
        this.postagemId = postagemId;
    }

    public boolean isLida() {
        return lida;
    }

    public void setLida(boolean lida) {
        this.lida = lida;
    }

    public long getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(long dataCriacao) {
        this.dataCriacao = dataCriacao;
    }
}
