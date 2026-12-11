package com.projeto.catalogo.ui;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.projeto.catalogo.R;
import com.projeto.catalogo.model.ItemSalvo;

import java.util.List;
import java.util.Locale;

/** Dialog comemorativo que exibe o resultado do sorteio da Roleta com opção de Girar Novamente. */
public class RoletaResultadoDialog {

    public static void exibir(Context context, List<ItemSalvo> listaSorteada, Runnable onGirarNovamente) {
        if (listaSorteada == null || listaSorteada.isEmpty()) return;

        ItemSalvo sorteado = listaSorteada.get(0);

        View view = LayoutInflater.from(context).inflate(R.layout.dialog_roleta_resultado, null);

        ImageView imgPoster = view.findViewById(R.id.imgPosterSorteado);
        TextView tvTitulo = view.findViewById(R.id.tvTituloSorteado);
        TextView tvInfo = view.findViewById(R.id.tvInfoSorteado);
        TextView tvBadge = view.findViewById(R.id.tvBadgeSorteado);
        Button btnAssistirAgora = view.findViewById(R.id.btnAssistirAgora);
        Button btnGirarNovamente = view.findViewById(R.id.btnGirarNovamente);

        tvTitulo.setText(sorteado.getTitulo());
        String ano = sorteado.getAno() == null || sorteado.getAno().isEmpty() ? "" : " • " + sorteado.getAno();
        tvInfo.setText(sorteado.getTipoRotulo() + ano);

        if (sorteado.getNotaTmdb() <= 0.0) {
            tvBadge.setText("⏳ Em breve");
        } else {
            tvBadge.setText(String.format(Locale.getDefault(), "★ %.1f TMDB", sorteado.getNotaTmdb()));
        }

        if (sorteado.getPosterUrl() != null && !sorteado.getPosterUrl().isEmpty()) {
            Glide.with(context).load(sorteado.getPosterUrl()).into(imgPoster);
        }

        Dialog dialog = new MaterialAlertDialogBuilder(context)
                .setView(view)
                .create();

        btnAssistirAgora.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(context, DetalhesActivity.class);
            intent.putExtra(DetalhesActivity.EXTRA_ITEM, sorteado);
            context.startActivity(intent);
        });

        btnGirarNovamente.setOnClickListener(v -> {
            dialog.dismiss();
            if (listaSorteada.size() > 1) {
                listaSorteada.remove(0);
                exibir(context, listaSorteada, onGirarNovamente);
            } else if (onGirarNovamente != null) {
                onGirarNovamente.run();
            }
        });

        dialog.show();
    }
}
