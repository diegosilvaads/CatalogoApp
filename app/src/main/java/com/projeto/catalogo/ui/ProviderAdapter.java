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
import com.projeto.catalogo.data.remote.TmdbProvider;

import java.util.ArrayList;
import java.util.List;

/** Adapter para os ícones das plataformas de streaming do "Onde Assistir (BR)". */
public class ProviderAdapter extends RecyclerView.Adapter<ProviderAdapter.ProviderViewHolder> {

    private List<TmdbProvider> provedores = new ArrayList<>();

    public void setProvedores(List<TmdbProvider> lista) {
        this.provedores = lista != null ? lista : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProviderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_provider, parent, false);
        return new ProviderViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ProviderViewHolder holder, int position) {
        TmdbProvider p = provedores.get(position);
        holder.tvNomeProvider.setText(p.getProviderName());

        if (p.getLogoUrl() != null) {
            Glide.with(holder.itemView.getContext())
                    .load(p.getLogoUrl())
                    .into(holder.imgLogoProvider);
        } else {
            holder.imgLogoProvider.setImageResource(R.drawable.ic_bookmark);
        }
    }

    @Override
    public int getItemCount() {
        return provedores.size();
    }

    static class ProviderViewHolder extends RecyclerView.ViewHolder {
        ImageView imgLogoProvider;
        TextView tvNomeProvider;

        public ProviderViewHolder(@NonNull View itemView) {
            super(itemView);
            imgLogoProvider = itemView.findViewById(R.id.imgLogoProvider);
            tvNomeProvider = itemView.findViewById(R.id.tvNomeProvider);
        }
    }
}
