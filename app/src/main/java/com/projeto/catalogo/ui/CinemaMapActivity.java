package com.projeto.catalogo.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.chip.ChipGroup;
import com.projeto.catalogo.R;
import com.projeto.catalogo.data.CinemaRepository;
import com.projeto.catalogo.model.Cinema;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Activity do Mapa Interativo de Cinemas em Modo Escuro Cinematográfico. */
public class CinemaMapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap googleMap;
    private FusedLocationProviderClient locationClient;
    private CinemaRepository cinemaRepo;

    private EditText editBuscaCinema;
    private ChipGroup chipGroupFiltrosMapa;

    private double userLat = -23.5615;
    private double userLng = -46.6559;

    private List<Cinema> listaCinemasAtual = new ArrayList<>();
    private final Map<Marker, Cinema> marcadorCinemaMap = new HashMap<>();

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), permissions -> {
                Boolean fineGranted = permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarseGranted = permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);
                if (Boolean.TRUE.equals(fineGranted) || Boolean.TRUE.equals(coarseGranted)) {
                    obterLocalizacaoECarregarMapa();
                } else {
                    carregarCinemasNoMapa();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cinema_map);

        cinemaRepo = CinemaRepository.getInstance();
        locationClient = LocationServices.getFusedLocationProviderClient(this);

        findViewById(R.id.btnVoltarMapa).setOnClickListener(v -> finish());
        editBuscaCinema = findViewById(R.id.editBuscaCinema);
        chipGroupFiltrosMapa = findViewById(R.id.chipGroupFiltrosMapa);

        findViewById(R.id.fabMinhaLocalizacao).setOnClickListener(v -> {
            if (googleMap != null) {
                googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(userLat, userLng), 14f));
            }
        });

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        editBuscaCinema.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                filtrarCinemasPorNome(editBuscaCinema.getText().toString().trim());
                return true;
            }
            return false;
        });

        if (chipGroupFiltrosMapa != null) {
            chipGroupFiltrosMapa.setOnCheckedStateChangeListener((group, checkedIds) -> {
                if (!checkedIds.isEmpty()) {
                    int id = checkedIds.get(0);
                    if (id == R.id.chipMaisProximos) {
                        carregarCinemasNoMapa();
                    } else if (id == R.id.chipMelhorAvaliados) {
                        filtrarMelhorAvaliados();
                    } else if (id == R.id.chipAbertosAgora) {
                        filtrarAbertosAgora();
                    }
                }
            });
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        this.googleMap = map;

        try {
            boolean success = googleMap.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style_dark_purple));
            if (!success) {
                // Estilo padrão
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        googleMap.setOnMarkerClickListener(marker -> {
            Cinema cinema = marcadorCinemaMap.get(marker);
            if (cinema != null) {
                CinemaInfoBottomSheet.newInstance(cinema).show(getSupportFragmentManager(), "cinema_info_sheet");
                return true;
            }
            return false;
        });

        verificarPermissaoELocalizacao();
    }

    private void verificarPermissaoELocalizacao() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            obterLocalizacaoECarregarMapa();
        } else {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void obterLocalizacaoECarregarMapa() {
        try {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                if (googleMap != null) {
                    googleMap.setMyLocationEnabled(true);
                }
                locationClient.getLastLocation().addOnSuccessListener(this, location -> {
                    if (location != null) {
                        userLat = location.getLatitude();
                        userLng = location.getLongitude();
                        if (googleMap != null) {
                            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(userLat, userLng), 13f));
                        }
                    }
                    carregarCinemasNoMapa();
                });
            } else {
                carregarCinemasNoMapa();
            }
        } catch (Exception e) {
            carregarCinemasNoMapa();
        }
    }

    private void carregarCinemasNoMapa() {
        cinemaRepo.buscarCinemasProximos(userLat, userLng, new CinemaRepository.Resultado<List<Cinema>>() {
            @Override
            public void onSucesso(List<Cinema> lista) {
                listaCinemasAtual = lista;
                exibirMarcadoresNoMapa(lista);
            }

            @Override
            public void onErro(String mensagem) {
                Toast.makeText(CinemaMapActivity.this, mensagem, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void exibirMarcadoresNoMapa(List<Cinema> cinemas) {
        if (googleMap == null) return;
        googleMap.clear();
        marcadorCinemaMap.clear();

        for (Cinema c : cinemas) {
            LatLng pos = new LatLng(c.getLatitude(), c.getLongitude());
            MarkerOptions options = new MarkerOptions()
                    .position(pos)
                    .title(c.getNome())
                    .snippet(c.getEndereco())
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET));

            Marker m = googleMap.addMarker(options);
            if (m != null) {
                marcadorCinemaMap.put(m, c);
            }
        }
    }

    private void filtrarCinemasPorNome(String termo) {
        if (termo.isEmpty()) {
            exibirMarcadoresNoMapa(listaCinemasAtual);
            return;
        }
        List<Cinema> filtrados = new ArrayList<>();
        for (Cinema c : listaCinemasAtual) {
            if (c.getNome().toLowerCase().contains(termo.toLowerCase()) ||
                    c.getEndereco().toLowerCase().contains(termo.toLowerCase())) {
                filtrados.add(c);
            }
        }
        exibirMarcadoresNoMapa(filtrados);
    }

    private void filtrarMelhorAvaliados() {
        List<Cinema> filtrados = new ArrayList<>();
        for (Cinema c : listaCinemasAtual) {
            if (c.getNota() >= 4.6) {
                filtrados.add(c);
            }
        }
        exibirMarcadoresNoMapa(filtrados);
    }

    private void filtrarAbertosAgora() {
        List<Cinema> filtrados = new ArrayList<>();
        for (Cinema c : listaCinemasAtual) {
            if (c.isAbertoAgora()) {
                filtrados.add(c);
            }
        }
        exibirMarcadoresNoMapa(filtrados);
    }
}
