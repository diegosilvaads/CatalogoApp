package com.projeto.catalogo.ui;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.projeto.catalogo.R;
import com.projeto.catalogo.model.MensagemDireta;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Adapter para exibir a lista de mensagens no chat privado CineChat. */
public class MensagemDiretaAdapter extends RecyclerView.Adapter<MensagemDiretaAdapter.MensagemViewHolder> {

    private List<MensagemDireta> mensagens = new ArrayList<>();
    private final long usuarioLogadoId;

    public MensagemDiretaAdapter(long usuarioLogadoId) {
        this.usuarioLogadoId = usuarioLogadoId;
    }

    public void setMensagens(List<MensagemDireta> lista) {
        this.mensagens = lista != null ? lista : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MensagemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mensagem_direta, parent, false);
        return new MensagemViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MensagemViewHolder holder, int position) {
        MensagemDireta msg = mensagens.get(position);
        boolean souEu = (msg.getRemetenteId() == usuarioLogadoId);

        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) holder.containerMensagem.getLayoutParams();
        params.gravity = souEu ? Gravity.END : Gravity.START;
        holder.containerMensagem.setLayoutParams(params);

        holder.containerMensagem.setBackgroundTintList(
                holder.itemView.getContext().getColorStateList(
                        souEu ? R.color.accent_purple : R.color.bg_surface_elevated
                )
        );

        holder.tvTextoMensagem.setText(msg.getTexto());

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        holder.tvHoraMensagem.setText(sdf.format(new Date(msg.getDataEnvio())));

        if (msg.getTituloMedia() != null && !msg.getTituloMedia().isEmpty()) {
            holder.containerMediaMensagem.setVisibility(View.VISIBLE);
            holder.tvTituloMediaMensagem.setText("🎬 " + msg.getTituloMedia());

            if (msg.getPosterUrl() != null && !msg.getPosterUrl().isEmpty()) {
                Glide.with(holder.itemView.getContext()).load(msg.getPosterUrl()).into(holder.imgPosterMensagem);
            }
        } else {
            holder.containerMediaMensagem.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return mensagens.size();
    }

    static class MensagemViewHolder extends RecyclerView.ViewHolder {
        View containerMensagem;
        TextView tvTextoMensagem;
        View containerMediaMensagem;
        ImageView imgPosterMensagem;
        TextView tvTituloMediaMensagem;
        TextView tvHoraMensagem;

        public MensagemViewHolder(@NonNull View itemView) {
            super(itemView);
            containerMensagem = itemView.findViewById(R.id.containerMensagem);
            tvTextoMensagem = itemView.findViewById(R.id.tvTextoMensagem);
            containerMediaMensagem = itemView.findViewById(R.id.containerMediaMensagem);
            imgPosterMensagem = itemView.findViewById(R.id.imgPosterMensagem);
            tvTituloMediaMensagem = itemView.findViewById(R.id.tvTituloMediaMensagem);
            tvHoraMensagem = itemView.findViewById(R.id.tvHoraMensagem);
        }
    }
}
