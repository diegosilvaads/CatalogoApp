package com.projeto.catalogo.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.local.AppDatabase;
import com.projeto.catalogo.data.local.ClubeDao;
import com.projeto.catalogo.model.ClubeMedia;
import com.projeto.catalogo.model.ComentarioClube;
import com.projeto.catalogo.util.Sessao;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Activity para interação e chat dentro do Clube com Trava Anti-Spoiler por progresso. */
public class ClubeDetalhesActivity extends AppCompatActivity {

    private long clubeId;
    private ClubeDao clubeDao;

    private TextView tvNomeClube;
    private TextView tvTituloMediaClube;
    private TextView tvPrazoClube;
    private SeekBar seekBarProgresso;
    private TextView tvValorProgresso;
    private EditText editNovoComentarioClube;
    private TextView tvVazioComentariosClube;

    private int progressoAtual = 1;
    private long usuarioId;
    private String nomeUsuario;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clube_detalhes);

        clubeId = getIntent().getLongExtra("EXTRA_CLUBE_ID", 1);

        String idStr = Sessao.getUserId(this);
        usuarioId = idStr.isEmpty() ? 1 : Long.parseLong(idStr);
        nomeUsuario = Sessao.getUserNome(this);
        if (nomeUsuario.isEmpty()) nomeUsuario = "Membro " + usuarioId;

        clubeDao = AppDatabase.getInstance(this).clubeDao();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvNomeClube = findViewById(R.id.tvNomeClube);
        tvTituloMediaClube = findViewById(R.id.tvTituloMediaClube);
        tvPrazoClube = findViewById(R.id.tvPrazoClube);
        seekBarProgresso = findViewById(R.id.seekBarProgresso);
        tvValorProgresso = findViewById(R.id.tvValorProgresso);
        editNovoComentarioClube = findViewById(R.id.editNovoComentarioClube);
        tvVazioComentariosClube = findViewById(R.id.tvVazioComentariosClube);

        RecyclerView recycler = findViewById(R.id.recyclerComentariosClube);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        seekBarProgresso.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                progressoAtual = Math.max(1, progress);
                tvValorProgresso.setText("Ponto " + progressoAtual);
                carregarComentariosProtegidos();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        tvValorProgresso.setText("Ponto 1");

        clubeDao.buscarClubePorId(clubeId).observe(this, c -> {
            if (c != null) {
                tvNomeClube.setText("🎬 " + c.getNomeClube());
                tvTituloMediaClube.setText("Título: " + c.getTituloMedia());
                tvPrazoClube.setText("📅 Prazo: " + c.getPrazoData());
            }
        });

        findViewById(R.id.btnEnviarComentarioClube).setOnClickListener(v -> enviarComentario());

        carregarComentariosProtegidos();
    }

    private void carregarComentariosProtegidos() {
        clubeDao.listarComentariosSemSpoiler(clubeId, progressoAtual).observe(this, lista -> {
            tvVazioComentariosClube.setVisibility(lista == null || lista.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void enviarComentario() {
        String texto = editNovoComentarioClube.getText().toString().trim();
        if (texto.isEmpty()) return;

        ComentarioClube cc = new ComentarioClube();
        cc.setClubeId(clubeId);
        cc.setUsuarioId(usuarioId);
        cc.setNomeUsuario(nomeUsuario);
        cc.setTexto(texto);
        cc.setPontoProgresso(progressoAtual);

        executor.execute(() -> {
            clubeDao.adicionarComentario(cc);
            runOnUiThread(() -> {
                editNovoComentarioClube.setText("");
                Toast.makeText(this, "Comentário enviado no Ponto " + progressoAtual + "!", Toast.LENGTH_SHORT).show();
            });
        });
    }
}
