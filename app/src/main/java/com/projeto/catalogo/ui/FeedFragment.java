package com.projeto.catalogo.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.SocialRepository;
import com.projeto.catalogo.util.Sessao;

/** Fragmento do Feed Social comunitário estilo Facebook. */
public class FeedFragment extends Fragment {

    private SocialRepository socialRepo;
    private PostagemAdapter adapter;
    private TextView tvVazioFeed;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_feed, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        socialRepo = SocialRepository.getInstance(requireContext());

        tvVazioFeed = view.findViewById(R.id.tvVazioFeed);
        RecyclerView recyclerFeed = view.findViewById(R.id.recyclerFeed);
        FloatingActionButton fabNovaPostagem = view.findViewById(R.id.fabNovaPostagem);
        View cardCriarPostagemTop = view.findViewById(R.id.cardCriarPostagemTop);
        TextView tvPrompt = view.findViewById(R.id.tvPromptCriarPostagem);

        String meuIdStr = Sessao.getUserId(requireContext());
        long meuId = meuIdStr.isEmpty() ? 0 : Long.parseLong(meuIdStr);
        String meuNome = Sessao.getUserNome(requireContext());

        if (tvPrompt != null && !meuNome.isEmpty()) {
            tvPrompt.setText("No que você está pensando, " + meuNome.split(" ")[0] + "?");
        }

        adapter = new PostagemAdapter(usuarioId -> {
            if (usuarioId != meuId) {
                Intent intent = new Intent(requireContext(), PerfilOutroUsuarioActivity.class);
                intent.putExtra(PerfilOutroUsuarioActivity.EXTRA_USUARIO_ID, usuarioId);
                startActivity(intent);
            }
        });

        recyclerFeed.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerFeed.setAdapter(adapter);

        View.OnClickListener abrirCriarPostagem = v ->
                startActivity(new Intent(requireContext(), CriarPostagemActivity.class));

        if (cardCriarPostagemTop != null) {
            cardCriarPostagemTop.setOnClickListener(abrirCriarPostagem);
        }
        fabNovaPostagem.setOnClickListener(abrirCriarPostagem);

        socialRepo.listarFeedGeral().observe(getViewLifecycleOwner(), lista -> {
            adapter.setPostagens(lista);
            tvVazioFeed.setVisibility(lista == null || lista.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}
