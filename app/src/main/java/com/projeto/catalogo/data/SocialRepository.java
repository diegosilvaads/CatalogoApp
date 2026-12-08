package com.projeto.catalogo.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;

import com.projeto.catalogo.data.local.AppDatabase;
import com.projeto.catalogo.data.local.ComentarioPostagemDao;
import com.projeto.catalogo.data.local.CurtidaDao;
import com.projeto.catalogo.data.local.PostagemDao;
import com.projeto.catalogo.data.local.SeguidorDao;
import com.projeto.catalogo.data.local.UsuarioDao;
import com.projeto.catalogo.model.ComentarioPostagem;
import com.projeto.catalogo.model.Curtida;
import com.projeto.catalogo.model.Postagem;
import com.projeto.catalogo.model.Seguidor;
import com.projeto.catalogo.model.Usuario;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Repositório de dados para a rede social, postagens, curtidas, comentários e seguidores. */
public class SocialRepository {

    private static volatile SocialRepository instancia;

    private final UsuarioDao usuarioDao;
    private final SeguidorDao seguidorDao;
    private final PostagemDao postagemDao;
    private final CurtidaDao curtidaDao;
    private final ComentarioPostagemDao comentarioDao;
    private final ExecutorService executor = Executors.newFixedThreadPool(4);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface Callback<T> {
        void onResultado(T resultado);
    }

    private SocialRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.usuarioDao = db.usuarioDao();
        this.seguidorDao = db.seguidorDao();
        this.postagemDao = db.postagemDao();
        this.curtidaDao = db.curtidaDao();
        this.comentarioDao = db.comentarioPostagemDao();
    }

    public static SocialRepository getInstance(Context context) {
        if (instancia == null) {
            synchronized (SocialRepository.class) {
                if (instancia == null) {
                    instancia = new SocialRepository(context);
                }
            }
        }
        return instancia;
    }

    public LiveData<List<Postagem>> listarFeedGeral() {
        return postagemDao.listarFeedGeral();
    }

    public LiveData<List<Postagem>> listarPorUsuario(long usuarioId) {
        return postagemDao.listarPorUsuario(usuarioId);
    }

    public LiveData<Usuario> observarUsuario(long usuarioId) {
        return usuarioDao.observarPorId(usuarioId);
    }

    public LiveData<List<Usuario>> listarOutrosUsuarios(long idAtual) {
        return usuarioDao.listarOutrosUsuarios(idAtual);
    }

    public LiveData<Integer> contarSeguidores(long usuarioId) {
        return seguidorDao.contarSeguidores(usuarioId);
    }

    public LiveData<Integer> contarSeguindo(long usuarioId) {
        return seguidorDao.contarSeguindo(usuarioId);
    }

    public LiveData<Integer> isCurtido(long postagemId, long usuarioId) {
        return curtidaDao.isCurtido(postagemId, usuarioId);
    }

    public LiveData<Integer> contarCurtidas(long postagemId) {
        return curtidaDao.contarCurtidas(postagemId);
    }

    public LiveData<Integer> contarComentarios(long postagemId) {
        return comentarioDao.contarComentarios(postagemId);
    }

    public LiveData<List<ComentarioPostagem>> listarComentarios(long postagemId) {
        return comentarioDao.listarPorPostagem(postagemId);
    }

    public void buscarUsuarioPorId(long usuarioId, Callback<Usuario> callback) {
        executor.execute(() -> {
            Usuario u = usuarioDao.buscarPorId(usuarioId);
            mainHandler.post(() -> callback.onResultado(u));
        });
    }

    public void criarPostagem(Postagem postagem, Runnable aoConcluir) {
        executor.execute(() -> {
            postagemDao.inserir(postagem);
            if (aoConcluir != null) {
                mainHandler.post(aoConcluir);
            }
        });
    }

    public void removerPostagem(Postagem postagem, Runnable aoConcluir) {
        executor.execute(() -> {
            postagemDao.remover(postagem);
            if (aoConcluir != null) {
                mainHandler.post(aoConcluir);
            }
        });
    }

    public void atualizarPerfil(Usuario usuario, Runnable aoConcluir) {
        executor.execute(() -> {
            usuarioDao.atualizar(usuario);
            if (aoConcluir != null) {
                mainHandler.post(aoConcluir);
            }
        });
    }

    public void seguir(long seguidorId, long seguidoId, Runnable aoConcluir) {
        executor.execute(() -> {
            seguidorDao.seguir(new Seguidor(seguidorId, seguidoId));
            if (aoConcluir != null) {
                mainHandler.post(aoConcluir);
            }
        });
    }

    public void deixarDeSeguir(long seguidorId, long seguidoId, Runnable aoConcluir) {
        executor.execute(() -> {
            seguidorDao.deixarDeSeguir(new Seguidor(seguidorId, seguidoId));
            if (aoConcluir != null) {
                mainHandler.post(aoConcluir);
            }
        });
    }

    public void isSeguindo(long seguidorId, long seguidoId, Callback<Boolean> callback) {
        executor.execute(() -> {
            int count = seguidorDao.isSeguindo(seguidorId, seguidoId);
            mainHandler.post(() -> callback.onResultado(count > 0));
        });
    }

    public void alternarCurtida(long postagemId, long usuarioId, Runnable aoConcluir) {
        executor.execute(() -> {
            int jaCurtido = curtidaDao.isCurtidoSync(postagemId, usuarioId);
            Curtida c = new Curtida(postagemId, usuarioId);
            if (jaCurtido > 0) {
                curtidaDao.descurtir(c);
            } else {
                curtidaDao.curtir(c);
            }
            if (aoConcluir != null) {
                mainHandler.post(aoConcluir);
            }
        });
    }

    public void adicionarComentario(ComentarioPostagem comentario, Runnable aoConcluir) {
        executor.execute(() -> {
            comentarioDao.inserir(comentario);
            if (aoConcluir != null) {
                mainHandler.post(aoConcluir);
            }
        });
    }
}
