package com.projeto.catalogo.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.projeto.catalogo.model.CineStory;

import java.util.List;

/** DAO para gerenciar CineStories ativos nas últimas 24 horas. */
@Dao
public interface CineStoryDao {

    @Insert
    long publicarStory(CineStory story);

    @Query("SELECT * FROM cine_stories WHERE expiraEm > :agora ORDER BY dataCriacao DESC")
    LiveData<List<CineStory>> listarStoriesAtivos(long agora);
}
