package com.projeto.catalogo.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.projeto.catalogo.model.MensagemDireta;

import java.util.List;

/** DAO para mensagens diretas privadas (CineChat). */
@Dao
public interface MensagemDiretaDao {

    @Insert
    long enviarMensagem(MensagemDireta mensagem);

    @Query("SELECT * FROM mensagens_diretas WHERE (remetenteId = :u1 AND destinatarioId = :u2) OR (remetenteId = :u2 AND destinatarioId = :u1) ORDER BY dataEnvio ASC")
    LiveData<List<MensagemDireta>> conversarCom(long u1, long u2);
}
