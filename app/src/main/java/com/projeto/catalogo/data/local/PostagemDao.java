package com.projeto.catalogo.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.projeto.catalogo.model.Postagem;

import java.util.List;

/** Operações de postagens e resenhas comunitárias. */
@Dao
public interface PostagemDao {

    @Insert
    long inserir(Postagem postagem);

    @Delete
    void remover(Postagem postagem);

    @Query("SELECT * FROM postagens ORDER BY dataCriacao DESC")
    LiveData<List<Postagem>> listarFeedGeral();

    @Query("SELECT * FROM postagens WHERE usuarioId = :usuarioId ORDER BY dataCriacao DESC")
    LiveData<List<Postagem>> listarPorUsuario(long usuarioId);
}
