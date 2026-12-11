package com.projeto.catalogo.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.SocialRepository;
import com.projeto.catalogo.model.Notificacao;
import com.projeto.catalogo.util.Sessao;

/** Activity para listar os alertas e notificações do usuário logado. */
public class NotificacoesActivity extends AppCompatActivity {

    private SocialRepository socialRepo;
    private NotificacaoAdapter adapter;
    private TextView tvVazio;
    private long usuarioIdLogado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notificacoes);

        String idStr = Sessao.getUserId(this);
        if (idStr.isEmpty()) {
            finish();
            return;
        }
        usuarioIdLogado = Long.parseLong(idStr);

        socialRepo = SocialRepository.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvVazio = findViewById(R.id.tvVazioNotificacoes);
        RecyclerView recycler = findViewById(R.id.recyclerNotificacoes);

        adapter = new NotificacaoAdapter(this::abrirItemNotificacao);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        socialRepo.listarNotificacoes(usuarioIdLogado).observe(this, lista -> {
            adapter.setNotificacoes(lista);
            tvVazio.setVisibility(lista == null || lista.isEmpty() ? View.VISIBLE : View.GONE);
        });

        // Marcar todas como lidas ao visualizar a tela
        socialRepo.marcarNotificacoesComoLidas(usuarioIdLogado, null);
    }

    private void abrirItemNotificacao(Notificacao notificacao) {
        if ("seguindo".equals(notificacao.getTipo()) && notificacao.getUsuarioIdOrigem() != 0) {
            Intent intent = new Intent(this, PerfilOutroUsuarioActivity.class);
            intent.putExtra(PerfilOutroUsuarioActivity.EXTRA_USUARIO_ID, notificacao.getUsuarioIdOrigem());
            startActivity(intent);
        }
    }
}
