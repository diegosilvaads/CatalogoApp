package com.projeto.catalogo.ui;

import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.projeto.catalogo.R;
import com.projeto.catalogo.model.ComentarioPostagem;

import java.util.ArrayList;
import java.util.List;

/** Adapter para renderizar os comentários de uma publicação. */
public class ComentarioAdapter extends RecyclerView.Adapter<ComentarioAdapter.ComentarioViewHolder> {

    private List<ComentarioPostagem> lista = new ArrayList<>();

    public void setComentarios(List<ComentarioPostagem> comentarios) {
        this.lista = comentarios != null ? comentarios : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ComentarioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_comentario, parent, false);
        return new ComentarioViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ComentarioViewHolder holder, int position) {
        ComentarioPostagem c = lista.get(position);
        holder.tvNomeUsuario.setText(c.getNomeUsuario());
        holder.tvTextoComentario.setText(c.getTexto());

        CharSequence dataFormatada = DateUtils.getRelativeTimeSpanString(
                c.getDataCriacao(),
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS);
        holder.tvDataComentario.setText(dataFormatada);
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class ComentarioViewHolder extends RecyclerView.ViewHolder {
        TextView tvNomeUsuario;
        TextView tvDataComentario;
        TextView tvTextoComentario;

        public ComentarioViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNomeUsuario = itemView.findViewById(R.id.tvNomeUsuario);
            tvDataComentario = itemView.findViewById(R.id.tvDataComentario);
            tvTextoComentario = itemView.findViewById(R.id.tvTextoComentario);
        }
    }
}
