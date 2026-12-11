package com.projeto.catalogo.ui;

import android.content.Context;
import android.content.Intent;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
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

/** Adapter para exibir postagens e resenhas no Feed Social estilo Facebook com suporte a Spoilers. */
public class PostagemAdapter extends RecyclerView.Adapter<PostagemAdapter.PostagemViewHolder> {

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

    @NonNull
    @Override
    public PostagemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_postagem, parent, false);
        return new PostagemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PostagemViewHolder holder, int position) {
        Postagem item = lista.get(position);
        Context context = holder.itemView.getContext();
        SocialRepository socialRepo = SocialRepository.getInstance(context);

        String idStr = Sessao.getUserId(context);
        long usuarioIdLogado = idStr.isEmpty() ? 0 : Long.parseLong(idStr);

        holder.tvNomeUsuario.setText(item.getNomeUsuario());

        // Foto do Avatar
        if (item.getAvatarUsuario() != null && !item.getAvatarUsuario().isEmpty()) {
            Glide.with(context).load(item.getAvatarUsuario()).circleCrop().into(holder.imgAvatarUsuario);
        } else {
            holder.imgAvatarUsuario.setImageResource(R.drawable.ic_person);
        }

        CharSequence dataFormatada = DateUtils.getRelativeTimeSpanString(
                item.getDataCriacao(),
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS);
        holder.tvDataPostagem.setText(dataFormatada);

        holder.tvTextoPostagem.setText(item.getTexto());

        if (usuarioClickListener != null) {
            View.OnClickListener clickListener = v -> usuarioClickListener.onUsuarioClick(item.getUsuarioId());
            holder.tvNomeUsuario.setOnClickListener(clickListener);
            holder.imgAvatarUsuario.setOnClickListener(clickListener);
        }

        // Suporte a Tarja de Aviso de Spoiler
        if (item.isTemSpoiler()) {
            holder.cardAvisoSpoiler.setVisibility(View.VISIBLE);
            holder.tvTextoPostagem.setVisibility(View.GONE);
            holder.imgFotoPostagem.setVisibility(View.GONE);

            holder.cardAvisoSpoiler.setOnClickListener(v -> {
                holder.cardAvisoSpoiler.setVisibility(View.GONE);
                holder.tvTextoPostagem.setVisibility(View.VISIBLE);
                if (item.getImagemPostagemUrl() != null && !item.getImagemPostagemUrl().isEmpty()) {
                    holder.imgFotoPostagem.setVisibility(View.VISIBLE);
                    Glide.with(context).load(item.getImagemPostagemUrl()).into(holder.imgFotoPostagem);
                }
            });
        } else {
            holder.cardAvisoSpoiler.setVisibility(View.GONE);
            holder.tvTextoPostagem.setVisibility(View.VISIBLE);
            if (item.getImagemPostagemUrl() != null && !item.getImagemPostagemUrl().isEmpty()) {
                holder.imgFotoPostagem.setVisibility(View.VISIBLE);
                Glide.with(context).load(item.getImagemPostagemUrl()).into(holder.imgFotoPostagem);
            } else {
                holder.imgFotoPostagem.setVisibility(View.GONE);
            }
        }

        // Opção de excluir se a postagem for do usuário logado
        if (usuarioIdLogado != 0 && usuarioIdLogado == item.getUsuarioId()) {
            holder.btnOpcoesPostagem.setVisibility(View.VISIBLE);
            holder.btnOpcoesPostagem.setOnClickListener(v -> {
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
            holder.btnOpcoesPostagem.setVisibility(View.GONE);
        }

        // Exibir card de filme/série se houver
        if (item.getTituloFilme() != null && !item.getTituloFilme().isEmpty()) {
            holder.containerFilme.setVisibility(View.VISIBLE);
            holder.tvTituloFilme.setText(item.getTituloFilme());
            if (item.getNota() > 0) {
                holder.tvNotaPostagem.setText(String.format(Locale.getDefault(), "Nota: ★ %.1f", item.getNota()));
                holder.tvNotaPostagem.setVisibility(View.VISIBLE);
            } else {
                holder.tvNotaPostagem.setVisibility(View.GONE);
            }
            if (item.getPosterUrl() != null && !item.getPosterUrl().isEmpty()) {
                Glide.with(context).load(item.getPosterUrl()).into(holder.imgPosterFilme);
            } else {
                holder.imgPosterFilme.setImageResource(R.drawable.ic_bookmark);
            }
        } else {
            holder.containerFilme.setVisibility(View.GONE);
        }

        // Configuração da Barra de Métricas estilo Facebook com LiveData
        if (context instanceof LifecycleOwner) {
            LifecycleOwner owner = (LifecycleOwner) context;

            socialRepo.contarCurtidas(item.getId()).observe(owner,
                    qtd -> {
                        int count = (qtd != null ? qtd : 0);
                        holder.tvMetricaCurtidas.setText(String.format(Locale.getDefault(), "❤️ %d %s",
                                count, count == 1 ? "curtida" : "curtidas"));
                    });

            socialRepo.contarComentarios(item.getId()).observe(owner,
                    qtd -> {
                        int count = (qtd != null ? qtd : 0);
                        holder.tvMetricaComentarios.setText(String.format(Locale.getDefault(), "%d %s",
                                count, count == 1 ? "comentário" : "comentários"));
                    });

            if (usuarioIdLogado != 0) {
                socialRepo.isCurtido(item.getId(), usuarioIdLogado).observe(owner, qtd -> {
                    boolean curtiu = (qtd != null && qtd > 0);
                    holder.imgCurtir.setImageResource(curtiu ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border);
                    holder.tvLabelCurtir.setTextColor(context.getColor(curtiu ? com.google.android.material.R.color.design_default_color_error : com.google.android.material.R.color.design_default_color_primary));
                });
            }
        }

        holder.btnCurtir.setOnClickListener(v -> {
            if (usuarioIdLogado != 0) {
                socialRepo.alternarCurtida(item.getId(), usuarioIdLogado, null);
            }
        });

        holder.btnComentar.setOnClickListener(v -> abrirComentarios(context, item));

        // Ação de Compartilhamento NATIVO
        holder.btnCompartilhar.setOnClickListener(v -> {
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
