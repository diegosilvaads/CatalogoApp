package com.projeto.catalogo.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.ItemRepository;
import com.projeto.catalogo.data.remote.TmdbCast;
import com.projeto.catalogo.data.remote.TmdbDetalhesResponse;
import com.projeto.catalogo.data.remote.TmdbProvider;
import com.projeto.catalogo.data.remote.TmdbWatchProvidersResponse;
import com.projeto.catalogo.model.ItemSalvo;
import com.projeto.catalogo.model.StatusItem;
import com.projeto.catalogo.util.Sessao;

import java.util.List;
import java.util.Locale;

/** Tela de detalhes imersiva do filme/série/jogo com Termômetro de Emoção, CineChat e Ações Sociais. */
public class DetalhesActivity extends AppCompatActivity {

    public static final String EXTRA_ITEM = "item";

    private ItemRepository repositorio;
    private ItemSalvo item;     // dados exibidos (vindos da busca ou da lista)
    private ItemSalvo salvo;    // registro existente no Room, se houver

    private ImageView imgBackdrop;
    private ImageView imgPoster;
    private TextView tvTitulo;
    private TextView tvInfo;
    private TextView tvBadgeTmdb;
    private TextView tvGeneros;
    private TextView tvSinopse;
    private TextView btnExpandirSinopse;

    private MaterialButton btnAssistirTrailer;
    private View cardOndeAssistir;
    private TextView tvSemProvedores;
    private ProviderAdapter providerAdapter;
    private CastAdapter castAdapter;

    private RadioGroup rgStatus;
    private RadioButton rbQueroVer;
    private RadioButton rbAssistido;
    private RatingBar ratingBar;
    private TextView tvNota;
    private TextInputLayout layoutComentario;
    private TextInputEditText campoComentario;
    private ChipGroup chipGroupTermometro;
    private Button btnSalvar;
    private Button btnRemover;
    private View btnCriarResenhaSocial;

