package com.projeto.catalogo.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.projeto.catalogo.model.Seguidor;

import java.util.List;

/** Operações de seguir/deixar de seguir e estatísticas sociais. */
@Dao
public interface SeguidorDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void seguir(Seguidor seguidor);

    @Delete
    void deixarDeSeguir(Seguidor seguidor);

    @Query("SELECT COUNT(*) FROM seguidores WHERE seguidorId = :seguidorId AND seguidoId = :seguidoId")
    int isSeguindo(long seguidorId, long seguidoId);

    @Query("SELECT COUNT(*) FROM seguidores WHERE seguidoId = :usuarioId")
    LiveData<Integer> contarSeguidores(long usuarioId);

    @Query("SELECT COUNT(*) FROM seguidores WHERE seguidorId = :usuarioId")
    LiveData<Integer> contarSeguindo(long usuarioId);

    @Query("SELECT seguidoId FROM seguidores WHERE seguidorId = :seguidorId")
    List<Long> listarIdsSeguidos(long seguidorId);
}
