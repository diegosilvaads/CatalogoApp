package com.projeto.catalogo.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.projeto.catalogo.model.Usuario;

/** Gerenciamento da sessão do usuário autenticado via SharedPreferences. */
public final class Sessao {

    private static final String PREF_NAME = "sessao_pref";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_NOME = "user_nome";
    private static final String KEY_IS_PRO = "is_pro";

    private Sessao() {
    }

    private static SharedPreferences getPrefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static void salvarSessao(Context context, Usuario usuario) {
        if (context == null || usuario == null) return;
        getPrefs(context).edit()
                .putString(KEY_USER_ID, String.valueOf(usuario.getId()))
                .putString(KEY_USER_EMAIL, usuario.getEmail())
                .putString(KEY_USER_NOME, usuario.getNome())
                .apply();
    }

    public static void encerrarSessao(Context context) {
        if (context == null) return;
        getPrefs(context).edit().clear().apply();
    }

    public static boolean isLogado(Context context) {
        if (context == null) return false;
        return getPrefs(context).contains(KEY_USER_ID);
    }

    public static String getUserId(Context context) {
        if (context == null) return "";
        return getPrefs(context).getString(KEY_USER_ID, "");
    }

    public static String getUserEmail(Context context) {
        if (context == null) return "";
        return getPrefs(context).getString(KEY_USER_EMAIL, "");
    }

    public static String getUserNome(Context context) {
        if (context == null) return "";
        return getPrefs(context).getString(KEY_USER_NOME, "");
    }

    public static boolean isProUser(Context context) {
        if (context == null) return false;
        return getPrefs(context).getBoolean(KEY_IS_PRO, false);
    }

    public static void setProUser(Context context, boolean pro) {
        if (context == null) return;
        getPrefs(context).edit().putBoolean(KEY_IS_PRO, pro).apply();
    }
}