    private boolean sinopseExpandida = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhes);

        item = IntentCompat.getSerializableExtra(getIntent(), EXTRA_ITEM, ItemSalvo.class);
        if (item == null) {
            finish();
            return;
        }
        repositorio = ItemRepository.getInstance(this);

        findViewById(R.id.btnVoltar).setOnClickListener(v -> finish());
        findViewById(R.id.btnCompartilharTopo).setOnClickListener(v -> compartilharTitulo());

        imgBackdrop = findViewById(R.id.imgBackdrop);
        imgPoster = findViewById(R.id.imgPoster);
        tvTitulo = findViewById(R.id.tvTitulo);
        tvInfo = findViewById(R.id.tvInfo);
        tvBadgeTmdb = findViewById(R.id.tvBadgeTmdb);
        tvGeneros = findViewById(R.id.tvGeneros);
        tvSinopse = findViewById(R.id.tvSinopse);
        btnExpandirSinopse = findViewById(R.id.btnExpandirSinopse);

        btnAssistirTrailer = findViewById(R.id.btnAssistirTrailer);
        cardOndeAssistir = findViewById(R.id.cardOndeAssistir);
        tvSemProvedores = findViewById(R.id.tvSemProvedores);

        rgStatus = findViewById(R.id.rgStatus);
        rbQueroVer = findViewById(R.id.rbQueroVer);
        rbAssistido = findViewById(R.id.rbAssistido);
        ratingBar = findViewById(R.id.ratingBar);
        tvNota = findViewById(R.id.tvNota);
        layoutComentario = findViewById(R.id.layoutComentario);
        campoComentario = findViewById(R.id.campoComentario);
        chipGroupTermometro = findViewById(R.id.chipGroupTermometro);
        btnSalvar = findViewById(R.id.btnSalvar);
        btnRemover = findViewById(R.id.btnRemover);
        btnCriarResenhaSocial = findViewById(R.id.btnCriarResenhaSocial);

        RecyclerView recyclerProviders = findViewById(R.id.recyclerProviders);
        providerAdapter = new ProviderAdapter();
        recyclerProviders.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerProviders.setAdapter(providerAdapter);

        RecyclerView recyclerElenco = findViewById(R.id.recyclerElenco);
        castAdapter = new CastAdapter();
        recyclerElenco.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerElenco.setAdapter(castAdapter);

        if (ItemSalvo.TIPO_JOGO.equals(item.getTipo())) {
            rbQueroVer.setText("Quero jogar");
            rbAssistido.setText("Zerado");
        }

        preencherDadosIniciais();
        if (!ItemSalvo.TIPO_JOGO.equals(item.getTipo())) {
            carregarDetalhesCompletosTMDB();
        } else {
            cardOndeAssistir.setVisibility(View.GONE);
            findViewById(R.id.recyclerElenco).setVisibility(View.GONE);
        }

        btnExpandirSinopse.setOnClickListener(v -> alternarExpansaoSinopse());
        atualizarTextoNota(0f);
        ratingBar.setOnRatingBarChangeListener((rb, nota, usuario) -> atualizarTextoNota(nota * 2f));

        rgStatus.setOnCheckedChangeListener((group, checkedId) -> atualizarVisibilidadeAvaliacao(checkedId));
        atualizarVisibilidadeAvaliacao(rgStatus.getCheckedRadioButtonId());

        repositorio.buscarSalvo(Sessao.getUserId(this), item.getTmdbId(), item.getTipo(),
                new ItemRepository.Resultado<ItemSalvo>() {
                    @Override
                    public void onSucesso(ItemSalvo dado) {
                        if (dado != null) {
                            salvo = dado;
                            aplicarItemSalvo(dado);
                        }
                    }

                    @Override
                    public void onErro(String mensagem) {
                        Toast.makeText(DetalhesActivity.this, mensagem, Toast.LENGTH_SHORT).show();
                    }
                });

        btnSalvar.setOnClickListener(v -> salvar());
        btnRemover.setOnClickListener(v -> confirmarRemocao());
        if (btnCriarResenhaSocial != null) {
            btnCriarResenhaSocial.setOnClickListener(v -> irParaCriarResenhaSocial());
        }
    }

    private void preencherDadosIniciais() {
        tvTitulo.setText(item.getTitulo());
        String ano = item.getAno() == null || item.getAno().isEmpty() ? "" : " • " + item.getAno();
        tvInfo.setText(item.getTipoRotulo() + ano);

        if (item.getNotaTmdb() <= 0.0) {
            tvBadgeTmdb.setText("⏳ Em breve");
        } else {
            tvBadgeTmdb.setText(String.format(Locale.getDefault(), "★ %.1f %s", item.getNotaTmdb(),
                    ItemSalvo.TIPO_JOGO.equals(item.getTipo()) ? "RAWG" : "TMDB"));
        }

        String sinopse = item.getSinopse();
        tvSinopse.setText(sinopse == null || sinopse.trim().isEmpty() ? "Sem sinopse disponível." : sinopse);
        Glide.with(this).load(item.getPosterUrl()).into(imgPoster);
        if (ItemSalvo.TIPO_JOGO.equals(item.getTipo())) {
            Glide.with(this).load(item.getPosterUrl()).into(imgBackdrop);
        }
    }

    private void carregarDetalhesCompletosTMDB() {
        repositorio.buscarDetalhesCompletos(item.getTmdbId(), item.getTipo(), new ItemRepository.Resultado<TmdbDetalhesResponse>() {
            @Override
            public void onSucesso(TmdbDetalhesResponse res) {
                if (res.getBackdropUrl() != null) {
                    Glide.with(DetalhesActivity.this).load(res.getBackdropUrl()).into(imgBackdrop);
                }

                String duracao = res.getInfoDuracaoOuTemporadas();
                if (!duracao.isEmpty()) {
                    String ano = res.getAno().isEmpty() ? "" : " • " + res.getAno();
                    tvInfo.setText(item.getTipoRotulo() + ano + " • " + duracao);
                }

                List<TmdbDetalhesResponse.Genre> generos = res.getGenres();
                if (!generos.isEmpty()) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < generos.size(); i++) {
                        sb.append(generos.get(i).getName());
                        if (i < generos.size() - 1) sb.append(" • ");
                    }
                    tvGeneros.setText(sb.toString());
                    tvGeneros.setVisibility(View.VISIBLE);
                }

                String trailerKey = res.getTrailerKey();
                if (trailerKey != null && !trailerKey.isEmpty()) {
                    btnAssistirTrailer.setVisibility(View.VISIBLE);
                    btnAssistirTrailer.setOnClickListener(v -> abrirYouTube(trailerKey));
                }

                List<TmdbCast> elenco = res.getElencoPrincipal();
                if (elenco != null && !elenco.isEmpty()) {
                    castAdapter.setElenco(elenco);
                }

                TmdbWatchProvidersResponse.RegionProviders br = res.getProvedoresBrasil();
                if (br != null) {
                    List<TmdbProvider> provedores = br.getTodosUnicos();
                    if (!provedores.isEmpty()) {
                        providerAdapter.setProvedores(provedores);
                        findViewById(R.id.recyclerProviders).setVisibility(View.VISIBLE);
                        tvSemProvedores.setVisibility(View.GONE);
                    }
                }
            }

            @Override
            public void onErro(String mensagem) {
                // Silencioso
            }
        });
    }

    private void alternarExpansaoSinopse() {
        sinopseExpandida = !sinopseExpandida;
        tvSinopse.setMaxLines(sinopseExpandida ? 100 : 3);
        btnExpandirSinopse.setText(sinopseExpandida ? "Ver menos" : "Ver mais");
    }

    private void abrirYouTube(String key) {
        try {
            Intent appIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:" + key));
            startActivity(appIntent);
        } catch (Exception e) {
            Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=" + key));
            startActivity(webIntent);
        }
    }

    private void compartilharTitulo() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        String texto = "Confira " + item.getTitulo() + " (" + item.getTipoRotulo() + ") no aplicativo Meu Catálogo!";
        shareIntent.putExtra(Intent.EXTRA_TEXT, texto);
        startActivity(Intent.createChooser(shareIntent, "Compartilhar título via"));
    }

    private void recomendarViaChat() {
        Intent intent = new Intent(this, ConversasActivity.class);
        intent.putExtra("EXTRA_TITULO_RECOMENDADO", item.getTitulo());
        intent.putExtra("EXTRA_POSTER_RECOMENDADO", item.getPosterUrl());
        startActivity(intent);
    }

    private void irParaCriarResenhaSocial() {
        Intent intent = new Intent(this, CriarPostagemActivity.class);
        intent.putExtra("EXTRA_TITULO_PREENCHIDO", item.getTitulo());
        intent.putExtra("EXTRA_TMDB_ID", item.getTmdbId());
        intent.putExtra("EXTRA_TIPO", item.getTipo());
        intent.putExtra("EXTRA_POSTER_URL", item.getPosterUrl());
        startActivity(intent);
    }

    private void atualizarVisibilidadeAvaliacao(int checkedId) {
        boolean eAssistido = (checkedId == R.id.rbAssistido);
        int visibilidade = eAssistido ? View.VISIBLE : View.GONE;
        tvNota.setVisibility(visibilidade);
        ratingBar.setVisibility(visibilidade);
        layoutComentario.setVisibility(visibilidade);
    }

    private void aplicarItemSalvo(ItemSalvo dado) {
        if (StatusItem.FAVORITO.equals(dado.getStatus())) {
            rgStatus.check(R.id.rbFavorito);
        } else if (StatusItem.ASSISTIDO.equals(dado.getStatus())) {
            rgStatus.check(R.id.rbAssistido);
        } else {
            rgStatus.check(R.id.rbQueroVer);
        }
        ratingBar.setRating(dado.getNotaPessoal() / 2f);
        campoComentario.setText(dado.getComentario());
        btnRemover.setVisibility(View.VISIBLE);

        if (dado.getTagSensacao() != null && chipGroupTermometro != null) {
            for (int i = 0; i < chipGroupTermometro.getChildCount(); i++) {
                Chip chip = (Chip) chipGroupTermometro.getChildAt(i);
                if (chip != null && dado.getTagSensacao().equals(chip.getText().toString())) {
                    chip.setChecked(true);
                    break;
                }
            }
        }
    }

    private String obterSensacaoSelecionada() {
        if (chipGroupTermometro == null) return null;
        int checkedId = chipGroupTermometro.getCheckedChipId();
        if (checkedId != -1) {
            Chip chip = findViewById(checkedId);
            if (chip != null) return chip.getText().toString();
        }
        return null;
    }

    private void atualizarTextoNota(float nota) {
        tvNota.setText(String.format(Locale.getDefault(), "%s: %.1f/10",
                getString(R.string.sua_nota), nota));
    }

    private String statusSelecionado() {
        int id = rgStatus.getCheckedRadioButtonId();
        if (id == R.id.rbFavorito) return StatusItem.FAVORITO;
        if (id == R.id.rbAssistido) return StatusItem.ASSISTIDO;
        return StatusItem.QUERO_VER;
    }

    private void salvar() {
        ItemSalvo alvo = salvo != null ? salvo : item;
        alvo.setUserId(Sessao.getUserId(this));

        String status = statusSelecionado();
        alvo.setStatus(status);
        alvo.setTagSensacao(obterSensacaoSelecionada());

        if (StatusItem.ASSISTIDO.equals(status)) {
            alvo.setNotaPessoal(ratingBar.getRating() * 2f);
            alvo.setComentario(campoComentario.getText() == null
                    ? "" : campoComentario.getText().toString().trim());
        } else {
            alvo.setNotaPessoal(0f);
            alvo.setComentario("");
        }

        repositorio.salvar(alvo, new ItemRepository.Resultado<ItemSalvo>() {
            @Override
            public void onSucesso(ItemSalvo dado) {
                Toast.makeText(DetalhesActivity.this, "Salvo na sua lista!", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onErro(String mensagem) {
                Toast.makeText(DetalhesActivity.this, mensagem, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmarRemocao() {
        new MaterialAlertDialogBuilder(this)
                .setMessage(R.string.confirmar_remocao)
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.confirmar, (d, w) ->
                        repositorio.remover(salvo, () -> {
                            Toast.makeText(this, "Removido da lista.", Toast.LENGTH_SHORT).show();
                            finish();
                        }))
                .show();
    }
}
