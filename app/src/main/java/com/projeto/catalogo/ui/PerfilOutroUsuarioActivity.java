package com.projeto.catalogo.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.ItemRepository;
import com.projeto.catalogo.data.SocialRepository;
import com.projeto.catalogo.model.StatusItem;
import com.projeto.catalogo.util.Sessao;

/** Activity para visualizar o perfil de outro membro da rede social. */
public class PerfilOutroUsuarioActivity extends AppCompatActivity {

    public static final String EXTRA_USUARIO_ID = "usuario_id";

    private SocialRepository socialRepo;
    private ItemRepository itemRepo;

    private TextView tvNome;
    private TextView tvEmail;
    private TextView tvBio;
    private MaterialButton btnSeguir;

    private TextView tvNumAssistidos;
    private TextView tvNumFavoritos;
    private TextView tvNumSeguidores;
    private TextView tvNumSeguindo;

    private TextView tvVazioPostagens;
    private PostagemAdapter adapter;

    private long usuarioIdAlvo;
    private long meuId;
    private boolean isSeguindoAtual = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil_outro_usuario);

        usuarioIdAlvo = getIntent().getLongExtra(EXTRA_USUARIO_ID, 0);
        if (usuarioIdAlvo == 0) {
            finish();
            return;
        }

        String meuIdStr = Sessao.getUserId(this);
        meuId = meuIdStr.isEmpty() ? 0 : Long.parseLong(meuIdStr);

        socialRepo = SocialRepository.getInstance(this);
        itemRepo = ItemRepository.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvNome = findViewById(R.id.tvNome);
        tvEmail = findViewById(R.id.tvEmail);
        tvBio = findViewById(R.id.tvBio);
        btnSeguir = findViewById(R.id.btnSeguir);

        tvNumAssistidos = findViewById(R.id.tvNumAssistidos);
        tvNumFavoritos = findViewById(R.id.tvNumFavoritos);
        tvNumSeguidores = findViewById(R.id.tvNumSeguidores);
        tvNumSeguindo = findViewById(R.id.tvNumSeguindo);

        tvVazioPostagens = findViewById(R.id.tvVazioPostagens);
        RecyclerView recycler = findViewById(R.id.recyclerPostagensUsuario);

        adapter = new PostagemAdapter(null);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        btnSeguir.setOnClickListener(v -> alternarSeguir());

        carregarDados();
    }

    private void carregarDados() {
        socialRepo.observarUsuario(usuarioIdAlvo).observe(this, u -> {
            if (u != null) {
                tvNome.setText(u.getNome());
                tvEmail.setText(u.getEmail());
                String bioText = u.getBio() == null || u.getBio().isEmpty()
                        ? "Sem biografia cadastrada." : u.getBio();
                tvBio.setText(bioText);
            }
        });

        if (meuId != 0 && meuId != usuarioIdAlvo) {
            socialRepo.isSeguindo(meuId, usuarioIdAlvo, resposta -> {
                isSeguindoAtual = resposta;
                atualizarBotaoSeguir();
            });
        } else {
            btnSeguir.setVisibility(View.GONE);
        }

        socialRepo.contarSeguidores(usuarioIdAlvo).observe(this,
                qtd -> tvNumSeguidores.setText(String.valueOf(qtd != null ? qtd : 0)));

        socialRepo.contarSeguindo(usuarioIdAlvo).observe(this,
                qtd -> tvNumSeguindo.setText(String.valueOf(qtd != null ? qtd : 0)));

        itemRepo.listarPorStatus(String.valueOf(usuarioIdAlvo), StatusItem.ASSISTIDO).observe(this,
                lista -> tvNumAssistidos.setText(String.valueOf(lista != null ? lista.size() : 0)));

        itemRepo.listarPorStatus(String.valueOf(usuarioIdAlvo), StatusItem.FAVORITO).observe(this,
                lista -> tvNumFavoritos.setText(String.valueOf(lista != null ? lista.size() : 0)));

        socialRepo.listarPorUsuario(usuarioIdAlvo).observe(this, lista -> {
            adapter.setPostagens(lista);
            tvVazioPostagens.setVisibility(lista == null || lista.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void alternarSeguir() {
        if (meuId == 0) return;
        btnSeguir.setEnabled(false);

        if (isSeguindoAtual) {
            socialRepo.deixarDeSeguir(meuId, usuarioIdAlvo, () -> {
                isSeguindoAtual = false;
                btnSeguir.setEnabled(true);
                atualizarBotaoSeguir();
            });
        } else {
            socialRepo.seguir(meuId, usuarioIdAlvo, () -> {
                isSeguindoAtual = true;
                btnSeguir.setEnabled(true);
                atualizarBotaoSeguir();
            });
        }
    }

    private void atualizarBotaoSeguir() {
        btnSeguir.setText(isSeguindoAtual ? R.string.btn_seguindo : R.string.btn_seguir);
    }
}
