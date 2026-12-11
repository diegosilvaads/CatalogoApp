package com.projeto.catalogo.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.projeto.catalogo.R;
import com.projeto.catalogo.util.Sessao;

/** Tela principal: alterna entre Busca, Minha Lista, Feed Social e Perfil pela barra inferior. */
public class MainActivity extends AppCompatActivity {

    private static final String TAG_BUSCA = "busca";
    private static final String TAG_LISTA = "lista";
    private static final String TAG_FEED = "feed";
    private static final String TAG_PERFIL = "perfil";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.inflateMenu(R.menu.menu_main);
        toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_notificacoes) {
                startActivity(new Intent(this, NotificacoesActivity.class));
                return true;
            } else if (id == R.id.action_sair) {
                sair();
                return true;
            }
            return false;
        });

        FragmentManager fm = getSupportFragmentManager();
        if (savedInstanceState == null) {
            Fragment busca = new BuscaFragment();
            Fragment lista = new ListaFragment();
            Fragment feed = new FeedFragment();
            Fragment perfil = new PerfilFragment();

            fm.beginTransaction()
                    .add(R.id.container, busca, TAG_BUSCA)
                    .add(R.id.container, lista, TAG_LISTA)
                    .add(R.id.container, feed, TAG_FEED)
                    .add(R.id.container, perfil, TAG_PERFIL)
                    .hide(lista)
                    .hide(feed)
                    .hide(perfil)
                    .commit();
        }

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.setOnItemSelectedListener(item -> {
            Fragment busca = fm.findFragmentByTag(TAG_BUSCA);
            Fragment lista = fm.findFragmentByTag(TAG_LISTA);
            Fragment feed = fm.findFragmentByTag(TAG_FEED);
            Fragment perfil = fm.findFragmentByTag(TAG_PERFIL);

            if (busca == null || lista == null || feed == null || perfil == null) return false;

            FragmentTransaction ft = fm.beginTransaction();
            ft.hide(busca).hide(lista).hide(feed).hide(perfil);

            int id = item.getItemId();
            if (id == R.id.nav_busca) {
                ft.show(busca);
            } else if (id == R.id.nav_lista) {
                ft.show(lista);
            } else if (id == R.id.nav_feed) {
                ft.show(feed);
            } else if (id == R.id.nav_perfil) {
                ft.show(perfil);
            }
            ft.commit();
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
