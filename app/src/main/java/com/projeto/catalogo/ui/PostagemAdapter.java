package com.projeto.catalogo.ui;

import android.content.Context;
import android.content.Intent;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.lifecycle.LifecycleOwner;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.SocialRepository;
import com.projeto.catalogo.model.Postagem;
import com.projeto.catalogo.util.Sessao;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Adapter para exibir postagens, mídias, curtidas e comentários no Feed Social. */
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

        // Exibir foto anexada se houver
        if (item.getImagemPostagemUrl() != null && !item.getImagemPostagemUrl().isEmpty()) {
            holder.imgFotoPostagem.setVisibility(View.VISIBLE);
            Glide.with(context).load(item.getImagemPostagemUrl()).into(holder.imgFotoPostagem);
        } else {
            holder.imgFotoPostagem.setVisibility(View.GONE);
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

        // Configuração de Curtidas e Comentários com LiveData
        if (context instanceof LifecycleOwner) {
            LifecycleOwner owner = (LifecycleOwner) context;

            socialRepo.contarCurtidas(item.getId()).observe(owner,
                    qtd -> holder.tvNumCurtidas.setText(String.valueOf(qtd != null ? qtd : 0)));

            socialRepo.contarComentarios(item.getId()).observe(owner,
                    qtd -> holder.tvNumComentarios.setText(String.valueOf(qtd != null ? qtd : 0)));

            if (usuarioIdLogado != 0) {
                socialRepo.isCurtido(item.getId(), usuarioIdLogado).observe(owner, qtd -> {
                    boolean curtiu = (qtd != null && qtd > 0);
                    holder.imgCurtir.setImageResource(curtiu ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border);
                });
            }
        }

        holder.btnCurtir.setOnClickListener(v -> {
            if (usuarioIdLogado != 0) {
                socialRepo.alternarCurtida(item.getId(), usuarioIdLogado, null);
            }
        });

        holder.btnComentar.setOnClickListener(v -> abrirComentarios(context, item));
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
        TextView tvTextoPostagem;
        ImageView imgFotoPostagem;
        View containerFilme;
        ImageView imgPosterFilme;
        TextView tvTituloFilme;
        TextView tvNotaPostagem;

        View btnCurtir;
        ImageView imgCurtir;
        TextView tvNumCurtidas;

        View btnComentar;
        TextView tvNumComentarios;

        public PostagemViewHolder(@NonNull View itemView) {
            super(itemView);
            imgAvatarUsuario = itemView.findViewById(R.id.imgAvatarUsuario);
            tvNomeUsuario = itemView.findViewById(R.id.tvNomeUsuario);
            tvDataPostagem = itemView.findViewById(R.id.tvDataPostagem);
            tvTextoPostagem = itemView.findViewById(R.id.tvTextoPostagem);
            imgFotoPostagem = itemView.findViewById(R.id.imgFotoPostagem);
            containerFilme = itemView.findViewById(R.id.containerFilme);
            imgPosterFilme = itemView.findViewById(R.id.imgPosterFilme);
            tvTituloFilme = itemView.findViewById(R.id.tvTituloFilme);
            tvNotaPostagem = itemView.findViewById(R.id.tvNotaPostagem);

            btnCurtir = itemView.findViewById(R.id.btnCurtir);
            imgCurtir = itemView.findViewById(R.id.imgCurtir);
            tvNumCurtidas = itemView.findViewById(R.id.tvNumCurtidas);

            btnComentar = itemView.findViewById(R.id.btnComentar);
            tvNumComentarios = itemView.findViewById(R.id.tvNumComentarios);
        }
    }
}
