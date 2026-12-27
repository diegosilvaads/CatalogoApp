package com.projeto.catalogo.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.projeto.catalogo.R;
import com.projeto.catalogo.model.Cinema;

import java.util.Locale;

/** BottomSheet com informações detalhadas do cinema selecionado no Mapa. */
public class CinemaInfoBottomSheet extends BottomSheetDialogFragment {

    private Cinema cinema;

    public static CinemaInfoBottomSheet newInstance(Cinema cinema) {
        CinemaInfoBottomSheet sheet = new CinemaInfoBottomSheet();
        sheet.cinema = cinema;
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_cinema_info, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (cinema == null) {
            dismiss();
            return;
        }

        TextView tvNome = view.findViewById(R.id.tvNomeCinemaSheet);
        TextView tvNota = view.findViewById(R.id.tvNotaCinemaSheet);
        TextView tvStatus = view.findViewById(R.id.tvStatusCinemaSheet);
        TextView tvDistancia = view.findViewById(R.id.tvDistanciaCinemaSheet);
        TextView tvEndereco = view.findViewById(R.id.tvEnderecoCinemaSheet);

        Button btnTracarRota = view.findViewById(R.id.btnTracarRota);
        Button btnVerIngressos = view.findViewById(R.id.btnVerIngressos);
        Button btnLigarCinema = view.findViewById(R.id.btnLigarCinema);
        Button btnAssistiAqui = view.findViewById(R.id.btnAssistiAqui);

        tvNome.setText(cinema.getNome());
        tvNota.setText(String.format(Locale.getDefault(), "★ %.1f", cinema.getNota()));
        tvStatus.setText(cinema.isAbertoAgora() ? "🟢 Aberto agora" : "🔴 Fechado no momento");
        tvDistancia.setText(String.format(Locale.getDefault(), "• %.1f km de você", cinema.getDistanciaKm()));
        tvEndereco.setText(cinema.getEndereco());

        btnTracarRota.setOnClickListener(v -> {
            Uri gmmIntentUri = Uri.parse("google.navigation:q=" + cinema.getLatitude() + "," + cinema.getLongitude());
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");
            if (mapIntent.resolveActivity(requireContext().getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=" + cinema.getLatitude() + "," + cinema.getLongitude()));
                startActivity(webIntent);
            }
        });

        btnVerIngressos.setOnClickListener(v -> {
            if (cinema.getWebsite() != null && !cinema.getWebsite().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(cinema.getWebsite()));
                startActivity(intent);
            } else {
                Toast.makeText(requireContext(), "Site do cinema indisponível.", Toast.LENGTH_SHORT).show();
            }
        });

        btnLigarCinema.setOnClickListener(v -> {
            if (cinema.getTelefone() != null && !cinema.getTelefone().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + cinema.getTelefone()));
                startActivity(intent);
            } else {
                Toast.makeText(requireContext(), "Telefone não cadastrado.", Toast.LENGTH_SHORT).show();
            }
        });

        btnAssistiAqui.setOnClickListener(v -> {
            dismiss();
            Toast.makeText(requireContext(), "Cinema '" + cinema.getNome() + "' selecionado no Diário Afetivo!", Toast.LENGTH_SHORT).show();
        });
    }
}
