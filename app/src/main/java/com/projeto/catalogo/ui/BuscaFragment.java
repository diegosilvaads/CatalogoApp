package com.projeto.catalogo.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;
import com.projeto.catalogo.R;
import com.projeto.catalogo.model.ItemSalvo;

/** Tela de busca: mostra o que está em alta e pesquisa filmes/séries na API do TMDB. */
public class BuscaFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_busca, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextInputEditText campo = view.findViewById(R.id.campoBusca);
        TextView tvSecao = view.findViewById(R.id.tvSecao);
        TextView tvVazio = view.findViewById(R.id.tvVazio);
        ProgressBar progress = view.findViewById(R.id.progress);
        RecyclerView recycler = view.findViewById(R.id.recycler);

        ItemAdapter adapter = new ItemAdapter(this::abrirDetalhes);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);

        BuscaViewModel vm = new ViewModelProvider(this).get(BuscaViewModel.class);
        vm.getResultados().observe(getViewLifecycleOwner(), adapter::setItens);
        vm.getTituloSecao().observe(getViewLifecycleOwner(), tvSecao::setText);
        vm.getCarregando().observe(getViewLifecycleOwner(),
                c -> progress.setVisibility(c ? View.VISIBLE : View.GONE));
        vm.getMensagem().observe(getViewLifecycleOwner(), msg -> {
            tvVazio.setText(msg);
            tvVazio.setVisibility(msg == null ? View.GONE : View.VISIBLE);
        });

        campo.setOnEditorActionListener((v, actionId, evento) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                vm.buscar(campo.getText() == null ? "" : campo.getText().toString());
                InputMethodManager imm = (InputMethodManager)
                        requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(campo.getWindowToken(), 0);
                return true;
            }
            return false;
        });
    }

    private void abrirDetalhes(ItemSalvo item) {
        Intent intent = new Intent(requireContext(), DetalhesActivity.class);
        intent.putExtra(DetalhesActivity.EXTRA_ITEM, item);
        startActivity(intent);
    }
}
