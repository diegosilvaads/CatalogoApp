package com.projeto.catalogo.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.projeto.catalogo.R;
import com.projeto.catalogo.data.local.AppDatabase;
import com.projeto.catalogo.data.local.UsuarioDao;
import com.projeto.catalogo.model.Usuario;
import com.projeto.catalogo.util.Sessao;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Autenticação local de usuário utilizando banco Room. */
public class LoginActivity extends AppCompatActivity {

    private EditText editEmail;
    private EditText editSenha;
    private Button btnLogin;
    private Button btnCadastrar;
    private ProgressBar progress;

    private UsuarioDao usuarioDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Regra: usuário já autenticado vai direto para a tela principal
        if (Sessao.isLogado(this)) {
            abrirPrincipal();
            return;
        }

        setContentView(R.layout.activity_login);

        usuarioDao = AppDatabase.getInstance(this).usuarioDao();

        editEmail = findViewById(R.id.editEmail);
        editSenha = findViewById(R.id.editSenha);
        btnLogin = findViewById(R.id.btnLogin);
        btnCadastrar = findViewById(R.id.btnCadastrar);
        progress = findViewById(R.id.progress);

        btnLogin.setOnClickListener(v -> autenticar());
        btnCadastrar.setOnClickListener(v -> abrirCadastro());
    }

    private void autenticar() {
        String email = editEmail.getText().toString().trim();
        String senha = editSenha.getText().toString().trim();

        if (email.isEmpty() || senha.isEmpty()) {
            Toast.makeText(this, getString(R.string.erro_campos_obrigatorios), Toast.LENGTH_SHORT).show();
            return;
        }

        mostrarCarregando(true);

        executor.execute(() -> {
            Usuario usuario = usuarioDao.login(email, senha);
            runOnUiThread(() -> {
                mostrarCarregando(false);
                if (usuario != null) {
                    Sessao.salvarSessao(LoginActivity.this, usuario);
                    abrirPrincipal();
                } else {
                    Toast.makeText(LoginActivity.this, getString(R.string.erro_login_invalido), Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private void abrirCadastro() {
        startActivity(new Intent(this, CadastroActivity.class));
    }

    private void mostrarCarregando(boolean carregando) {
        progress.setVisibility(carregando ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!carregando);
        btnCadastrar.setEnabled(!carregando);
    }

    private void abrirPrincipal() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
