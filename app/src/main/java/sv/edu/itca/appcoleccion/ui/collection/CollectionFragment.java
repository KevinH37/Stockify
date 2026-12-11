package sv.edu.itca.appcoleccion.ui.collection;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.List;

import sv.edu.itca.appcoleccion.R;
import sv.edu.itca.appcoleccion.database.dao.ConsolaDAO;
import sv.edu.itca.appcoleccion.database.dao.MonedaDAO;
import sv.edu.itca.appcoleccion.database.dao.VideojuegoDAO;

public class CollectionFragment extends Fragment {

    private TextView tvGamesCount;
    private TextView tvConsolesCount;
    private TextView tvCoinsCount;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_collection, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvGamesCount = view.findViewById(R.id.tvGamesCount);
        tvConsolesCount = view.findViewById(R.id.tvConsolesCount);
        tvCoinsCount = view.findViewById(R.id.tvCoinsCount);
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarResumen();
    }

    private void cargarResumen() {
        final android.app.Activity activity = getActivity();
        if (activity == null) return;

        new Thread(() -> {
            int juegos = 0;
            int consolas = 0;
            int monedas = 0;

            VideojuegoDAO videojuegoDAO = new VideojuegoDAO(activity);
            try {
                videojuegoDAO.open();
                List<?> lista = videojuegoDAO.obtenerTodosLosVideojuegos();
                if (lista != null) juegos = lista.size();
            } catch (Exception e) {
                android.util.Log.e("CollectionFragment", "Error contando videojuegos", e);
            } finally {
                videojuegoDAO.close();
            }

            ConsolaDAO consolaDAO = new ConsolaDAO(activity);
            try {
                consolaDAO.open();
                List<?> lista = consolaDAO.obtenerTodasLasConsolas();
                if (lista != null) consolas = lista.size();
            } catch (Exception e) {
                android.util.Log.e("CollectionFragment", "Error contando consolas", e);
            } finally {
                consolaDAO.close();
            }

            MonedaDAO monedaDAO = new MonedaDAO(activity);
            try {
                monedaDAO.open();
                List<?> lista = monedaDAO.obtenerTodasLasMonedas();
                if (lista != null) monedas = lista.size();
            } catch (Exception e) {
                android.util.Log.e("CollectionFragment", "Error contando monedas", e);
            } finally {
                monedaDAO.close();
            }

            final int totalJuegos = juegos;
            final int totalConsolas = consolas;
            final int totalMonedas = monedas;

            activity.runOnUiThread(() -> {
                if (!isAdded() || tvGamesCount == null) return;
                tvGamesCount.setText(String.valueOf(totalJuegos));
                tvConsolesCount.setText(String.valueOf(totalConsolas));
                tvCoinsCount.setText(String.valueOf(totalMonedas));
            });
        }).start();
    }
}
