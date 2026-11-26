package com.projeto.catalogo.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.projeto.catalogo.R;
import com.projeto.catalogo.util.Sessao;

/** Tela principal: alterna entre Busca e Minha lista pela barra inferior. */
public class MainActivity extends AppCompatActivity {

    private static final String TAG_BUSCA = "busca";
    private static final String TAG_LISTA = "lista";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.inflateMenu(R.menu.menu_main);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_sair) {
                sair();
                return true;
            }
            return false;
        });

        FragmentManager fm = getSupportFragmentManager();
        if (savedInstanceState == null) {
            Fragment busca = new BuscaFragment();
            Fragment lista = new ListaFragment();
            fm.beginTransaction()
                    .add(R.id.container, busca, TAG_BUSCA)
                    .add(R.id.container, lista, TAG_LISTA)
                    .hide(lista)
                    .commit();
        }

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.setOnItemSelectedListener(item -> {
            Fragment busca = fm.findFragmentByTag(TAG_BUSCA);
            Fragment lista = fm.findFragmentByTag(TAG_LISTA);
            if (busca == null || lista == null) return false;
            boolean mostrarBusca = item.getItemId() == R.id.nav_busca;
            fm.beginTransaction()
                    .show(mostrarBusca ? busca : lista)
                    .hide(mostrarBusca ? lista : busca)
                    .commit();
            return true;
        });
    }

    private void sair() {
        Sessao.encerrarSessao(this);
        irParaLogin();
    }

    private void irParaLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
