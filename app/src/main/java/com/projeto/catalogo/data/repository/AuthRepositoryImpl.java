package com.projeto.catalogo.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;

import com.projeto.catalogo.data.local.AppDatabase;
import com.projeto.catalogo.data.local.UsuarioDao;
import com.projeto.catalogo.model.Usuario;
import com.projeto.catalogo.util.Sessao;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Implementação concreta do AuthRepository utilizando Room e SharedPreferences. */
public class AuthRepositoryImpl implements AuthRepository {

    private final Context context;
    private final UsuarioDao dao;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    public AuthRepositoryImpl(Context context) {
        this.context = context.getApplicationContext();
        this.dao = AppDatabase.getInstance(this.context).usuarioDao();
    }

    @Override
    public void cadastrar(String nome, String email, String senha, Callback<Usuario> callback) {
        io.execute(() -> {
            try {
                Usuario existente = dao.buscarPorEmail(email);
                if (existente != null) {
                    main.post(() -> callback.onErro("Este e-mail já está cadastrado."));
                    return;
                }
                Usuario novo = new Usuario(nome, email, senha);
                long id = dao.inserir(novo);
                novo.setId(id);
                Sessao.salvarSessao(context, novo);
                main.post(() -> callback.onSucesso(novo));
            } catch (Exception e) {
                main.post(() -> callback.onErro("Erro ao cadastrar conta: " + e.getMessage()));
            }
        });
    }

    @Override
    public void login(String email, String senha, Callback<Usuario> callback) {
        io.execute(() -> {
            try {
                Usuario usuario = dao.login(email, senha);
                if (usuario != null) {
                    Sessao.salvarSessao(context, usuario);
                    main.post(() -> callback.onSucesso(usuario));
                } else {
                    main.post(() -> callback.onErro("E-mail ou senha incorretos."));
                }
            } catch (Exception e) {
                main.post(() -> callback.onErro("Erro ao autenticar: " + e.getMessage()));
            }
        });
    }

    @Override
    public void encerrarSessao() {
        Sessao.encerrarSessao(context);
    }

    @Override
    public LiveData<Usuario> observarPerfil(long usuarioId) {
        return dao.observarPorId(usuarioId);
    }

    @Override
    public void atualizarPerfil(Usuario usuario, Runnable aoConcluir) {
        io.execute(() -> {
            dao.atualizar(usuario);
            main.post(aoConcluir);
        });
    }
}
