package com.projeto.catalogo.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.SocialRepository;
import com.projeto.catalogo.model.Usuario;
import com.projeto.catalogo.util.Sessao;

import java.util.List;

/** Activity para listar os contatos/amigos para iniciar um CineChat privado. */
public class ConversasActivity extends AppCompatActivity {

    private SocialRepository socialRepo;
    private long usuarioIdLogado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_conversas);

        String idStr = Sessao.getUserId(this);
        if (idStr.isEmpty()) {
            finish();
            return;
        }
        usuarioIdLogado = Long.parseLong(idStr);

        socialRepo = SocialRepository.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        TextView tvVazio = findViewById(R.id.tvVazioConversas);
        RecyclerView recycler = findViewById(R.id.recyclerConversas);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        socialRepo.listarOutrosUsuarios(usuarioIdLogado).observe(this, lista -> {
            if (lista != null && !lista.isEmpty()) {
                tvVazio.setVisibility(View.GONE);
                recycler.setAdapter(new UsuarioAdapter(lista, u -> {
                    Intent intent = new Intent(ConversasActivity.this, ChatPrivadoActivity.class);
                    intent.putExtra("EXTRA_AMIGO_ID", u.getId());
                    intent.putExtra("EXTRA_AMIGO_NOME", u.getNome());
                    startActivity(intent);
                }));
            } else {
                tvVazio.setVisibility(View.VISIBLE);
            }
        });
    }

    private static class UsuarioAdapter extends RecyclerView.Adapter<UsuarioAdapter.VH> {
        interface OnClick { void onClick(Usuario u); }
        private final List<Usuario> lista;
        private final OnClick listener;

        UsuarioAdapter(List<Usuario> lista, OnClick listener) {
            this.lista = lista;
            this.listener = listener;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_1, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Usuario u = lista.get(position);
            holder.text.setText("💬 Chat com " + u.getNome());
            holder.text.setTextColor(holder.itemView.getContext().getColor(R.color.text_primary));
            holder.itemView.setOnClickListener(v -> listener.onClick(u));
        }

        @Override
        public int getItemCount() { return lista.size(); }

        static class VH extends RecyclerView.ViewHolder {
            TextView text;
            VH(View itemView) { super(itemView); text = itemView.findViewById(android.R.id.text1); }
        }
    }
}
