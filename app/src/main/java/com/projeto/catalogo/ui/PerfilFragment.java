package com.projeto.catalogo.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.ItemRepository;
import com.projeto.catalogo.data.SocialRepository;
import com.projeto.catalogo.model.StatusItem;
import com.projeto.catalogo.model.Usuario;
import com.projeto.catalogo.util.Sessao;

/** Fragmento do perfil do usuário logado. */
public class PerfilFragment extends Fragment {

    private SocialRepository socialRepo;
    private ItemRepository itemRepo;

    private TextView tvNome;
    private TextView tvEmail;
    private TextView tvBio;
    private MaterialButton btnEditarPerfil;

    private TextView tvNumAssistidos;
    private TextView tvNumFavoritos;
    private TextView tvNumSeguidores;
    private TextView tvNumSeguindo;

    private TextView tvVazioMinhasPostagens;
    private PostagemAdapter adapter;

    private Usuario usuarioAtual;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_perfil, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        socialRepo = SocialRepository.getInstance(requireContext());
        itemRepo = ItemRepository.getInstance(requireContext());

        tvNome = view.findViewById(R.id.tvNome);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvBio = view.findViewById(R.id.tvBio);
        btnEditarPerfil = view.findViewById(R.id.btnEditarPerfil);

        tvNumAssistidos = view.findViewById(R.id.tvNumAssistidos);
        tvNumFavoritos = view.findViewById(R.id.tvNumFavoritos);
        tvNumSeguidores = view.findViewById(R.id.tvNumSeguidores);
        tvNumSeguindo = view.findViewById(R.id.tvNumSeguindo);

        tvVazioMinhasPostagens = view.findViewById(R.id.tvVazioMinhasPostagens);
        RecyclerView recycler = view.findViewById(R.id.recyclerMinhasPostagens);

        adapter = new PostagemAdapter(null);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);

        btnEditarPerfil.setOnClickListener(v -> abrirDialogEditarPerfil());

        carregarDadosPerfil();
    }

    private void carregarDadosPerfil() {
        String userIdStr = Sessao.getUserId(requireContext());
        if (userIdStr.isEmpty()) return;
        long usuarioId = Long.parseLong(userIdStr);

        socialRepo.observarUsuario(usuarioId).observe(getViewLifecycleOwner(), u -> {
            if (u != null) {
                usuarioAtual = u;
                tvNome.setText(u.getNome());
                tvEmail.setText(u.getEmail());
                String bioText = u.getBio() == null || u.getBio().isEmpty()
                        ? "Sem biografia cadastrada." : u.getBio();
                tvBio.setText(bioText);
            }
        });

        socialRepo.contarSeguidores(usuarioId).observe(getViewLifecycleOwner(),
                qtd -> tvNumSeguidores.setText(String.valueOf(qtd != null ? qtd : 0)));

        socialRepo.contarSeguindo(usuarioId).observe(getViewLifecycleOwner(),
                qtd -> tvNumSeguindo.setText(String.valueOf(qtd != null ? qtd : 0)));

        itemRepo.listarPorStatus(userIdStr, StatusItem.ASSISTIDO).observe(getViewLifecycleOwner(),
                lista -> tvNumAssistidos.setText(String.valueOf(lista != null ? lista.size() : 0)));

        itemRepo.listarPorStatus(userIdStr, StatusItem.FAVORITO).observe(getViewLifecycleOwner(),
                lista -> tvNumFavoritos.setText(String.valueOf(lista != null ? lista.size() : 0)));

        socialRepo.listarPorUsuario(usuarioId).observe(getViewLifecycleOwner(), lista -> {
            adapter.setPostagens(lista);
            tvVazioMinhasPostagens.setVisibility(lista == null || lista.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void abrirDialogEditarPerfil() {
        if (usuarioAtual == null) return;

        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        container.setPadding(padding, padding, padding, padding);

        final EditText editNome = new EditText(requireContext());
        editNome.setHint(R.string.hint_nome);
        editNome.setText(usuarioAtual.getNome());
        container.addView(editNome);

        final EditText editBio = new EditText(requireContext());
        editBio.setHint(R.string.hint_bio);
        editBio.setText(usuarioAtual.getBio());
        container.addView(editBio);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.editar_perfil)
                .setView(container)
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.salvar, (dialog, which) -> {
                    String novoNome = editNome.getText().toString().trim();
                    String novaBio = editBio.getText().toString().trim();

                    if (!novoNome.isEmpty()) {
                        usuarioAtual.setNome(novoNome);
                        usuarioAtual.setBio(novaBio);
                        socialRepo.atualizarPerfil(usuarioAtual, () ->
                                Toast.makeText(requireContext(), R.string.sucesso_perfil_atualizado, Toast.LENGTH_SHORT).show());
                    }
                })
                .show();
    }
}
