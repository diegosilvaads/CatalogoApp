package com.projeto.catalogo.ui;

import android.content.Context;
import android.content.Intent;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwner;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.SocialRepository;
import com.projeto.catalogo.model.Postagem;
import com.projeto.catalogo.util.Sessao;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Adapter para exibir postagens e resenhas no Feed Social estilo Facebook com suporte a Spoilers e Ads Nativos a cada 7 posts. */
public class PostagemAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_POSTAGEM = 0;
    private static final int TYPE_NATIVE_AD = 1;

    public interface OnUsuarioClickListener {
        void onUsuarioClick(long usuarioId);
    }

    private List<Postagem> lista = new ArrayList<>();
    private final OnUsuarioClickListener usuarioClickListener;

    public PostagemAdapter(OnUsuarioClickListener listener) {
        this.usuarioClickListener = listener;
    }

    public void setPostagens(List<Postagem> postagens) {
        this.lista = postagens != null ? postagens : new ArrayList<>();
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        // Intercala um anúncio nativo a cada 7 publicações se o usuário NÃO for Pro
        if (position > 0 && position % 7 == 6 && !lista.isEmpty()) {
            return TYPE_NATIVE_AD;
        }
        return TYPE_POSTAGEM;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_NATIVE_AD) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_postagem_ad, parent, false);
            return new NativeAdViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_postagem, parent, false);
            return new PostagemViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Context context = holder.itemView.getContext();

        if (getItemViewType(position) == TYPE_NATIVE_AD) {
            NativeAdViewHolder adHolder = (NativeAdViewHolder) holder;
            adHolder.btnAdAcao.setOnClickListener(v -> {
                if (context instanceof FragmentActivity) {
                    PlanosProBottomSheet.newInstance(() -> notifyDataSetChanged())
                            .show(((FragmentActivity) context).getSupportFragmentManager(), "pro_sheet");
                }
            });
            return;
        }

        PostagemViewHolder pHolder = (PostagemViewHolder) holder;
        Postagem item = lista.get(position);
        SocialRepository socialRepo = SocialRepository.getInstance(context);

        String idStr = Sessao.getUserId(context);
        long usuarioIdLogado = idStr.isEmpty() ? 0 : Long.parseLong(idStr);

        pHolder.tvNomeUsuario.setText(item.getNomeUsuario());

        // Foto do Avatar
        if (item.getAvatarUsuario() != null && !item.getAvatarUsuario().isEmpty()) {
            Glide.with(context).load(item.getAvatarUsuario()).circleCrop().into(pHolder.imgAvatarUsuario);
        } else {
            pHolder.imgAvatarUsuario.setImageResource(R.drawable.ic_person);
        }

        CharSequence dataFormatada = DateUtils.getRelativeTimeSpanString(
                item.getDataCriacao(),
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS);
        pHolder.tvDataPostagem.setText(dataFormatada);

        pHolder.tvTextoPostagem.setText(item.getTexto());

        if (usuarioClickListener != null) {
            View.OnClickListener clickListener = v -> usuarioClickListener.onUsuarioClick(item.getUsuarioId());
            pHolder.tvNomeUsuario.setOnClickListener(clickListener);
            pHolder.imgAvatarUsuario.setOnClickListener(clickListener);
        }

        // Suporte a Tarja de Aviso de Spoiler
        if (item.isTemSpoiler()) {
            pHolder.cardAvisoSpoiler.setVisibility(View.VISIBLE);
            pHolder.tvTextoPostagem.setVisibility(View.GONE);
            pHolder.imgFotoPostagem.setVisibility(View.GONE);

            pHolder.cardAvisoSpoiler.setOnClickListener(v -> {
                pHolder.cardAvisoSpoiler.setVisibility(View.GONE);
                pHolder.tvTextoPostagem.setVisibility(View.VISIBLE);
                if (item.getImagemPostagemUrl() != null && !item.getImagemPostagemUrl().isEmpty()) {
                    pHolder.imgFotoPostagem.setVisibility(View.VISIBLE);
                    Glide.with(context).load(item.getImagemPostagemUrl()).into(pHolder.imgFotoPostagem);
                }
            });
        } else {
            pHolder.cardAvisoSpoiler.setVisibility(View.GONE);
            pHolder.tvTextoPostagem.setVisibility(View.VISIBLE);
            if (item.getImagemPostagemUrl() != null && !item.getImagemPostagemUrl().isEmpty()) {
                pHolder.imgFotoPostagem.setVisibility(View.VISIBLE);
                Glide.with(context).load(item.getImagemPostagemUrl()).into(pHolder.imgFotoPostagem);
            } else {
                pHolder.imgFotoPostagem.setVisibility(View.GONE);
            }
        }

        // Opção de excluir se a postagem for do usuário logado
        if (usuarioIdLogado != 0 && usuarioIdLogado == item.getUsuarioId()) {
            pHolder.btnOpcoesPostagem.setVisibility(View.VISIBLE);
            pHolder.btnOpcoesPostagem.setOnClickListener(v -> {
                new MaterialAlertDialogBuilder(context)
                        .setTitle("Excluir publicação")
                        .setMessage("Deseja realmente remover esta publicação do seu feed?")
                        .setNegativeButton(R.string.cancelar, null)
                        .setPositiveButton("Excluir", (dialog, which) ->
                                socialRepo.removerPostagem(item, () ->
                                        Toast.makeText(context, "Publicação removida.", Toast.LENGTH_SHORT).show()))
                        .show();
            });
        } else {
            pHolder.btnOpcoesPostagem.setVisibility(View.GONE);
        }

        // Exibir card de filme/série se houver
        if (item.getTituloFilme() != null && !item.getTituloFilme().isEmpty()) {
            pHolder.containerFilme.setVisibility(View.VISIBLE);
            pHolder.tvTituloFilme.setText(item.getTituloFilme());
            if (item.getNota() > 0) {
                pHolder.tvNotaPostagem.setText(String.format(Locale.getDefault(), "Nota: ★ %.1f", item.getNota()));
                pHolder.tvNotaPostagem.setVisibility(View.VISIBLE);
            } else {
                pHolder.tvNotaPostagem.setVisibility(View.GONE);
            }
            if (item.getPosterUrl() != null && !item.getPosterUrl().isEmpty()) {
                Glide.with(context).load(item.getPosterUrl()).into(pHolder.imgPosterFilme);
            } else {
                pHolder.imgPosterFilme.setImageResource(R.drawable.ic_bookmark);
            }
        } else {
            pHolder.containerFilme.setVisibility(View.GONE);
        }

        // Configuração da Barra de Métricas estilo Facebook com LiveData
        if (context instanceof LifecycleOwner) {
            LifecycleOwner owner = (LifecycleOwner) context;

            socialRepo.contarCurtidas(item.getId()).observe(owner,
                    qtd -> {
                        int count = (qtd != null ? qtd : 0);
                        pHolder.tvMetricaCurtidas.setText(String.format(Locale.getDefault(), "❤️ %d %s",
                                count, count == 1 ? "curtida" : "curtidas"));
                    });

            socialRepo.contarComentarios(item.getId()).observe(owner,
                    qtd -> {
                        int count = (qtd != null ? qtd : 0);
                        pHolder.tvMetricaComentarios.setText(String.format(Locale.getDefault(), "%d %s",
                                count, count == 1 ? "comentário" : "comentários"));
                    });

            if (usuarioIdLogado != 0) {
                socialRepo.isCurtido(item.getId(), usuarioIdLogado).observe(owner, qtd -> {
                    boolean curtiu = (qtd != null && qtd > 0);
                    pHolder.imgCurtir.setImageResource(curtiu ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border);
                    pHolder.tvLabelCurtir.setTextColor(context.getColor(curtiu ? com.google.android.material.R.color.design_default_color_error : com.google.android.material.R.color.design_default_color_primary));
                });
            }
        }

        pHolder.btnCurtir.setOnClickListener(v -> {
            if (usuarioIdLogado != 0) {
                socialRepo.alternarCurtida(item.getId(), usuarioIdLogado, null);
            }
        });

        pHolder.btnComentar.setOnClickListener(v -> abrirComentarios(context, item));

        // Ação de Compartilhamento NATIVO
        pHolder.btnCompartilhar.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            StringBuilder sb = new StringBuilder();
            sb.append(item.getNomeUsuario()).append(" publicou no Meu Catálogo:\n\n");
            sb.append(item.getTexto());
            if (item.getTituloFilme() != null && !item.getTituloFilme().isEmpty()) {
                sb.append("\n\n🎬 Filme/Série: ").append(item.getTituloFilme());
            }
            shareIntent.putExtra(Intent.EXTRA_TEXT, sb.toString());
            context.startActivity(Intent.createChooser(shareIntent, "Compartilhar publicação via"));
        });
    }

    private void abrirComentarios(Context context, Postagem item) {
        Intent intent = new Intent(context, ComentariosActivity.class);
        intent.putExtra(ComentariosActivity.EXTRA_POSTAGEM_ID, item.getId());
        intent.putExtra(ComentariosActivity.EXTRA_AUTOR, item.getNomeUsuario());
        intent.putExtra(ComentariosActivity.EXTRA_TEXTO, item.getTexto());
        context.startActivity(intent);
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class NativeAdViewHolder extends RecyclerView.ViewHolder {
        Button btnAdAcao;

        public NativeAdViewHolder(@NonNull View itemView) {
            super(itemView);
            btnAdAcao = itemView.findViewById(R.id.btnAdAcao);
        }
    }

    static class PostagemViewHolder extends RecyclerView.ViewHolder {
        ImageView imgAvatarUsuario;
        TextView tvNomeUsuario;
        TextView tvDataPostagem;
        ImageView btnOpcoesPostagem;
        MaterialCardView cardAvisoSpoiler;
        TextView tvTextoPostagem;
        ImageView imgFotoPostagem;
        View containerFilme;
        ImageView imgPosterFilme;
        TextView tvTituloFilme;
        TextView tvNotaPostagem;

        TextView tvMetricaCurtidas;
        TextView tvMetricaComentarios;

        View btnCurtir;
        ImageView imgCurtir;
        TextView tvLabelCurtir;

        View btnComentar;
        View btnCompartilhar;

        public PostagemViewHolder(@NonNull View itemView) {
            super(itemView);
            imgAvatarUsuario = itemView.findViewById(R.id.imgAvatarUsuario);
            tvNomeUsuario = itemView.findViewById(R.id.tvNomeUsuario);
            tvDataPostagem = itemView.findViewById(R.id.tvDataPostagem);
            btnOpcoesPostagem = itemView.findViewById(R.id.btnOpcoesPostagem);
            cardAvisoSpoiler = itemView.findViewById(R.id.cardAvisoSpoiler);
            tvTextoPostagem = itemView.findViewById(R.id.tvTextoPostagem);
            imgFotoPostagem = itemView.findViewById(R.id.imgFotoPostagem);
            containerFilme = itemView.findViewById(R.id.containerFilme);
            imgPosterFilme = itemView.findViewById(R.id.imgPosterFilme);
            tvTituloFilme = itemView.findViewById(R.id.tvTituloFilme);
            tvNotaPostagem = itemView.findViewById(R.id.tvNotaPostagem);

            tvMetricaCurtidas = itemView.findViewById(R.id.tvMetricaCurtidas);
            tvMetricaComentarios = itemView.findViewById(R.id.tvMetricaComentarios);

            btnCurtir = itemView.findViewById(R.id.btnCurtir);
            imgCurtir = itemView.findViewById(R.id.imgCurtir);
            tvLabelCurtir = itemView.findViewById(R.id.tvLabelCurtir);

            btnComentar = itemView.findViewById(R.id.btnComentar);
            btnCompartilhar = itemView.findViewById(R.id.btnCompartilhar);
        }
    }
}
