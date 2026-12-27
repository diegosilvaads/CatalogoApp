package com.projeto.catalogo.data;

import com.projeto.catalogo.model.Cinema;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Repositório responsável por fornecer os cinemas próximos e calcular distâncias por GPS. */
public class CinemaRepository {

    private static volatile CinemaRepository instancia;

    public interface Resultado<T> {
        void onSucesso(T dado);

        void onErro(String mensagem);
    }

    private CinemaRepository() {
    }

    public static CinemaRepository getInstance() {
        if (instancia == null) {
            synchronized (CinemaRepository.class) {
                if (instancia == null) {
                    instancia = new CinemaRepository();
                }
            }
        }
        return instancia;
    }

    public void buscarCinemasProximos(double userLat, double userLng, Resultado<List<Cinema>> resultado) {
        List<Cinema> base = obterBaseCinemas();

        // Se a localização do usuário não for válida (0,0), usa o centro da Avenida Paulista como padrão
        if (userLat == 0 && userLng == 0) {
            userLat = -23.5615;
            userLng = -46.6559;
        }

        for (Cinema c : base) {
            double dist = calcularDistanciaKm(userLat, userLng, c.getLatitude(), c.getLongitude());
            c.setDistanciaKm(Math.round(dist * 10.0) / 10.0);
        }

        Collections.sort(base, (c1, c2) -> Double.compare(c1.getDistanciaKm(), c2.getDistanciaKm()));
        resultado.onSucesso(base);
    }

    private double calcularDistanciaKm(double lat1, double lon1, double lat2, double lon2) {
        double r = 6371; // Raio da Terra em km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return r * c;
    }

    private List<Cinema> obterBaseCinemas() {
        List<Cinema> lista = new ArrayList<>();

        Cinema c1 = new Cinema("c1", "Cinemark Eldorado", "Shopping Eldorado - Av. Rebouças, 3970, São Paulo", -23.5731, -46.6961, 4.8, true);
        c1.setTelefone("(11) 3031-1000");
        c1.setWebsite("https://www.cinemark.com.br");
        lista.add(c1);

        Cinema c2 = new Cinema("c2", "Kinoplex Itaim", "R. João Cachoeira, 899, São Paulo", -23.5852, -46.6775, 4.6, true);
        c2.setTelefone("(11) 3168-2020");
        c2.setWebsite("https://www.kinoplex.com.br");
        lista.add(c2);

        Cinema c3 = new Cinema("c3", "UCI Anália Franco", "Shopping Anália Franco - Regente Feijó, São Paulo", -23.5601, -46.5610, 4.7, true);
        c3.setTelefone("(11) 2672-7000");
        c3.setWebsite("https://www.ucicinemas.com.br");
        lista.add(c3);

        Cinema c4 = new Cinema("c4", "Cinesystem Morumbi", "Morumbi Town Shopping - Av. Giovanni Gronchi, São Paulo", -23.6300, -46.7320, 4.5, false);
        c4.setTelefone("(11) 3500-1200");
        c4.setWebsite("https://www.cinesystem.com.br");
        lista.add(c4);

        Cinema c5 = new Cinema("c5", "Cinemark Botafogo", "Botafogo Praia Shopping - Praia de Botafogo, Rio de Janeiro", -22.9511, -43.1812, 4.7, true);
        c5.setTelefone("(21) 2237-9000");
        c5.setWebsite("https://www.cinemark.com.br");
        lista.add(c5);

        Cinema c6 = new Cinema("c6", "UCI ParkShoppingBarigüi", "R. Prof. Pedro Viriato Parigot de Souza, Curitiba", -25.4371, -49.3142, 4.9, true);
        c6.setTelefone("(41) 3317-6000");
        c6.setWebsite("https://www.ucicinemas.com.br");
        lista.add(c6);

        return lista;
    }
}
