package com.projeto.catalogo.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.projeto.catalogo.R;

import java.util.Random;

/** Lobby para criar e entrar em Salas de Match. */
public class MatchLobbyActivity extends AppCompatActivity {

    private ChipGroup chipGroupStreamings;
    private View containerCodigoGerado;
    private TextView tvCodigoSala;
    private EditText editCodigoEntrar;

    private String codigoSalaGerado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_lobby);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        chipGroupStreamings = findViewById(R.id.chipGroupStreamings);
        containerCodigoGerado = findViewById(R.id.containerCodigoGerado);
        tvCodigoSala = findViewById(R.id.tvCodigoSala);
        editCodigoEntrar = findViewById(R.id.editCodigoEntrar);

        findViewById(R.id.btnGerarSala).setOnClickListener(v -> gerarSala());
        findViewById(R.id.btnCompartilharCodigo).setOnClickListener(v -> compartilharCodigo());
        findViewById(R.id.btnIniciarSwipeCriador).setOnClickListener(v -> iniciarSwipe(codigoSalaGerado));
        findViewById(R.id.btnEntrarSala).setOnClickListener(v -> entrarSala());
    }

    private void gerarSala() {
        codigoSalaGerado = gerarCodigoAleatorio();
        tvCodigoSala.setText(codigoSalaGerado);
        containerCodigoGerado.setVisibility(View.VISIBLE);
        Toast.makeText(this, "Sala gerada! Compartilhe o código com seu amigo.", Toast.LENGTH_SHORT).show();
    }

    private String gerarCodigoAleatorio() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder("CAT");
        Random random = new Random();
        for (int i = 0; i < 3; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private String obterProvedoresSelecionados() {
        StringBuilder sb = new StringBuilder();
        if (chipGroupStreamings != null) {
            for (int i = 0; i < chipGroupStreamings.getChildCount(); i++) {
                Chip chip = (Chip) chipGroupStreamings.getChildAt(i);
                if (chip != null && chip.isChecked()) {
                    if (chip.getId() == R.id.chipNetflix) sb.append("8|");
                    else if (chip.getId() == R.id.chipPrime) sb.append("119|");
                    else if (chip.getId() == R.id.chipMax) sb.append("1899|");
                    else if (chip.getId() == R.id.chipDisney) sb.append("337|");
                    else if (chip.getId() == R.id.chipGloboplay) sb.append("307|");
                }
            }
        }
        if (sb.length() > 0 && sb.charAt(sb.length() - 1) == '|') {
            sb.deleteCharAt(sb.length() - 1);
        }
        return sb.toString();
    }

    private void compartilharCodigo() {
        if (codigoSalaGerado == null) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Código da Sala", codigoSalaGerado);
        if (clipboard != null) clipboard.setPrimaryClip(clip);

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, "Bora escolher um filme no Meu Catálogo? Entre na minha sala com o código: " + codigoSalaGerado);
        startActivity(Intent.createChooser(shareIntent, "Compartilhar código da sala via"));
    }

    private void entrarSala() {
        String codigo = editCodigoEntrar.getText().toString().trim().toUpperCase();
        if (codigo.length() < 6) {
            Toast.makeText(this, "Digite um código de 6 caracteres válido.", Toast.LENGTH_SHORT).show();
            return;
        }
        iniciarSwipe(codigo);
    }

    private void iniciarSwipe(String codigoSala) {
        Intent intent = new Intent(this, MatchSwipeActivity.class);
        intent.putExtra("EXTRA_CODIGO_SALA", codigoSala);
        intent.putExtra("EXTRA_PROVEDORES_IDS", obterProvedoresSelecionados());
        startActivity(intent);
    }
}
