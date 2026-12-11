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
import com.projeto.catalogo.data.remote.TmdbCast;

import java.util.ArrayList;
import java.util.List;

/** Adapter para o carrossel de elenco do filme/série. */
public class CastAdapter extends RecyclerView.Adapter<CastAdapter.CastViewHolder> {

    private List<TmdbCast> elenco = new ArrayList<>();

    public void setElenco(List<TmdbCast> lista) {
        this.elenco = lista != null ? lista : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CastViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cast, parent, false);
        return new CastViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CastViewHolder holder, int position) {
        TmdbCast ator = elenco.get(position);
        holder.tvNomeAtor.setText(ator.getName());
        holder.tvPersonagemAtor.setText(ator.getCharacter());

        if (ator.getProfileUrl() != null) {
            Glide.with(holder.itemView.getContext())
                    .load(ator.getProfileUrl())
                    .circleCrop()
                    .into(holder.imgFotoAtor);
        } else {
            holder.imgFotoAtor.setImageResource(R.drawable.ic_person);
        }
    }

    @Override
    public int getItemCount() {
        return elenco.size();
    }

    static class CastViewHolder extends RecyclerView.ViewHolder {
        ImageView imgFotoAtor;
        TextView tvNomeAtor;
        TextView tvPersonagemAtor;

        public CastViewHolder(@NonNull View itemView) {
            super(itemView);
            imgFotoAtor = itemView.findViewById(R.id.imgFotoAtor);
            tvNomeAtor = itemView.findViewById(R.id.tvNomeAtor);
            tvPersonagemAtor = itemView.findViewById(R.id.tvPersonagemAtor);
        }
    }
}
