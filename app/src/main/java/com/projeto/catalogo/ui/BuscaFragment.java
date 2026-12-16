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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.ItemRepository;
import com.projeto.catalogo.model.ItemSalvo;
import com.projeto.catalogo.util.Sessao;

import java.util.List;

/** Tela de busca: mostra recomendados personalizados, o que está em alta, jogos RAWG e busca por vibe. */
public class BuscaFragment extends Fragment {

    private BuscaViewModel vm;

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

        View cardMatchAmigos = view.findViewById(R.id.cardMatchAmigos);
        View containerRecomendados = view.findViewById(R.id.containerRecomendados);
        RecyclerView recyclerRecomendados = view.findViewById(R.id.recyclerRecomendados);
        ChipGroup chipGroupCategorias = view.findViewById(R.id.chipGroupCategorias);
        ChipGroup chipGroupVibes = view.findViewById(R.id.chipGroupVibesExplorar);

        if (cardMatchAmigos != null) {
            cardMatchAmigos.setOnClickListener(v -> startActivity(new Intent(requireContext(), MatchLobbyActivity.class)));
        }

        ItemAdapter adapter = new ItemAdapter(this::abrirDetalhes);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);

        ItemAdapter adapterRecomendados = new ItemAdapter(this::abrirDetalhes);
        recyclerRecomendados.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        recyclerRecomendados.setAdapter(adapterRecomendados);

        vm = new ViewModelProvider(this).get(BuscaViewModel.class);

        vm.getResultados().observe(getViewLifecycleOwner(), adapter::setItens);
        vm.getTituloSecao().observe(getViewLifecycleOwner(), tvSecao::setText);
        vm.getCarregando().observe(getViewLifecycleOwner(),
                c -> progress.setVisibility(c ? View.VISIBLE : View.GONE));
        vm.getMensagem().observe(getViewLifecycleOwner(), msg -> {
            tvVazio.setText(msg);
            tvVazio.setVisibility(msg == null ? View.GONE : View.VISIBLE);
        });

        vm.getRecomendados().observe(getViewLifecycleOwner(), lista -> {
            if (lista != null && !lista.isEmpty()) {
                containerRecomendados.setVisibility(View.VISIBLE);
                adapterRecomendados.setItens(lista);
            } else {
                containerRecomendados.setVisibility(View.GONE);
            }
        });

        if (chipGroupCategorias != null) {
            chipGroupCategorias.setOnCheckedStateChangeListener((group, checkedIds) -> {
                if (!checkedIds.isEmpty()) {
                    int checkedId = checkedIds.get(0);
                    if (checkedId == R.id.chipTudo) {
                        vm.carregarEmAlta();
                    } else if (checkedId == R.id.chipJogos) {
                        ItemRepository.getInstance(requireContext()).jogosEmAlta(new ItemRepository.Resultado<List<ItemSalvo>>() {
                            @Override
                            public void onSucesso(List<ItemSalvo> dado) {
                                adapter.setItens(dado);
                                tvSecao.setText("🎮 Jogos em Alta (RAWG API)");
                            }

                            @Override
                            public void onErro(String mensagem) {
                                Toast.makeText(requireContext(), mensagem, Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else if (checkedId == R.id.chipFilmes) {
                        vm.buscar("filmes");
                    } else if (checkedId == R.id.chipSeries) {
                        vm.buscar("séries");
                    } else if (checkedId == R.id.chipSciFi) {
                        vm.buscar("ficção científica");
                    } else if (checkedId == R.id.chipAcao) {
                        vm.buscar("ação");
                    } else if (checkedId == R.id.chipTerror) {
                        vm.buscar("terror");
                    } else if (checkedId == R.id.chipComedia) {
                        vm.buscar("comédia");
                    }
                }
            });
        }

        if (chipGroupVibes != null) {
            chipGroupVibes.setOnCheckedStateChangeListener((group, checkedIds) -> {
                if (!checkedIds.isEmpty()) {
                    int id = checkedIds.get(0);
                    if (id == R.id.chipVibeDesligar) {
                        vm.buscar("comédia leve");
                    } else if (id == R.id.chipVibeMindblow) {
                        vm.buscar("suspense reviravolta");
                    } else if (id == R.id.chipVibeCurto) {
                        vm.buscar("curta metragem");
                    } else if (id == R.id.chipVibeAcompanhado) {
                        vm.buscar("família aventura");
                    }
                }
            });
        }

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

    @Override
    public void onResume() {
        super.onResume();
        if (vm != null) {
            String userId = Sessao.getUserId(requireContext());
            vm.carregarRecomendados(userId);
        }
    }

    private void abrirDetalhes(ItemSalvo item) {
        Intent intent = new Intent(requireContext(), DetalhesActivity.class);
        intent.putExtra(DetalhesActivity.EXTRA_ITEM, item);
        startActivity(intent);
    }
}
