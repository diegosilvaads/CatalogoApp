package com.projeto.catalogo.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.projeto.catalogo.R;
import com.projeto.catalogo.model.ItemSalvo;
import com.projeto.catalogo.model.StatusItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Adapter único usado na busca (resultados da API) e na lista salva (Room). */
public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {

    public interface OnItemClick {
        void onClick(ItemSalvo item);
    }

    private final List<ItemSalvo> itens = new ArrayList<>();
    private final OnItemClick listener;

    public ItemAdapter(OnItemClick listener) {
        this.listener = listener;
    }

    public void setItens(List<ItemSalvo> novos) {
        itens.clear();
        if (novos != null) itens.addAll(novos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_titulo, parent, false);
        return new ItemViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        holder.bind(itens.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imgPoster;
        private final TextView tvTitulo;
        private final TextView tvInfo;
        private final TextView tvNota;

        ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            imgPoster = itemView.findViewById(R.id.imgPoster);
            tvTitulo = itemView.findViewById(R.id.tvTitulo);
            tvInfo = itemView.findViewById(R.id.tvInfo);
            tvNota = itemView.findViewById(R.id.tvNota);
        }

        void bind(ItemSalvo item, OnItemClick listener) {
            tvTitulo.setText(item.getTitulo());
            String ano = item.getAno() == null || item.getAno().isEmpty() ? "" : " • " + item.getAno();
            tvInfo.setText(item.getTipoRotulo() + ano);

            if (item.getStatus() != null) {
                tvNota.setText(String.format(Locale.getDefault(), "★ %.1f/10 • %s",
                        item.getNotaPessoal(), StatusItem.rotulo(item.getStatus())));
            } else {
                if (item.getNotaTmdb() <= 0.0) {
                    tvNota.setText("⏳ Em breve");
                } else {
                    tvNota.setText(String.format(Locale.getDefault(), "★ %.1f TMDB", item.getNotaTmdb()));
                }
            }

            Glide.with(imgPoster).load(item.getPosterUrl()).centerCrop().into(imgPoster);
            itemView.setOnClickListener(v -> listener.onClick(item));
        }
    }
}
