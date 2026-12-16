package com.projeto.catalogo.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.local.AppDatabase;
import com.projeto.catalogo.data.local.ClubeDao;
import com.projeto.catalogo.model.ClubeMedia;
import com.projeto.catalogo.util.Sessao;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Activity para criação de um novo Clube do Filme/Série/Jogo com amigos. */
public class CriarClubeActivity extends AppCompatActivity {

    private EditText editNomeClube;
    private EditText editTituloMediaClube;
    private EditText editPrazoClube;

    private ClubeDao clubeDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_criar_clube);

        clubeDao = AppDatabase.getInstance(this).clubeDao();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        editNomeClube = findViewById(R.id.editNomeClube);
        editTituloMediaClube = findViewById(R.id.editTituloMediaClube);
        editPrazoClube = findViewById(R.id.editPrazoClube);

        findViewById(R.id.btnCriarClube).setOnClickListener(v -> criarClube());
    }

    private void criarClube() {
        String nome = editNomeClube.getText().toString().trim();
        String titulo = editTituloMediaClube.getText().toString().trim();
        String prazo = editPrazoClube.getText().toString().trim();

        if (nome.isEmpty() || titulo.isEmpty()) {
            Toast.makeText(this, "Preencha o nome do clube e o título escolhido.", Toast.LENGTH_SHORT).show();
            return;
        }

        String userIdStr = Sessao.getUserId(this);
        long criadorId = userIdStr.isEmpty() ? 1 : Long.parseLong(userIdStr);

        ClubeMedia clube = new ClubeMedia();
        clube.setNomeClube(nome);
        clube.setTituloMedia(titulo);
        clube.setPrazoData(prazo.isEmpty() ? "Sem prazo fixo" : prazo);
        clube.setUsuarioCriadorId(criadorId);

        executor.execute(() -> {
            long id = clubeDao.criarClube(clube);
            clube.setId(id);
            runOnUiThread(() -> {
                Toast.makeText(CriarClubeActivity.this, "Clube criado com sucesso!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(CriarClubeActivity.this, ClubeDetalhesActivity.class);
                intent.putExtra("EXTRA_CLUBE_ID", id);
                startActivity(intent);
                finish();
            });
        });
    }
}
