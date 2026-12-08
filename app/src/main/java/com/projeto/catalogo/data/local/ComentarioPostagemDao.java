package com.projeto.catalogo.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.projeto.catalogo.model.ComentarioPostagem;

import java.util.List;

/** Operações de comentários em postagens. */
@Dao
public interface ComentarioPostagemDao {

    @Insert
    long inserir(ComentarioPostagem comentario);

    @Query("SELECT * FROM comentarios_postagem WHERE postagemId = :postagemId ORDER BY dataCriacao ASC")
    LiveData<List<ComentarioPostagem>> listarPorPostagem(long postagemId);

    @Query("SELECT COUNT(*) FROM comentarios_postagem WHERE postagemId = :postagemId")
    LiveData<Integer> contarComentarios(long postagemId);
}
