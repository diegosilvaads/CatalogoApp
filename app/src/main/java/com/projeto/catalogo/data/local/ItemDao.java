package com.projeto.catalogo.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.projeto.catalogo.model.ItemSalvo;

import java.util.List;

/** Operações CRUD sobre a tabela de itens salvos. */
@Dao
public interface ItemDao {

    // CREATE
    @Insert
    long inserir(ItemSalvo item);

    // READ
    @Query("SELECT * FROM itens WHERE userId = :userId AND status = :status ORDER BY dataAdicao DESC")
    LiveData<List<ItemSalvo>> listarPorStatus(String userId, String status);

    @Query("SELECT * FROM itens WHERE userId = :userId AND status = :status ORDER BY dataAdicao DESC")
    List<ItemSalvo> buscarTodosPorStatus(String userId, String status);

    @Query("SELECT * FROM itens WHERE userId = :userId AND tmdbId = :tmdbId AND tipo = :tipo LIMIT 1")
    ItemSalvo buscar(String userId, int tmdbId, String tipo);

    // UPDATE
    @Update
    void atualizar(ItemSalvo item);

    // DELETE
    @Delete
    void remover(ItemSalvo item);
}
