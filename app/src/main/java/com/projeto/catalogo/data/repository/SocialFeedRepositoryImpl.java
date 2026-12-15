package com.projeto.catalogo.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.projeto.catalogo.data.SocialRepository;
import com.projeto.catalogo.model.Postagem;

import java.util.List;

/** Implementação concreta do SocialFeedRepository desacoplada. */
public class SocialFeedRepositoryImpl implements SocialFeedRepository {

    private final SocialRepository repo;

    public SocialFeedRepositoryImpl(Context context) {
        this.repo = SocialRepository.getInstance(context);
    }

    @Override
    public LiveData<List<Postagem>> listarFeedGlobal() {
        return repo.listarFeedGeral();
    }

    @Override
    public void criarPostagem(Postagem postagem, Runnable aoConcluir) {
        repo.criarPostagem(postagem, aoConcluir);
    }

    @Override
    public void removerPostagem(Postagem postagem, Runnable aoConcluir) {
        repo.removerPostagem(postagem, aoConcluir);
    }

    @Override
    public void alternarCurtida(long postagemId, long usuarioId, Runnable aoConcluir) {
        repo.alternarCurtida(postagemId, usuarioId, aoConcluir);
    }
}
