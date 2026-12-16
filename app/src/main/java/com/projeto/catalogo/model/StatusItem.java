package com.projeto.catalogo.model;

/** Estados possíveis de um título na lista do usuário. */
public final class StatusItem {

    public static final String FAVORITO = "FAVORITO";
    public static final String QUERO_VER = "QUERO_VER";
    public static final String ASSISTIDO = "ASSISTIDO";

    private StatusItem() {
    }

    public static boolean valido(String status) {
        return FAVORITO.equals(status) || QUERO_VER.equals(status) || ASSISTIDO.equals(status);
    }

    public static String rotulo(String status) {
        return rotulo(status, null);
    }

    public static String rotulo(String status, String tipo) {
        if (FAVORITO.equals(status)) return "Favorito";
        if (ItemSalvo.TIPO_JOGO.equals(tipo)) {
            if (ASSISTIDO.equals(status)) return "Zerado";
            return "Quero jogar";
        }
        if (ASSISTIDO.equals(status)) return "Assistido";
        return "Quero ver";
    }
}
