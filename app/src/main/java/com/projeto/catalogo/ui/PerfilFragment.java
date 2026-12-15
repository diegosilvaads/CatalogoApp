package com.projeto.catalogo.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.ItemRepository;
import com.projeto.catalogo.data.SocialRepository;
import com.projeto.catalogo.model.ItemSalvo;
import com.projeto.catalogo.model.StatusItem;
import com.projeto.catalogo.model.Usuario;
import com.projeto.catalogo.util.MidiaUtils;
import com.projeto.catalogo.util.Sessao;

/** Fragmento do perfil do usuário logado com foto de perfil, favoritos, estatísticas e Plano Pro. */
public class PerfilFragment extends Fragment {

    private SocialRepository socialRepo;
    private ItemRepository itemRepo;

    private ImageView imgAvatar;
    private TextView tvNome;
    private TextView tvEmail;
    private TextView tvBio;

    private TextView tvNumAssistidos;
    private TextView tvNumFavoritos;
    private TextView tvNumSeguidores;
    private TextView tvNumSeguindo;

    private TextView tvVazioFavoritosPerfil;
    private ItemAdapter adapterFavoritos;

    private TextView tvVazioMinhasPostagens;
    private PostagemAdapter adapterPostagens;

    private Usuario usuarioAtual;

    private final ActivityResultLauncher<String> launcherAvatarGaleria =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null && usuarioAtual != null) {
                    String caminhoFoto = MidiaUtils.salvarFotoLocal(requireContext(), uri);
                    if (caminhoFoto != null) {
                        usuarioAtual.setAvatarUrl(caminhoFoto);
                        socialRepo.atualizarPerfil(usuarioAtual, () ->
                                Toast.makeText(requireContext(), "Foto de perfil atualizada!", Toast.LENGTH_SHORT).show());
                    }
                }
            });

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

        imgAvatar = view.findViewById(R.id.imgAvatar);
        tvNome = view.findViewById(R.id.tvNome);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvBio = view.findViewById(R.id.tvBio);
        MaterialButton btnEditarPerfil = view.findViewById(R.id.btnEditarPerfil);
        View btnCompartilharPerfil = view.findViewById(R.id.btnCompartilharPerfil);

        View cardPlanosPro = view.findViewById(R.id.cardPlanosPro);
        TextView tvStatusPro = view.findViewById(R.id.tvStatusPro);
        TextView tvSubStatusPro = view.findViewById(R.id.tvSubStatusPro);
        TextView btnTagPro = view.findViewById(R.id.btnTagPro);

        tvNumAssistidos = view.findViewById(R.id.tvNumAssistidos);
        tvNumFavoritos = view.findViewById(R.id.tvNumFavoritos);
        tvNumSeguidores = view.findViewById(R.id.tvNumSeguidores);
        tvNumSeguindo = view.findViewById(R.id.tvNumSeguindo);

        // Configuração do Carrossel Horizontal de Favoritos
        tvVazioFavoritosPerfil = view.findViewById(R.id.tvVazioFavoritosPerfil);
        RecyclerView recyclerFavoritos = view.findViewById(R.id.recyclerFavoritosPerfil);
        adapterFavoritos = new ItemAdapter(this::abrirDetalhesItem);
        recyclerFavoritos.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        recyclerFavoritos.setAdapter(adapterFavoritos);

        // Configuração das Minhas Postagens
        tvVazioMinhasPostagens = view.findViewById(R.id.tvVazioMinhasPostagens);
        RecyclerView recyclerPostagens = view.findViewById(R.id.recyclerMinhasPostagens);
        adapterPostagens = new PostagemAdapter(null);
        recyclerPostagens.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerPostagens.setAdapter(adapterPostagens);

        btnEditarPerfil.setOnClickListener(v -> abrirDialogEditarPerfil());
        imgAvatar.setOnClickListener(v -> launcherAvatarGaleria.launch("image/*"));

        atualizarVisualPro(tvStatusPro, tvSubStatusPro, btnTagPro);

        if (cardPlanosPro != null) {
            cardPlanosPro.setOnClickListener(v -> {
                PlanosProBottomSheet.newInstance(() -> atualizarVisualPro(tvStatusPro, tvSubStatusPro, btnTagPro))
                        .show(getChildFragmentManager(), "planos_pro_sheet");
            });
        }

        if (btnCompartilharPerfil != null) {
            btnCompartilharPerfil.setOnClickListener(v -> {
                if (usuarioAtual == null) return;
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                String texto = "Confira meu perfil no Meu Catálogo!\nNome: " + usuarioAtual.getNome() + "\nBio: " + usuarioAtual.getBio();
                shareIntent.putExtra(Intent.EXTRA_TEXT, texto);
                startActivity(Intent.createChooser(shareIntent, "Compartilhar perfil via"));
            });
        }

        carregarDadosPerfil();
    }

    private void atualizarVisualPro(TextView tvStatus, TextView tvSub, TextView btnTag) {
        if (getContext() == null || tvStatus == null) return;
        boolean pro = Sessao.isProUser(requireContext());
        if (pro) {
            tvStatus.setText("👑 Você é Meu Catálogo Pro");
            tvSub.setText("Zero anúncios ativados • Estatísticas de cinéfilo liberadas");
            btnTag.setText("ATIVO ★");
        } else {
            tvStatus.setText("👑 Seja Meu Catálogo Pro");
            tvSub.setText("Zero anúncios, estatísticas avançadas e mais");
            btnTag.setText("R$ 4,90/mês");
        }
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
                        ? "Sem biografia cadastrada. Clique em editar perfil para adicionar!" : u.getBio();
                tvBio.setText(bioText);

                if (u.getAvatarUrl() != null && !u.getAvatarUrl().isEmpty()) {
                    Glide.with(requireContext()).load(u.getAvatarUrl()).circleCrop().into(imgAvatar);
                } else {
                    imgAvatar.setImageResource(R.drawable.ic_person);
                }
            }
        });

        socialRepo.contarSeguidores(usuarioId).observe(getViewLifecycleOwner(),
                qtd -> tvNumSeguidores.setText(String.valueOf(qtd != null ? qtd : 0)));

        socialRepo.contarSeguindo(usuarioId).observe(getViewLifecycleOwner(),
                qtd -> tvNumSeguindo.setText(String.valueOf(qtd != null ? qtd : 0)));

        itemRepo.listarPorStatus(userIdStr, StatusItem.ASSISTIDO).observe(getViewLifecycleOwner(),
                lista -> tvNumAssistidos.setText(String.valueOf(lista != null ? lista.size() : 0)));

        itemRepo.listarPorStatus(userIdStr, StatusItem.FAVORITO).observe(getViewLifecycleOwner(),
                lista -> {
                    tvNumFavoritos.setText(String.valueOf(lista != null ? lista.size() : 0));
                    adapterFavoritos.setItens(lista);
                    tvVazioFavoritosPerfil.setVisibility(lista == null || lista.isEmpty() ? View.VISIBLE : View.GONE);
                });

        socialRepo.listarPorUsuario(usuarioId).observe(getViewLifecycleOwner(), lista -> {
            adapterPostagens.setPostagens(lista);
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

        MaterialButton btnAlterarFoto = new MaterialButton(requireContext());
        btnAlterarFoto.setText("Alterar Foto de Perfil");
        btnAlterarFoto.setOnClickListener(v -> launcherAvatarGaleria.launch("image/*"));
        container.addView(btnAlterarFoto);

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

    private void abrirDetalhesItem(ItemSalvo item) {
        Intent intent = new Intent(requireContext(), DetalhesActivity.class);
        intent.putExtra(DetalhesActivity.EXTRA_ITEM, item);
        startActivity(intent);
    }
}
