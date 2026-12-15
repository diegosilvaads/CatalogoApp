package com.projeto.catalogo.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.projeto.catalogo.R;
import com.projeto.catalogo.billing.BillingManager;

/** BottomSheet para assinar o plano Meu Catálogo Pro. */
public class PlanosProBottomSheet extends BottomSheetDialogFragment {

    private Runnable onProAtivado;

    public static PlanosProBottomSheet newInstance(Runnable onProAtivado) {
        PlanosProBottomSheet sheet = new PlanosProBottomSheet();
        sheet.onProAtivado = onProAtivado;
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_planos_pro, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Button btnAssinarPro = view.findViewById(R.id.btnAssinarPro);
        btnAssinarPro.setOnClickListener(v -> {
            BillingManager.getInstance(requireContext()).iniciarAssinaturaPro(requireActivity(), new BillingManager.CallbackAssinatura() {
                @Override
                public void onSucesso() {
                    dismiss();
                    Toast.makeText(requireContext(), "🎉 Parabéns! Você agora é Meu Catálogo Pro!", Toast.LENGTH_LONG).show();
                    if (onProAtivado != null) {
                        onProAtivado.run();
                    }
                }

                @Override
                public void onErro(String mensagem) {
                    Toast.makeText(requireContext(), mensagem, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}
