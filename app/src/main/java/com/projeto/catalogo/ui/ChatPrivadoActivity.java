package com.projeto.catalogo.ui;

import android.os.Bundle;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.local.AppDatabase;
import com.projeto.catalogo.data.local.MensagemDiretaDao;
import com.projeto.catalogo.model.MensagemDireta;
import com.projeto.catalogo.util.Sessao;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Activity de chat privado em tempo real (CineChat DMs). */
public class ChatPrivadoActivity extends AppCompatActivity {

    private long amigoId;
    private String amigoNome;
    private long usuarioIdLogado;

    private MensagemDiretaDao mensagemDao;
    private MensagemDiretaAdapter adapter;
    private EditText editMensagemChat;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_privado);

        amigoId = getIntent().getLongExtra("EXTRA_AMIGO_ID", 1);
        amigoNome = getIntent().getStringExtra("EXTRA_AMIGO_NOME");
        if (amigoNome == null) amigoNome = "Amigo";

        String idStr = Sessao.getUserId(this);
        if (idStr.isEmpty()) {
            finish();
            return;
        }
        usuarioIdLogado = Long.parseLong(idStr);

        mensagemDao = AppDatabase.getInstance(this).mensagemDiretaDao();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("💬 " + amigoNome);
        toolbar.setNavigationOnClickListener(v -> finish());

        editMensagemChat = findViewById(R.id.editMensagemChat);
        RecyclerView recycler = findViewById(R.id.recyclerChatPrivado);

        adapter = new MensagemDiretaAdapter(usuarioIdLogado);
        LinearLayoutManager lm = new LinearLayoutManager(this);
        lm.setStackFromEnd(true);
        recycler.setLayoutManager(lm);
        recycler.setAdapter(adapter);

        findViewById(R.id.btnEnviarMensagemChat).setOnClickListener(v -> enviarMensagem());

        mensagemDao.conversarCom(usuarioIdLogado, amigoId).observe(this, lista -> {
            adapter.setMensagens(lista);
            if (lista != null && !lista.isEmpty()) {
                recycler.smoothScrollToPosition(lista.size() - 1);
            }
        });

        // Preenche recomendação enviada de outra tela se houver
        String tituloRecomendado = getIntent().getStringExtra("EXTRA_TITULO_RECOMENDADO");
        String posterRecomendado = getIntent().getStringExtra("EXTRA_POSTER_RECOMENDADO");
        if (tituloRecomendado != null) {
            enviarRecomendacao(tituloRecomendado, posterRecomendado);
        }
    }

    private void enviarMensagem() {
        String texto = editMensagemChat.getText().toString().trim();
        if (texto.isEmpty()) return;

        MensagemDireta md = new MensagemDireta();
        md.setRemetenteId(usuarioIdLogado);
        md.setDestinatarioId(amigoId);
        md.setTexto(texto);

        executor.execute(() -> {
            mensagemDao.enviarMensagem(md);
            runOnUiThread(() -> editMensagemChat.setText(""));
        });
    }

    private void enviarRecomendacao(String titulo, String poster) {
        MensagemDireta md = new MensagemDireta();
        md.setRemetenteId(usuarioIdLogado);
        md.setDestinatarioId(amigoId);
        md.setTexto("Recomendou um título para você!");
        md.setTituloMedia(titulo);
        md.setPosterUrl(poster);

        executor.execute(() -> mensagemDao.enviarMensagem(md));
    }
}
