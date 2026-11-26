package com.projeto.catalogo.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.projeto.catalogo.model.Usuario;

/** Operações de autenticação e consulta de usuários no Room. */
@Dao
public interface UsuarioDao {

    @Insert
    long inserir(Usuario usuario);

    @Query("SELECT * FROM usuarios WHERE LOWER(email) = LOWER(:email) AND senha = :senha LIMIT 1")
    Usuario login(String email, String senha);

    @Query("SELECT * FROM usuarios WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    Usuario buscarPorEmail(String email);

    @Query("SELECT * FROM usuarios WHERE id = :id LIMIT 1")
    Usuario buscarPorId(long id);
}
