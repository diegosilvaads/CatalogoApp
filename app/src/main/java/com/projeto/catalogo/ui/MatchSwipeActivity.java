package com.projeto.catalogo.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.ItemRepository;
import com.projeto.catalogo.model.ItemSalvo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Tela de deslizar cards para a Sala de Match. */
public class MatchSwipeActivity extends AppCompatActivity {

    private String codigoSala;
    private String provedoresIds;
    private ItemRepository repo;

    private TextView tvProgressoCard;
    private ProgressBar progressSwipe;
    private MaterialCardView cardSwipePrincipal;
    private ImageView imgPosterSwipe;
    private TextView tvTituloSwipe;
    private TextView tvInfoSwipe;
    private TextView tvBadgeSwipe;
    private TextView tvSinopseSwipe;

    private FloatingActionButton btnPularSwipe;
    private FloatingActionButton btnCurtirSwipe;

    private List<ItemSalvo> listaTitulos = new ArrayList<>();
    private final Set<Integer> curtidasLocais = new HashSet<>();
    private int indiceAtual = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_swipe);

        codigoSala = getIntent().getStringExtra("EXTRA_CODIGO_SALA");
        provedoresIds = getIntent().getStringExtra("EXTRA_PROVEDORES_IDS");
        if (codigoSala == null) codigoSala = "CAT001";

        repo = ItemRepository.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("🍿 Sala " + codigoSala);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvProgressoCard = findViewById(R.id.tvProgressoCard);
        progressSwipe = findViewById(R.id.progressSwipe);
        cardSwipePrincipal = findViewById(R.id.cardSwipePrincipal);
        imgPosterSwipe = findViewById(R.id.imgPosterSwipe);
        tvTituloSwipe = findViewById(R.id.tvTituloSwipe);
        tvInfoSwipe = findViewById(R.id.tvInfoSwipe);
        tvBadgeSwipe = findViewById(R.id.tvBadgeSwipe);
        tvSinopseSwipe = findViewById(R.id.tvSinopseSwipe);

        btnPularSwipe = findViewById(R.id.btnPularSwipe);
        btnCurtirSwipe = findViewById(R.id.btnCurtirSwipe);

        btnPularSwipe.setOnClickListener(v -> proximoCard(false));
        btnCurtirSwipe.setOnClickListener(v -> proximoCard(true));

        carregarTitulosMatch();
    }

    private void carregarTitulosMatch() {
        progressSwipe.setVisibility(View.VISIBLE);
        cardSwipePrincipal.setVisibility(View.GONE);

        repo.descobrirFilmesPorProvedores(provedoresIds, new ItemRepository.Resultado<List<ItemSalvo>>() {
            @Override
            public void onSucesso(List<ItemSalvo> dado) {
                progressSwipe.setVisibility(View.GONE);
                if (dado != null && !dado.isEmpty()) {
                    listaTitulos = dado;
                    indiceAtual = 0;
                    exibirCardAtual();
                } else {
                    Toast.makeText(MatchSwipeActivity.this, "Nenhum filme encontrado para os provedores selecionados.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onErro(String mensagem) {
                progressSwipe.setVisibility(View.GONE);
                Toast.makeText(MatchSwipeActivity.this, mensagem, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void exibirCardAtual() {
        if (indiceAtual >= listaTitulos.size()) {
            Toast.makeText(this, "Você chegou ao fim dos títulos desta sala!", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        ItemSalvo item = listaTitulos.get(indiceAtual);
        cardSwipePrincipal.setVisibility(View.VISIBLE);
        tvProgressoCard.setText(String.format(Locale.getDefault(), "Card %d de %d", indiceAtual + 1, listaTitulos.size()));

        tvTituloSwipe.setText(item.getTitulo());
        String ano = item.getAno() == null || item.getAno().isEmpty() ? "" : " • " + item.getAno();
        tvInfoSwipe.setText(item.getTipoRotulo() + ano);

        if (item.getNotaTmdb() <= 0.0) {
            tvBadgeSwipe.setText("⏳ Em breve");
        } else {
            tvBadgeSwipe.setText(String.format(Locale.getDefault(), "★ %.1f TMDB", item.getNotaTmdb()));
        }

        String sinopse = item.getSinopse();
        tvSinopseSwipe.setText(sinopse == null || sinopse.isEmpty() ? "Sem sinopse disponível." : sinopse);

        if (item.getPosterUrl() != null && !item.getPosterUrl().isEmpty()) {
            Glide.with(this).load(item.getPosterUrl()).into(imgPosterSwipe);
        }
    }

    private void proximoCard(boolean curtiu) {
        if (indiceAtual < listaTitulos.size()) {
            ItemSalvo itemAtual = listaTitulos.get(indiceAtual);
            if (curtiu) {
                curtidasLocais.add(itemAtual.getTmdbId());
                // Simulação/Checagem de Match no 2º item ou aleatório para demonstração imediata
                if (indiceAtual % 2 == 1 || curtidasLocais.size() >= 2) {
                    MatchCelebrationDialog.exibir(this, itemAtual, () -> {
                        indiceAtual++;
                        exibirCardAtual();
                    });
                    return;
                }
            }
            indiceAtual++;
            exibirCardAtual();
        }
    }
}
