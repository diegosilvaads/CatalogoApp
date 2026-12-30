package com.projeto.catalogo.ui;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.local.AppDatabase;
import com.projeto.catalogo.data.local.CineStoryDao;
import com.projeto.catalogo.model.CineStory;
import com.projeto.catalogo.util.MidiaUtils;
import com.projeto.catalogo.util.Sessao;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Activity para criação de um CineStory de 24h. */
public class CriarCineStoryActivity extends AppCompatActivity {

    private EditText editLegendaStory;
    private EditText editMediaStory;
    private ImageView imgPreviewStory;

    private String caminhoFotoLocal;
    private CineStoryDao cineStoryDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final ActivityResultLauncher<String> launcherGaleria =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    caminhoFotoLocal = MidiaUtils.salvarFotoLocal(this, uri);
                    imgPreviewStory.setVisibility(View.VISIBLE);
                    Glide.with(this).load(caminhoFotoLocal).into(imgPreviewStory);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_criar_cine_story);

        cineStoryDao = AppDatabase.getInstance(this).cineStoryDao();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        editLegendaStory = findViewById(R.id.editLegendaStory);
        editMediaStory = findViewById(R.id.editMediaStory);
        imgPreviewStory = findViewById(R.id.imgPreviewStory);

        findViewById(R.id.btnGaleriaStory).setOnClickListener(v -> launcherGaleria.launch("image/*"));
        findViewById(R.id.btnCameraStory).setOnClickListener(v -> launcherGaleria.launch("image/*"));
        findViewById(R.id.btnPublicarStory).setOnClickListener(v -> publicar());
    }

    private void publicar() {
        String legenda = editLegendaStory.getText().toString().trim();
        String media = editMediaStory.getText().toString().trim();

        String userIdStr = Sessao.getUserId(this);
        long uId = userIdStr.isEmpty() ? 1 : Long.parseLong(userIdStr);
        String nome = Sessao.getUserNome(this);
        if (nome.isEmpty()) nome = "Cineasta " + uId;

        CineStory story = new CineStory();
        story.setUsuarioId(uId);
        story.setNomeUsuario(nome);
        story.setLegenda(legenda);
        story.setTituloMedia(media);
        if (caminhoFotoLocal != null) {
            story.setMidiaUrl(caminhoFotoLocal);
        }

        executor.execute(() -> {
            cineStoryDao.publicarStory(story);
            runOnUiThread(() -> {
                Toast.makeText(CriarCineStoryActivity.this, "CineStory publicado! Visível por 24h.", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}
