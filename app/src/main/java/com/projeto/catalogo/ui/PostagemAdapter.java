package com.projeto.catalogo.ui;

import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.projeto.catalogo.R;
import com.projeto.catalogo.model.Postagem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Adapter para exibir postagens e resenhas no Feed Social. */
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

        if (item.getTituloFilme() != null && !item.getTituloFilme().isEmpty()) {
            holder.containerFilme.setVisibility(View.VISIBLE);
            holder.tvTituloFilme.setText(item.getTituloFilme());
            if (item.getNota() > 0) {
                holder.tvNotaPostagem.setText(String.format(Locale.getDefault(), "Nota: ★ %.1f", item.getNota()));
                holder.tvNotaPostagem.setVisibility(View.VISIBLE);
            } else {
                holder.tvNotaPostagem.setVisibility(View.GONE);
            }
            Glide.with(holder.itemView.getContext())
                    .load(item.getPosterUrl())
                    .into(holder.imgPosterFilme);
        } else {
            holder.containerFilme.setVisibility(View.GONE);
        }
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
        View containerFilme;
        ImageView imgPosterFilme;
        TextView tvTituloFilme;
        TextView tvNotaPostagem;

        public PostagemViewHolder(@NonNull View itemView) {
            super(itemView);
            imgAvatarUsuario = itemView.findViewById(R.id.imgAvatarUsuario);
            tvNomeUsuario = itemView.findViewById(R.id.tvNomeUsuario);
            tvDataPostagem = itemView.findViewById(R.id.tvDataPostagem);
            tvTextoPostagem = itemView.findViewById(R.id.tvTextoPostagem);
            containerFilme = itemView.findViewById(R.id.containerFilme);
            imgPosterFilme = itemView.findViewById(R.id.imgPosterFilme);
            tvTituloFilme = itemView.findViewById(R.id.tvTituloFilme);
            tvNotaPostagem = itemView.findViewById(R.id.tvNotaPostagem);
        }
    }
}
