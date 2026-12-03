package com.projeto.catalogo.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.io.Serializable;

/** Entidade que representa um usuário cadastrado localmente no app. */
@Entity(tableName = "usuarios",
        indices = {@Index(value = {"email"}, unique = true)})
public class Usuario implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    private String nome = "";

    @NonNull
    private String email = "";

    @NonNull
    private String senha = "";

    private String bio = "";
    private String avatarUrl = "";
    private long dataCadastro;

    public Usuario() {
    }

    public Usuario(@NonNull String nome, @NonNull String email, @NonNull String senha) {
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.dataCadastro = System.currentTimeMillis();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @NonNull
    public String getNome() {
        return nome;
    }

    public void setNome(@NonNull String nome) {
        this.nome = nome;
    }

    @NonNull
    public String getEmail() {
        return email;
    }

    public void setEmail(@NonNull String email) {
        this.email = email;
    }

    @NonNull
    public String getSenha() {
        return senha;
    }

    public void setSenha(@NonNull String senha) {
        this.senha = senha;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public long getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(long dataCadastro) {
        this.dataCadastro = dataCadastro;
    }
}
