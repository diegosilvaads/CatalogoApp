package com.projeto.catalogo.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.SocialRepository;
import com.projeto.catalogo.model.Postagem;
import com.projeto.catalogo.util.Sessao;

/** Activity para criar e publicar uma nova resenha/postagem na rede social. */
public class CriarPostagemActivity extends AppCompatActivity {

    private EditText editTextoPostagem;
    private EditText editTituloFilme;
    private RatingBar ratingBarPostagem;
    private Button btnPublicar;

    private SocialRepository socialRepo;
    private long usuarioId;
    private String nomeUsuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_criar_postagem);

        String idStr = Sessao.getUserId(this);
        if (idStr.isEmpty()) {
            finish();
            return;
        }
        usuarioId = Long.parseLong(idStr);
        nomeUsuario = Sessao.getUserNome(this);
        if (nomeUsuario.isEmpty()) {
            nomeUsuario = "Cineasta " + usuarioId;
        }

        socialRepo = SocialRepository.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        editTextoPostagem = findViewById(R.id.editTextoPostagem);
        editTituloFilme = findViewById(R.id.editTituloFilme);
        ratingBarPostagem = findViewById(R.id.ratingBarPostagem);
        btnPublicar = findViewById(R.id.btnPublicar);

        btnPublicar.setOnClickListener(v -> publicar());
    }

    private void publicar() {
        String texto = editTextoPostagem.getText().toString().trim();
        String tituloFilme = editTituloFilme.getText().toString().trim();
        float nota = ratingBarPostagem.getRating() * 2f;

        if (texto.isEmpty()) {
            Toast.makeText(this, getString(R.string.erro_campos_obrigatorios), Toast.LENGTH_SHORT).show();
            return;
        }

        btnPublicar.setEnabled(false);

        Postagem p = new Postagem();
        p.setUsuarioId(usuarioId);
        p.setNomeUsuario(nomeUsuario);
        p.setTexto(texto);
        p.setTituloFilme(tituloFilme);
        p.setNota(nota);

        socialRepo.criarPostagem(p, () -> {
            Toast.makeText(CriarPostagemActivity.this, R.string.sucesso_postagem, Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
