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

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.ItemRepository;
import com.projeto.catalogo.model.ItemSalvo;
import com.projeto.catalogo.util.Sessao;

import java.util.List;

/** Tela de explorar/busca: abas dedicadas para Filmes, Séries e Jogos com filtros por Gênero e Vibe. */
public class BuscaFragment extends Fragment {

    private BuscaViewModel vm;
    private ItemRepository repo;
    private ItemAdapter adapter;

    private TabLayout tabLayoutMidias;
    private ChipGroup chipGroupCategorias;
    private TextView tvSecao;
    private TextView tvAtribuicaoApi;

    private int abaAtiva = 0; // 0 = Filmes, 1 = Séries, 2 = Jogos

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_busca, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repo = ItemRepository.getInstance(requireContext());

        TextInputEditText campo = view.findViewById(R.id.campoBusca);
        tvSecao = view.findViewById(R.id.tvSecao);
        TextView tvVazio = view.findViewById(R.id.tvVazio);
        tvAtribuicaoApi = view.findViewById(R.id.tvAtribuicaoApi);
        ProgressBar progress = view.findViewById(R.id.progress);
        RecyclerView recycler = view.findViewById(R.id.recycler);

        View cardMatchAmigos = view.findViewById(R.id.cardMatchAmigos);
        View cardCinemasMapa = view.findViewById(R.id.cardCinemasMapa);
        View containerRecomendados = view.findViewById(R.id.containerRecomendados);
        RecyclerView recyclerRecomendados = view.findViewById(R.id.recyclerRecomendados);

        tabLayoutMidias = view.findViewById(R.id.tabLayoutMidias);
        chipGroupCategorias = view.findViewById(R.id.chipGroupCategorias);
        ChipGroup chipGroupVibes = view.findViewById(R.id.chipGroupVibesExplorar);

        if (cardMatchAmigos != null) {
            cardMatchAmigos.setOnClickListener(v -> startActivity(new Intent(requireContext(), MatchLobbyActivity.class)));
        }

        if (cardCinemasMapa != null) {
            cardCinemasMapa.setOnClickListener(v -> startActivity(new Intent(requireContext(), CinemaMapActivity.class)));
        }

        adapter = new ItemAdapter(this::abrirDetalhes);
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

        // Configurar Abas Dedicadas (Filmes, Séries, Jogos)
        tabLayoutMidias.addTab(tabLayoutMidias.newTab().setText("🎬 Filmes"));
        tabLayoutMidias.addTab(tabLayoutMidias.newTab().setText("📺 Séries"));
        tabLayoutMidias.addTab(tabLayoutMidias.newTab().setText("🎮 Jogos"));

        tabLayoutMidias.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                abaAtiva = tab.getPosition();
                atualizarChipsGenero();
                carregarConteudoAba();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        atualizarChipsGenero();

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
                String termo = campo.getText() == null ? "" : campo.getText().toString();
                if (abaAtiva == 2) {
                    repo.buscarJogos(termo, new ItemRepository.Resultado<List<ItemSalvo>>() {
                        @Override
                        public void onSucesso(List<ItemSalvo> dado) {
                            adapter.setItens(dado);
                            tvSecao.setText("Resultados de jogos para: " + termo);
                        }

                        @Override
                        public void onErro(String mensagem) {
                            Toast.makeText(requireContext(), mensagem, Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    vm.buscar(termo);
                }
                InputMethodManager imm = (InputMethodManager)
                        requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(campo.getWindowToken(), 0);
                return true;
            }
            return false;
        });
    }

    private void atualizarChipsGenero() {
        if (chipGroupCategorias == null) return;
        chipGroupCategorias.removeAllViews();

        addChipGenero("Todos", "ALL", true);

        if (abaAtiva == 0) { // Filmes
            addChipGenero("Ação", "28", false);
            addChipGenero("Comédia", "35", false);
            addChipGenero("Drama", "18", false);
            addChipGenero("Ficção Científica", "878", false);
            addChipGenero("Terror", "27", false);
            addChipGenero("Aventura", "12", false);
            addChipGenero("Animação", "16", false);
            tvAtribuicaoApi.setText(R.string.atribuicao_tmdb);
        } else if (abaAtiva == 1) { // Séries
            addChipGenero("Drama", "18", false);
            addChipGenero("Comédia", "35", false);
            addChipGenero("Sci-Fi & Fantasy", "10765", false);
            addChipGenero("Ação & Aventura", "10759", false);
            addChipGenero("Mistério", "9648", false);
            addChipGenero("Animação", "16", false);
            tvAtribuicaoApi.setText(R.string.atribuicao_tmdb);
        } else { // Jogos
            addChipGenero("Action", "action", false);
            addChipGenero("RPG", "role-playing-games-rpg", false);
            addChipGenero("Adventure", "adventure", false);
            addChipGenero("Shooter", "shooter", false);
            addChipGenero("Indie", "indie", false);
            addChipGenero("Strategy", "strategy", false);
            addChipGenero("Sports", "sports", false);
            tvAtribuicaoApi.setText("Dados fornecidos pela RAWG Video Games Database");
        }
    }

    private void addChipGenero(String label, String idOrSlug, boolean checked) {
        Chip chip = new Chip(requireContext(), null, com.google.android.material.R.style.Widget_Material3_Chip_Filter);
        chip.setText(label);
        chip.setCheckable(true);
        chip.setChecked(checked);

        chip.setOnClickListener(v -> {
            if ("ALL".equals(idOrSlug)) {
                carregarConteudoAba();
            } else if (abaAtiva == 0) { // Filmes por Gênero
                repo.buscarFilmesPorGenero(idOrSlug, new ItemRepository.Resultado<List<ItemSalvo>>() {
                    @Override
                    public void onSucesso(List<ItemSalvo> dado) {
                        adapter.setItens(dado);
                        tvSecao.setText("🎬 Filmes de " + label);
                    }

                    @Override
                    public void onErro(String mensagem) {
                        Toast.makeText(requireContext(), mensagem, Toast.LENGTH_SHORT).show();
                    }
                });
            } else if (abaAtiva == 1) { // Séries por Gênero
                repo.buscarSeriesPorGenero(idOrSlug, new ItemRepository.Resultado<List<ItemSalvo>>() {
                    @Override
                    public void onSucesso(List<ItemSalvo> dado) {
                        adapter.setItens(dado);
                        tvSecao.setText("📺 Séries de " + label);
                    }

                    @Override
                    public void onErro(String mensagem) {
                        Toast.makeText(requireContext(), mensagem, Toast.LENGTH_SHORT).show();
                    }
                });
            } else { // Jogos por Gênero
                repo.buscarJogosPorGenero(idOrSlug, new ItemRepository.Resultado<List<ItemSalvo>>() {
                    @Override
                    public void onSucesso(List<ItemSalvo> dado) {
                        adapter.setItens(dado);
                        tvSecao.setText("🎮 Jogos de " + label);
                    }

                    @Override
                    public void onErro(String mensagem) {
                        Toast.makeText(requireContext(), mensagem, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        chipGroupCategorias.addView(chip);
    }

    private void carregarConteudoAba() {
        if (abaAtiva == 0) { // Filmes
            vm.carregarEmAlta();
        } else if (abaAtiva == 1) { // Séries
            vm.buscar("série");
            tvSecao.setText("📺 Séries em Destaque");
        } else { // Jogos
            repo.jogosEmAlta(new ItemRepository.Resultado<List<ItemSalvo>>() {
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
        }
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
