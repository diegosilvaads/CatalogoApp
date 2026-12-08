package com.projeto.catalogo.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.projeto.catalogo.model.Curtida;

/** Operações de curtir e descurtir postagens. */
@Dao
public interface CurtidaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void curtir(Curtida curtida);

    @Delete
    void descurtir(Curtida curtida);

    @Query("SELECT COUNT(*) FROM curtidas WHERE postagemId = :postagemId AND usuarioId = :usuarioId")
    int isCurtidoSync(long postagemId, long usuarioId);

    @Query("SELECT COUNT(*) FROM curtidas WHERE postagemId = :postagemId AND usuarioId = :usuarioId")
    LiveData<Integer> isCurtido(long postagemId, long usuarioId);

    @Query("SELECT COUNT(*) FROM curtidas WHERE postagemId = :postagemId")
    LiveData<Integer> contarCurtidas(long postagemId);
}
