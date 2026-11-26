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

/** Tela de cadastro de novo usuário local. */
public class CadastroActivity extends AppCompatActivity {

    private EditText editNome;
    private EditText editEmail;
    private EditText editSenha;
    private EditText editConfirmarSenha;
    private Button btnCadastrar;
    private Button btnVoltarLogin;
    private ProgressBar progress;

    private UsuarioDao usuarioDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro);

        usuarioDao = AppDatabase.getInstance(this).usuarioDao();

        editNome = findViewById(R.id.editNome);
        editEmail = findViewById(R.id.editEmail);
        editSenha = findViewById(R.id.editSenha);
        editConfirmarSenha = findViewById(R.id.editConfirmarSenha);
        btnCadastrar = findViewById(R.id.btnCadastrar);
        btnVoltarLogin = findViewById(R.id.btnVoltarLogin);
        progress = findViewById(R.id.progress);

        btnCadastrar.setOnClickListener(v -> cadastrar());
        btnVoltarLogin.setOnClickListener(v -> finish());
    }

    private void cadastrar() {
        String nome = editNome.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String senha = editSenha.getText().toString().trim();
        String confirmarSenha = editConfirmarSenha.getText().toString().trim();

        if (nome.isEmpty() || email.isEmpty() || senha.isEmpty() || confirmarSenha.isEmpty()) {
            Toast.makeText(this, getString(R.string.erro_campos_obrigatorios), Toast.LENGTH_SHORT).show();
            return;
        }

        if (!senha.equals(confirmarSenha)) {
            Toast.makeText(this, getString(R.string.erro_senhas_diferentes), Toast.LENGTH_SHORT).show();
            return;
        }

        mostrarCarregando(true);

        executor.execute(() -> {
            Usuario usuarioExistente = usuarioDao.buscarPorEmail(email);
            if (usuarioExistente != null) {
                runOnUiThread(() -> {
                    mostrarCarregando(false);
                    Toast.makeText(CadastroActivity.this, getString(R.string.erro_email_existente), Toast.LENGTH_LONG).show();
                });
                return;
            }

            Usuario novoUsuario = new Usuario(nome, email, senha);
            long id = usuarioDao.inserir(novoUsuario);
            novoUsuario.setId(id);

            runOnUiThread(() -> {
                mostrarCarregando(false);
                Toast.makeText(CadastroActivity.this, getString(R.string.sucesso_cadastro), Toast.LENGTH_SHORT).show();
                Sessao.salvarSessao(CadastroActivity.this, novoUsuario);
                abrirPrincipal();
            });
        });
    }

    private void mostrarCarregando(boolean carregando) {
        progress.setVisibility(carregando ? View.VISIBLE : View.GONE);
        btnCadastrar.setEnabled(!carregando);
        btnVoltarLogin.setEnabled(!carregando);
    }

    private void abrirPrincipal() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
