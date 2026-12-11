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

/** Dialog comemorativo quando dois amigos dão match no mesmo filme. */
public class MatchCelebrationDialog {

    public static void exibir(Context context, ItemSalvo filmeVencedor, Runnable onContinuar) {
        if (filmeVencedor == null) return;

        View view = LayoutInflater.from(context).inflate(R.layout.dialog_match_celebration, null);

        ImageView imgPoster = view.findViewById(R.id.imgPosterMatch);
        TextView tvTitulo = view.findViewById(R.id.tvTituloMatch);
        Button btnAssistir = view.findViewById(R.id.btnAssistirMatch);
        Button btnContinuar = view.findViewById(R.id.btnContinuarMatch);

        tvTitulo.setText(filmeVencedor.getTitulo());

        if (filmeVencedor.getPosterUrl() != null && !filmeVencedor.getPosterUrl().isEmpty()) {
            Glide.with(context).load(filmeVencedor.getPosterUrl()).into(imgPoster);
        }

        Dialog dialog = new MaterialAlertDialogBuilder(context)
                .setView(view)
                .setCancelable(false)
                .create();

        btnAssistir.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(context, DetalhesActivity.class);
            intent.putExtra(DetalhesActivity.EXTRA_ITEM, filmeVencedor);
            context.startActivity(intent);
        });

        btnContinuar.setOnClickListener(v -> {
            dialog.dismiss();
            if (onContinuar != null) {
                onContinuar.run();
            }
        });

        dialog.show();
    }
}
