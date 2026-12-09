package com.projeto.catalogo.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.ItemRepository;
import com.projeto.catalogo.model.ItemSalvo;
import com.projeto.catalogo.model.StatusItem;
import com.projeto.catalogo.util.Sessao;

import java.util.Locale;

/** Detalhes do título + botão de reprodução de trailer + edição de status, nota e comentário. */
public class DetalhesActivity extends AppCompatActivity {

    public static final String EXTRA_ITEM = "item";

    private ItemRepository repositorio;
    private ItemSalvo item;     // dados exibidos (vindos da busca ou da lista)
    private ItemSalvo salvo;    // registro existente no Room, se houver

    private MaterialButton btnAssistirTrailer;
    private RadioGroup rgStatus;
    private RatingBar ratingBar;
    private TextView tvNota;
    private TextInputLayout layoutComentario;
    private TextInputEditText campoComentario;
    private Button btnSalvar;
    private Button btnRemover;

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

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        btnAssistirTrailer = findViewById(R.id.btnAssistirTrailer);
        rgStatus = findViewById(R.id.rgStatus);
        ratingBar = findViewById(R.id.ratingBar);
        tvNota = findViewById(R.id.tvNota);
        layoutComentario = findViewById(R.id.layoutComentario);
        campoComentario = findViewById(R.id.campoComentario);
        btnSalvar = findViewById(R.id.btnSalvar);
        btnRemover = findViewById(R.id.btnRemover);

        preencherDadosDoTitulo();
        carregarTrailer();
        atualizarTextoNota(0f);
        ratingBar.setOnRatingBarChangeListener((rb, nota, usuario) -> atualizarTextoNota(nota * 2f));

        // Alterna visibilidade da nota e comentário apenas quando "Assistido" estiver selecionado
        rgStatus.setOnCheckedChangeListener((group, checkedId) -> atualizarVisibilidadeAvaliacao(checkedId));
        atualizarVisibilidadeAvaliacao(rgStatus.getCheckedRadioButtonId());

        // Se o título já está salvo, carrega status/nota/comentário atuais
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
    }

    private void preencherDadosDoTitulo() {
        ((TextView) findViewById(R.id.tvTitulo)).setText(item.getTitulo());
        String ano = item.getAno() == null || item.getAno().isEmpty() ? "" : " • " + item.getAno();
        ((TextView) findViewById(R.id.tvInfo)).setText(String.format(Locale.getDefault(),
                "%s%s • TMDB ★ %.1f", item.getTipoRotulo(), ano, item.getNotaTmdb()));
        String sinopse = item.getSinopse();
        ((TextView) findViewById(R.id.tvSinopse)).setText(
                sinopse == null || sinopse.trim().isEmpty() ? "Sem sinopse disponível." : sinopse);
        Glide.with(this).load(item.getPosterUrl()).into((ImageView) findViewById(R.id.imgPoster));
    }

    private void carregarTrailer() {
        repositorio.buscarTrailerKey(item.getTmdbId(), item.getTipo(), new ItemRepository.Resultado<String>() {
            @Override
            public void onSucesso(String key) {
                btnAssistirTrailer.setVisibility(View.VISIBLE);
                btnAssistirTrailer.setOnClickListener(v -> abrirYouTube(key));
            }

            @Override
            public void onErro(String mensagem) {
                btnAssistirTrailer.setVisibility(View.GONE);
            }
        });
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

        // Se for "Assistido", salva a nota pessoal e o comentário; caso contrário, limpa esses dados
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
