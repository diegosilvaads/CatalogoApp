package com.projeto.catalogo.data.repository;

import androidx.lifecycle.LiveData;

import com.projeto.catalogo.model.Usuario;

/** Contrato da camada de dados para Autenticação e Perfil de Usuário. */
public interface AuthRepository {

    interface Callback<T> {
        void onSucesso(T resultado);

        void onErro(String mensagem);
    }

    void cadastrar(String nome, String email, String senha, Callback<Usuario> callback);

    void login(String email, String senha, Callback<Usuario> callback);

    void encerrarSessao();

    LiveData<Usuario> observarPerfil(long usuarioId);

    void atualizarPerfil(Usuario usuario, Runnable aoConcluir);
}
