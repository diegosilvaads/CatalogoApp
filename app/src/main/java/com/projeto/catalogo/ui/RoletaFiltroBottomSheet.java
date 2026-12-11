package com.projeto.catalogo.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.chip.ChipGroup;
import com.projeto.catalogo.R;
import com.projeto.catalogo.model.ItemSalvo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** BottomSheet para filtrar e sortear um filme/série na Roleta da lista "Quero ver". */
public class RoletaFiltroBottomSheet extends BottomSheetDialogFragment {

    public interface OnSortearListener {
        void onSortear(List<ItemSalvo> listaFiltrada);
    }

    private List<ItemSalvo> listaOriginal = new ArrayList<>();
    private OnSortearListener listener;

    public static RoletaFiltroBottomSheet newInstance(List<ItemSalvo> lista, OnSortearListener listener) {
        RoletaFiltroBottomSheet sheet = new RoletaFiltroBottomSheet();
        sheet.listaOriginal = lista != null ? new ArrayList<>(lista) : new ArrayList<>();
        sheet.listener = listener;
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_roleta_filtro, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ChipGroup chipGroupTempo = view.findViewById(R.id.chipGroupTempo);
        ChipGroup chipGroupVibe = view.findViewById(R.id.chipGroupVibe);
        Button btnSortearAgora = view.findViewById(R.id.btnSortearAgora);

        btnSortearAgora.setOnClickListener(v -> {
            List<ItemSalvo> filtrada = aplicarFiltros(chipGroupTempo, chipGroupVibe);
            dismiss();
            if (listener != null) {
                listener.onSortear(filtrada);
            }
        });
    }

    private List<ItemSalvo> aplicarFiltros(ChipGroup groupTempo, ChipGroup groupVibe) {
        if (listaOriginal.isEmpty()) return new ArrayList<>();

        List<ItemSalvo> resultado = new ArrayList<>();
        int idTempo = groupTempo != null ? groupTempo.getCheckedChipId() : -1;
        int idVibe = groupVibe != null ? groupVibe.getCheckedChipId() : -1;

        for (ItemSalvo item : listaOriginal) {
            boolean passaTempo = true;
            boolean passaVibe = true;

            if (idTempo == R.id.chipTempoSerie) {
                passaTempo = ItemSalvo.TIPO_SERIE.equals(item.getTipo());
            }

            if (idVibe == R.id.chipVibeComedia) {
                passaVibe = item.getSinopse() != null && (item.getSinopse().toLowerCase().contains("comédia") || item.getSinopse().toLowerCase().contains("divertido"));
            } else if (idVibe == R.id.chipVibeAcao) {
                passaVibe = item.getSinopse() != null && (item.getSinopse().toLowerCase().contains("ação") || item.getSinopse().toLowerCase().contains("aventura"));
            } else if (idVibe == R.id.chipVibeTerror) {
                passaVibe = item.getSinopse() != null && (item.getSinopse().toLowerCase().contains("terror") || item.getSinopse().toLowerCase().contains("suspense"));
            } else if (idVibe == R.id.chipVibeSciFi) {
                passaVibe = item.getSinopse() != null && (item.getSinopse().toLowerCase().contains("ficção") || item.getSinopse().toLowerCase().contains("espacial"));
            }

            if (passaTempo && passaVibe) {
                resultado.add(item);
            }
        }

        if (resultado.isEmpty()) {
            resultado.addAll(listaOriginal);
        }

        Collections.shuffle(resultado);
        return resultado;
    }
}
