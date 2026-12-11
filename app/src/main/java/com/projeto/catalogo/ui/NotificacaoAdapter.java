package com.projeto.catalogo.ui;

import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.projeto.catalogo.R;
import com.projeto.catalogo.model.Notificacao;

import java.util.ArrayList;
import java.util.List;

/** Adapter para exibir notificações sociais na Central de Notificações. */
public class NotificacaoAdapter extends RecyclerView.Adapter<NotificacaoAdapter.NotificacaoViewHolder> {

    public interface OnNotificacaoClickListener {
        void onNotificacaoClick(Notificacao notificacao);
    }

    private List<Notificacao> lista = new ArrayList<>();
    private final OnNotificacaoClickListener listener;

    public NotificacaoAdapter(OnNotificacaoClickListener listener) {
        this.listener = listener;
    }

    public void setNotificacoes(List<Notificacao> notificacoes) {
        this.lista = notificacoes != null ? notificacoes : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NotificacaoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notificacao, parent, false);
        return new NotificacaoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificacaoViewHolder holder, int position) {
        Notificacao item = lista.get(position);

        holder.tvMensagemNotificacao.setText(item.getMensagem());

        CharSequence dataFormatada = DateUtils.getRelativeTimeSpanString(
                item.getDataCriacao(),
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS);
        holder.tvDataNotificacao.setText(dataFormatada);

        holder.indicatorUnread.setVisibility(item.isLida() ? View.GONE : View.VISIBLE);

        if ("curtida".equals(item.getTipo())) {
            holder.imgIconeNotificacao.setImageResource(R.drawable.ic_favorite_filled);
        } else if ("comentario".equals(item.getTipo())) {
            holder.imgIconeNotificacao.setImageResource(R.drawable.ic_comment);
        } else {
            holder.imgIconeNotificacao.setImageResource(R.drawable.ic_person);
        }

        if (listener != null) {
            holder.itemView.setOnClickListener(v -> listener.onNotificacaoClick(item));
        }
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class NotificacaoViewHolder extends RecyclerView.ViewHolder {
        ImageView imgIconeNotificacao;
        TextView tvMensagemNotificacao;
        TextView tvDataNotificacao;
        View indicatorUnread;

        public NotificacaoViewHolder(@NonNull View itemView) {
            super(itemView);
            imgIconeNotificacao = itemView.findViewById(R.id.imgIconeNotificacao);
            tvMensagemNotificacao = itemView.findViewById(R.id.tvMensagemNotificacao);
            tvDataNotificacao = itemView.findViewById(R.id.tvDataNotificacao);
            indicatorUnread = itemView.findViewById(R.id.indicatorUnread);
        }
    }
}
