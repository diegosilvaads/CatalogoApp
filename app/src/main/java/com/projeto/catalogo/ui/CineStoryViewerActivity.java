package com.projeto.catalogo.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;

import com.bumptech.glide.Glide;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.local.AppDatabase;
import com.projeto.catalogo.data.local.MensagemDiretaDao;
import com.projeto.catalogo.model.CineStory;
import com.projeto.catalogo.model.MensagemDireta;
import com.projeto.catalogo.util.Sessao;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Activity para exibição em tela cheia do CineStory e resposta por DM. */
public class CineStoryViewerActivity extends AppCompatActivity {

    public static final String EXTRA_STORY = "extra_story";

    private CineStory story;
    private MensagemDiretaDao mensagemDiretaDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cine_story_viewer);

        story = IntentCompat.getSerializableExtra(getIntent(), EXTRA_STORY, CineStory.class);
        if (story == null) {
            finish();
            return;
        }

        mensagemDiretaDao = AppDatabase.getInstance(this).mensagemDiretaDao();

        findViewById(R.id.btnFecharViewer).setOnClickListener(v -> finish());

        ImageView imgMedia = findViewById(R.id.imgStoryMedia);
        ImageView imgAvatar = findViewById(R.id.imgAvatarViewer);
        TextView tvNome = findViewById(R.id.tvNomeViewer);
        TextView tvLegenda = findViewById(R.id.tvLegendaViewer);
        TextView tvMedia = findViewById(R.id.tvMediaViewer);
        EditText editResposta = findViewById(R.id.editRespostaStory);

        tvNome.setText(story.getNomeUsuario());
        tvLegenda.setText(story.getLegenda());

        if (story.getTituloMedia() != null && !story.getTituloMedia().isEmpty()) {
            tvMedia.setText("🎬 " + story.getTituloMedia());
            tvMedia.setVisibility(View.VISIBLE);
        } else {
            tvMedia.setVisibility(View.GONE);
        }

        if (story.getAvatarUsuario() != null && !story.getAvatarUsuario().isEmpty()) {
            Glide.with(this).load(story.getAvatarUsuario()).circleCrop().into(imgAvatar);
        }

        if (story.getMidiaUrl() != null && !story.getMidiaUrl().isEmpty()) {
            Glide.with(this).load(story.getMidiaUrl()).into(imgMedia);
        }

        findViewById(R.id.btnEnviarRespostaStory).setOnClickListener(v -> {
            String resposta = editResposta.getText().toString().trim();
            if (resposta.isEmpty()) return;

            String userIdStr = Sessao.getUserId(this);
            long uId = userIdStr.isEmpty() ? 1 : Long.parseLong(userIdStr);

            MensagemDireta md = new MensagemDireta();
            md.setRemetenteId(uId);
            md.setDestinatarioId(story.getUsuarioId());
            md.setTexto("Respondeu ao seu CineStory: " + resposta);
            md.setTituloMedia(story.getTituloMedia());
            md.setPosterUrl(story.getPosterUrl());

            executor.execute(() -> {
                mensagemDiretaDao.enviarMensagem(md);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Resposta enviada via CineChat!", Toast.LENGTH_SHORT).show();
                    finish();
                });
            });
        });
    }
}
