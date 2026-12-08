package com.projeto.catalogo.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.SocialRepository;
import com.projeto.catalogo.model.ComentarioPostagem;
import com.projeto.catalogo.util.Sessao;

/** Activity para visualizar e enviar comentários de uma publicação. */
public class ComentariosActivity extends AppCompatActivity {

    public static final String EXTRA_POSTAGEM_ID = "postagem_id";
    public static final String EXTRA_AUTOR = "autor";
    public static final String EXTRA_TEXTO = "texto";

    private SocialRepository socialRepo;
    private ComentarioAdapter adapter;

    private EditText editNovoComentario;
    private Button btnEnviarComentario;
    private TextView tvVazioComentarios;

    private long postagemId;
    private long usuarioIdLogado;
    private String nomeUsuarioLogado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_comentarios);

        postagemId = getIntent().getLongExtra(EXTRA_POSTAGEM_ID, 0);
        String autor = getIntent().getStringExtra(EXTRA_AUTOR);
        String textoOriginal = getIntent().getStringExtra(EXTRA_TEXTO);

        if (postagemId == 0) {
            finish();
            return;
        }

        String idStr = Sessao.getUserId(this);
        if (idStr.isEmpty()) {
            finish();
            return;
        }
        usuarioIdLogado = Long.parseLong(idStr);
        nomeUsuarioLogado = Sessao.getUserNome(this);
        if (nomeUsuarioLogado.isEmpty()) {
            nomeUsuarioLogado = "Cineasta " + usuarioIdLogado;
        }

        socialRepo = SocialRepository.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        TextView tvAutor = findViewById(R.id.tvAutorPostagem);
        TextView tvTextoOriginal = findViewById(R.id.tvTextoPostagemOriginal);
        tvAutor.setText(autor != null ? autor : "");
        tvTextoOriginal.setText(textoOriginal != null ? textoOriginal : "");

        tvVazioComentarios = findViewById(R.id.tvVazioComentarios);
        editNovoComentario = findViewById(R.id.editNovoComentario);
        btnEnviarComentario = findViewById(R.id.btnEnviarComentario);

        RecyclerView recycler = findViewById(R.id.recyclerComentarios);
        adapter = new ComentarioAdapter();
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        btnEnviarComentario.setOnClickListener(v -> enviarComentario());

        socialRepo.listarComentarios(postagemId).observe(this, lista -> {
            adapter.setComentarios(lista);
            tvVazioComentarios.setVisibility(lista == null || lista.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void enviarComentario() {
        String texto = editNovoComentario.getText().toString().trim();
        if (texto.isEmpty()) {
            Toast.makeText(this, "Escreva um comentário antes de enviar.", Toast.LENGTH_SHORT).show();
            return;
        }

        btnEnviarComentario.setEnabled(false);

        ComentarioPostagem c = new ComentarioPostagem();
        c.setPostagemId(postagemId);
        c.setUsuarioId(usuarioIdLogado);
        c.setNomeUsuario(nomeUsuarioLogado);
        c.setTexto(texto);

        socialRepo.adicionarComentario(c, () -> {
            editNovoComentario.setText("");
            btnEnviarComentario.setEnabled(true);
            Toast.makeText(ComentariosActivity.this, "Comentário enviado!", Toast.LENGTH_SHORT).show();
        });
    }
}
