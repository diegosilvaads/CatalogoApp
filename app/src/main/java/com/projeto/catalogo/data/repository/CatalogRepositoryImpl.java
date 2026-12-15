package com.projeto.catalogo.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.projeto.catalogo.data.ItemRepository;
import com.projeto.catalogo.data.remote.TmdbDetalhesResponse;
import com.projeto.catalogo.model.ItemSalvo;

import java.util.List;

/** Implementação concreta do CatalogRepository desacoplada que delega ao ItemRepository. */
public class CatalogRepositoryImpl implements CatalogRepository {

    private final ItemRepository repo;

    public CatalogRepositoryImpl(Context context) {
        this.repo = ItemRepository.getInstance(context);
    }

    @Override
    public void emAlta(ItemRepository.Resultado<List<ItemSalvo>> resultado) {
        repo.emAlta(resultado);
    }

    @Override
    public void buscar(String texto, ItemRepository.Resultado<List<ItemSalvo>> resultado) {
        repo.buscar(texto, resultado);
    }

    @Override
    public void buscarDetalhesCompletos(int tmdbId, String tipo, ItemRepository.Resultado<TmdbDetalhesResponse> resultado) {
        repo.buscarDetalhesCompletos(tmdbId, tipo, resultado);
    }

    @Override
    public LiveData<List<ItemSalvo>> listarPorStatus(String userId, String status) {
        return repo.listarPorStatus(userId, status);
    }

    @Override
    public void salvar(ItemSalvo item, ItemRepository.Resultado<ItemSalvo> resultado) {
        repo.salvar(item, resultado);
    }

    @Override
    public void remover(ItemSalvo item, Runnable aoConcluir) {
        repo.remover(item, aoConcluir);
    }
}
