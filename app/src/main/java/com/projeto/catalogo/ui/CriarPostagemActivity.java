package com.projeto.catalogo.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.SocialRepository;
import com.projeto.catalogo.model.Postagem;
import com.projeto.catalogo.util.MidiaUtils;
import com.projeto.catalogo.util.Sessao;

/** Activity para criar e publicar uma nova resenha/postagem na rede social (com foto de Câmera/Galeria e aviso de spoiler). */
public class CriarPostagemActivity extends AppCompatActivity {

    private EditText editTextoPostagem;
    private EditText editTituloFilme;
    private RatingBar ratingBarPostagem;
    private MaterialSwitch switchSpoiler;
    private Button btnPublicar;
    private Button btnCamera;
    private Button btnGaleria;
    private View containerPreviewFoto;
    private ImageView imgPreviewFoto;
    private View btnRemoverFoto;

    private SocialRepository socialRepo;
    private long usuarioId;
    private String nomeUsuario;
    private String avatarUsuario = "";

    private Uri uriFotoCameraTemp;
    private String caminhoFotoSelecionadaLocal;

    private final ActivityResultLauncher<String> requestCameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (Boolean.TRUE.equals(isGranted)) {
                    abrirCameraInterno();
                } else {
                    Toast.makeText(this, "Permissão de câmera é necessária para tirar fotos.", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<String> launcherGaleria =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    caminhoFotoSelecionadaLocal = MidiaUtils.salvarFotoLocal(this, uri);
                    exibirPreviewFoto(caminhoFotoSelecionadaLocal);
                }
            });

    private final ActivityResultLauncher<Uri> launcherCamera =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), sucesso -> {
                if (Boolean.TRUE.equals(sucesso) && uriFotoCameraTemp != null) {
                    caminhoFotoSelecionadaLocal = MidiaUtils.salvarFotoLocal(this, uriFotoCameraTemp);
                    exibirPreviewFoto(caminhoFotoSelecionadaLocal);
                }
            });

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
        socialRepo.buscarUsuarioPorId(usuarioId, u -> {
            if (u != null && u.getAvatarUrl() != null) {
                avatarUsuario = u.getAvatarUrl();
            }
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        editTextoPostagem = findViewById(R.id.editTextoPostagem);
        editTituloFilme = findViewById(R.id.editTituloFilme);
        ratingBarPostagem = findViewById(R.id.ratingBarPostagem);
        switchSpoiler = findViewById(R.id.switchSpoiler);
        btnPublicar = findViewById(R.id.btnPublicar);

        btnCamera = findViewById(R.id.btnCamera);
        btnGaleria = findViewById(R.id.btnGaleria);
        containerPreviewFoto = findViewById(R.id.containerPreviewFoto);
        imgPreviewFoto = findViewById(R.id.imgPreviewFoto);
        btnRemoverFoto = findViewById(R.id.btnRemoverFoto);

        String tituloPreenchido = getIntent().getStringExtra("EXTRA_TITULO_PREENCHIDO");
        if (tituloPreenchido != null && !tituloPreenchido.isEmpty()) {
            editTituloFilme.setText(tituloPreenchido);
        }

        btnGaleria.setOnClickListener(v -> launcherGaleria.launch("image/*"));
        btnCamera.setOnClickListener(v -> abrirCamera());
        btnRemoverFoto.setOnClickListener(v -> removerFoto());

        btnPublicar.setOnClickListener(v -> publicar());
    }

    private void abrirCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            abrirCameraInterno();
        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void abrirCameraInterno() {
        uriFotoCameraTemp = MidiaUtils.criarUriFotoTemp(this);
        if (uriFotoCameraTemp != null) {
            launcherCamera.launch(uriFotoCameraTemp);
        } else {
            Toast.makeText(this, "Erro ao preparar arquivo para foto.", Toast.LENGTH_SHORT).show();
        }
    }

    private void exibirPreviewFoto(String caminhoFoto) {
        if (caminhoFoto != null && !caminhoFoto.isEmpty()) {
            containerPreviewFoto.setVisibility(View.VISIBLE);
            Glide.with(this).load(caminhoFoto).into(imgPreviewFoto);
        } else {
            removerFoto();
        }
    }

    private void removerFoto() {
        caminhoFotoSelecionadaLocal = null;
        containerPreviewFoto.setVisibility(View.GONE);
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
        p.setAvatarUsuario(avatarUsuario);
        p.setTexto(texto);
        p.setTituloFilme(tituloFilme);
        p.setNota(nota);
        p.setTemSpoiler(switchSpoiler != null && switchSpoiler.isChecked());
        if (caminhoFotoSelecionadaLocal != null) {
            p.setImagemPostagemUrl(caminhoFotoSelecionadaLocal);
        }

        socialRepo.criarPostagem(p, () -> {
            Toast.makeText(CriarPostagemActivity.this, R.string.sucesso_postagem, Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
