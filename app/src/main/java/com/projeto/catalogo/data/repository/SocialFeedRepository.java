package com.projeto.catalogo.data.repository;

import androidx.lifecycle.LiveData;

import com.projeto.catalogo.model.Postagem;

import java.util.List;

/** Contrato da camada de dados do Feed Social e Interações. */
public interface SocialFeedRepository {

    LiveData<List<Postagem>> listarFeedGlobal();

    void criarPostagem(Postagem postagem, Runnable aoConcluir);

    void removerPostagem(Postagem postagem, Runnable aoConcluir);

    void alternarCurtida(long postagemId, long usuarioId, Runnable aoConcluir);
}
