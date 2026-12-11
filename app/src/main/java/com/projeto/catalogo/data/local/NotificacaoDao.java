package com.projeto.catalogo.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.projeto.catalogo.model.Notificacao;

import java.util.List;

/** Operações de consulta e atualização de notificações sociais. */
@Dao
public interface NotificacaoDao {

    @Insert
    long inserir(Notificacao notificacao);

    @Query("SELECT * FROM notificacoes WHERE usuarioIdDestino = :userId ORDER BY dataCriacao DESC")
    LiveData<List<Notificacao>> listarPorUsuario(long userId);

    @Query("SELECT COUNT(*) FROM notificacoes WHERE usuarioIdDestino = :userId AND lida = 0")
    LiveData<Integer> contarNaoLidas(long userId);

    @Query("UPDATE notificacoes SET lida = 1 WHERE usuarioIdDestino = :userId")
    void marcarTodasComoLidas(long userId);
}
