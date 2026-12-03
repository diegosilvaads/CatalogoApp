package com.projeto.catalogo.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.projeto.catalogo.model.Usuario;

import java.util.List;

/** Operações de autenticação, perfil e consulta de usuários no Room. */
@Dao
public interface UsuarioDao {

    @Insert
    long inserir(Usuario usuario);

    @Update
    void atualizar(Usuario usuario);

    @Query("SELECT * FROM usuarios WHERE LOWER(email) = LOWER(:email) AND senha = :senha LIMIT 1")
    Usuario login(String email, String senha);

    @Query("SELECT * FROM usuarios WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    Usuario buscarPorEmail(String email);

    @Query("SELECT * FROM usuarios WHERE id = :id LIMIT 1")
    Usuario buscarPorId(long id);

    @Query("SELECT * FROM usuarios WHERE id = :id LIMIT 1")
    LiveData<Usuario> observarPorId(long id);

    @Query("SELECT * FROM usuarios WHERE id != :idAtual ORDER BY nome ASC")
    LiveData<List<Usuario>> listarOutrosUsuarios(long idAtual);
}
