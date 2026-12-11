package com.projeto.catalogo.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.ItemRepository;
import com.projeto.catalogo.model.ItemSalvo;
import com.projeto.catalogo.model.StatusItem;
import com.projeto.catalogo.util.Sessao;

import java.util.List;

/** "Minha lista": itens salvos no Room, separados por Favoritos / Quero ver / Assistidos. */
public class ListaFragment extends Fragment {

    private static final String[] STATUS = {
            StatusItem.FAVORITO, StatusItem.QUERO_VER, StatusItem.ASSISTIDO};

    private ItemRepository repositorio;
    private ItemAdapter adapter;
    private TextView tvVazio;
    private LiveData<List<ItemSalvo>> fonteAtual;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_lista, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repositorio = ItemRepository.getInstance(requireContext());

        TabLayout tabs = view.findViewById(R.id.tabs);
        tvVazio = view.findViewById(R.id.tvVazio);
        RecyclerView recycler = view.findViewById(R.id.recycler);
        View btnGirarRoleta = view.findViewById(R.id.btnGirarRoleta);

        adapter = new ItemAdapter(this::abrirDetalhes);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);

        if (btnGirarRoleta != null) {
            btnGirarRoleta.setOnClickListener(v -> abrirRoleta());
        }

        tabs.addTab(tabs.newTab().setText(R.string.tab_favoritos));
        tabs.addTab(tabs.newTab().setText(R.string.tab_quero_ver));
        tabs.addTab(tabs.newTab().setText(R.string.tab_assistidos));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                carregar(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        carregar(tabs.getSelectedTabPosition());
    }

    private void abrirRoleta() {
        String userId = Sessao.getUserId(requireContext());
        repositorio.listarPorStatus(userId, StatusItem.QUERO_VER).observe(getViewLifecycleOwner(), lista -> {
            if (lista == null || lista.isEmpty()) {
                Toast.makeText(requireContext(), "Sua lista 'Quero ver' está vazia. Salve alguns títulos para girar a roleta!", Toast.LENGTH_SHORT).show();
                return;
            }
            RoletaFiltroBottomSheet sheet = RoletaFiltroBottomSheet.newInstance(lista, listaFiltrada -> {
                RoletaResultadoDialog.exibir(requireContext(), listaFiltrada, this::abrirRoleta);
            });
            sheet.show(getChildFragmentManager(), "roleta_sheet");
        });
    }

    private void carregar(int posicao) {
        if (fonteAtual != null) {
            fonteAtual.removeObservers(getViewLifecycleOwner());
        }
        // Regra: cada usuário só enxerga os seus próprios itens
        fonteAtual = repositorio.listarPorStatus(Sessao.getUserId(requireContext()), STATUS[Math.max(posicao, 0)]);
        fonteAtual.observe(getViewLifecycleOwner(), lista -> {
            adapter.setItens(lista);
            tvVazio.setVisibility(lista == null || lista.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void abrirDetalhes(ItemSalvo item) {
        Intent intent = new Intent(requireContext(), DetalhesActivity.class);
        intent.putExtra(DetalhesActivity.EXTRA_ITEM, item);
        startActivity(intent);
    }
}
