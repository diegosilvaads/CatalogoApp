package com.projeto.catalogo.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.projeto.catalogo.model.CineStory;
import com.projeto.catalogo.model.ClubeMedia;
import com.projeto.catalogo.model.ComentarioClube;
import com.projeto.catalogo.model.ComentarioPostagem;
import com.projeto.catalogo.model.Curtida;
import com.projeto.catalogo.model.ItemSalvo;
import com.projeto.catalogo.model.MensagemDireta;
import com.projeto.catalogo.model.Notificacao;
import com.projeto.catalogo.model.Postagem;
import com.projeto.catalogo.model.Seguidor;
import com.projeto.catalogo.model.Usuario;

@Database(entities = {ItemSalvo.class, Usuario.class, Seguidor.class, Postagem.class, Curtida.class, ComentarioPostagem.class, Notificacao.class, ClubeMedia.class, ComentarioClube.class, CineStory.class, MensagemDireta.class}, version = 9, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instancia;

    public abstract ItemDao itemDao();
    public abstract UsuarioDao usuarioDao();
    public abstract SeguidorDao seguidorDao();
    public abstract PostagemDao postagemDao();
    public abstract CurtidaDao curtidaDao();
    public abstract ComentarioPostagemDao comentarioPostagemDao();
    public abstract NotificacaoDao notificacaoDao();
    public abstract ClubeDao clubeDao();
    public abstract CineStoryDao cineStoryDao();
    public abstract MensagemDiretaDao mensagemDiretaDao();

    public static AppDatabase getInstance(Context context) {
        if (instancia == null) {
            synchronized (AppDatabase.class) {
                if (instancia == null) {
                    instancia = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "catalogo.db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instancia;
    }
}
