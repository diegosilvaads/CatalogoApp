package com.projeto.catalogo.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.projeto.catalogo.model.ClubeMedia;
import com.projeto.catalogo.model.ComentarioClube;

import java.util.List;

/** DAO para gerenciar os Clubes com Amigos e comentários protegidos contra spoilers. */
@Dao
public interface ClubeDao {

    @Insert
    long criarClube(ClubeMedia clube);

    @Query("SELECT * FROM clubes ORDER BY dataCriacao DESC")
    LiveData<List<ClubeMedia>> listarClubes();

    @Query("SELECT * FROM clubes WHERE id = :clubeId LIMIT 1")
    LiveData<ClubeMedia> buscarClubePorId(long clubeId);

    @Insert
    long adicionarComentario(ComentarioClube comentario);

    @Query("SELECT * FROM comentarios_clube WHERE clubeId = :clubeId AND pontoProgresso <= :progressoUsuario ORDER BY dataCriacao ASC")
    LiveData<List<ComentarioClube>> listarComentariosSemSpoiler(long clubeId, int progressoUsuario);
}
