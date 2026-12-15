package com.projeto.catalogo.data.repository;

import androidx.lifecycle.LiveData;

import com.projeto.catalogo.data.ItemRepository;
import com.projeto.catalogo.data.remote.TmdbDetalhesResponse;
import com.projeto.catalogo.model.ItemSalvo;

import java.util.List;

/** Contrato da camada de dados do Catálogo (offline-first). */
public interface CatalogRepository {

    void emAlta(ItemRepository.Resultado<List<ItemSalvo>> resultado);

    void buscar(String texto, ItemRepository.Resultado<List<ItemSalvo>> resultado);

    void buscarDetalhesCompletos(int tmdbId, String tipo, ItemRepository.Resultado<TmdbDetalhesResponse> resultado);

    LiveData<List<ItemSalvo>> listarPorStatus(String userId, String status);

    void salvar(ItemSalvo item, ItemRepository.Resultado<ItemSalvo> resultado);

    void remover(ItemSalvo item, Runnable aoConcluir);
}
