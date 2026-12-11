package sv.edu.itca.appcoleccion.ui.coins;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.content.Intent;
import android.widget.ArrayAdapter;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import sv.edu.itca.appcoleccion.MainActivity;
import sv.edu.itca.appcoleccion.R;
import sv.edu.itca.appcoleccion.MonedaAdapter;
import sv.edu.itca.appcoleccion.database.dao.MonedaDAO;
import sv.edu.itca.appcoleccion.models.Moneda;

public class CoinsFragment extends Fragment {

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipe;
    private TextView empty;
    private FloatingActionButton fab;
    private MonedaAdapter adapter;
    private final List<Moneda> all = new ArrayList<>();
    private MonedaDAO dao;

    private com.google.android.material.textfield.TextInputEditText etBuscar;
    private String search = "";

    // --- filtros ---
    private String filtroPais = null;
    private String filtroMaterial = null;
    private String filtroEstado = null;
    private Integer filtroAnioDesde = null;
    private Integer filtroAnioHasta = null;

    private final ActivityResultLauncher<Intent> launcher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), r -> {
                if (r != null && r.getResultCode() == android.app.Activity.RESULT_OK) cargar();
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup parent, @Nullable Bundle st) {
        View v = inf.inflate(R.layout.fragment_coins, parent, false);

        recyclerView = v.findViewById(R.id.recycler_view);
        swipe       = v.findViewById(R.id.swipe_refresh_layout);
        empty       = v.findViewById(R.id.tv_empty_view);
        fab         = v.findViewById(R.id.fab_add);
        etBuscar    = v.findViewById(R.id.etBuscarMoneda);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new MonedaAdapter(new ArrayList<>(), this::onItemClick, requireContext());
        recyclerView.setAdapter(adapter);

        dao = new MonedaDAO(requireContext());

        swipe.setOnRefreshListener(this::cargar);
        fab.setOnClickListener(x -> abrirForm());

        // si quieres un icono para abrir filtros desde el campo de búsqueda, asegúrate
        // de que el TextInputLayout que contiene etBuscar tenga endIcon configurado en el layout
        // y setEndIconOnClickListener desde la Activity/Fragment. (Si no está, el botón de filtros
        // puede venir desde el toolbar o fab).

        etBuscar.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                search = (s == null) ? "" : s.toString().trim();
                applyFilters();
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });

        // Opcional: si tienes un TextInputLayout con end icon para abrir filtros:
        com.google.android.material.textfield.TextInputLayout tilBuscar =
                v.findViewById(R.id.tilBuscarMoneda);
        if (tilBuscar != null) {
            tilBuscar.setEndIconOnClickListener(icon -> showFilterSheet());
        }

        return v;
    }

    @Override public void onResume() {
        super.onResume();
        cargar();
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).showMainFab(false);
        }
    }

    private void cargar() {
        if (swipe != null) swipe.setRefreshing(true);
        new Thread(() -> {
            dao.open();
            List<Moneda> list = dao.obtenerTodasLasMonedas();
            dao.close();
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                all.clear();
                if (list != null) all.addAll(list);
                applyFilters();   // aplica búsqueda + filtros actuales
                if (swipe != null) swipe.setRefreshing(false);
            });
        }).start();
    }

    private void applyFilters() {
        List<Moneda> result = new ArrayList<>();
        for (Moneda m : all) {
            if (!matchesSearch(m)) continue;
            if (!matchesFilters(m)) continue;
            result.add(m);
        }
        adapter.updateData(result);

        boolean vacio = result.isEmpty();
        empty.setVisibility(vacio ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(vacio ? View.GONE : View.VISIBLE);
        if (vacio) empty.setText(R.string.no_coins);
    }

    private boolean matchesSearch(Moneda m) {
        if (search == null || search.isEmpty()) return true;
        String t = m.getTitulo() == null ? "" : m.getTitulo();
        String p = m.getPaisOrigen() == null ? "" : m.getPaisOrigen();
        String d = m.getDenominacion() == null ? "" : m.getDenominacion();
        String q = search.toLowerCase();
        return t.toLowerCase().contains(q) || p.toLowerCase().contains(q) || d.toLowerCase().contains(q);
    }

    private boolean matchesFilters(Moneda m) {
        // País
        if (filtroPais != null) {
            String p = m.getPaisOrigen() == null ? "" : m.getPaisOrigen();
            if (!filtroPais.equalsIgnoreCase(p.trim())) return false;
        }
        // Material
        if (filtroMaterial != null) {
            String mat = m.getMaterial() == null ? "" : m.getMaterial();
            if (!filtroMaterial.equalsIgnoreCase(mat.trim())) return false;
        }
        // Estado
        if (filtroEstado != null) {
            String est = m.getEstadoConservacion() == null ? "" : m.getEstadoConservacion();
            if (!filtroEstado.equalsIgnoreCase(est.trim())) return false;
        }
        // Año desde/hasta (moneda.getAnioAcunacion() puede ser Integer o null)
        Integer anio = m.getAnioAcunacion();
        if (filtroAnioDesde != null) {
            if (anio == null || anio < filtroAnioDesde) return false;
        }
        if (filtroAnioHasta != null) {
            if (anio == null || anio > filtroAnioHasta) return false;
        }
        return true;
    }

    private void abrirForm() {
        Intent i = new Intent(requireActivity(), sv.edu.itca.appcoleccion.ui.coins.MonedaFormActivity.class);
        launcher.launch(i);
    }

    private void onItemClick(Moneda moneda) {
        if (moneda == null) {
            android.util.Log.w("CoinsFragment", "onItemClick: moneda == null");
            return;
        }
        android.util.Log.d("CoinsFragment", "onItemClick -> id=" + moneda.getId());
        Intent i = new Intent(requireActivity(), sv.edu.itca.appcoleccion.ui.coins.MonedaDetailActivity.class);
        i.putExtra(sv.edu.itca.appcoleccion.ui.coins.MonedaDetailActivity.EXTRA_MONEDA_ID, moneda.getId());
        startActivity(i);
    }

    /**
     * Muestra el bottom sheet con los filtros (usa bottom_sheet_filter_monedas.xml)
     */
    private void showFilterSheet() {
        com.google.android.material.bottomsheet.BottomSheetDialog dialog =
                new com.google.android.material.bottomsheet.BottomSheetDialog(requireContext());
        View sheet = getLayoutInflater().inflate(R.layout.bottom_sheet_filter_monedas, null, false);
        dialog.setContentView(sheet);

        // Campos
        com.google.android.material.textfield.MaterialAutoCompleteTextView spPais = sheet.findViewById(R.id.spPais);
        com.google.android.material.textfield.MaterialAutoCompleteTextView spMaterial = sheet.findViewById(R.id.spMaterial);
        com.google.android.material.textfield.MaterialAutoCompleteTextView spEstado = sheet.findViewById(R.id.spEstado);
        com.google.android.material.textfield.TextInputEditText etAnioDesde = sheet.findViewById(R.id.etAnioDesde);
        com.google.android.material.textfield.TextInputEditText etAnioHasta = sheet.findViewById(R.id.etAnioHasta);

        View btnClear = sheet.findViewById(R.id.btnLimpiarFiltros);
        View btnApply = sheet.findViewById(R.id.btnAplicarFiltros);

        // --- Llenar dropdowns con valores únicos extraídos de 'all' (si no hay datos, usamos arrays vacíos) ---
        Set<String> paisesSet = new HashSet<>();
        Set<String> materialesSet = new HashSet<>();
        Set<String> estadosSet = new HashSet<>();
        for (Moneda m : all) {
            if (m == null) continue;
            if (m.getPaisOrigen() != null && !m.getPaisOrigen().trim().isEmpty()) paisesSet.add(m.getPaisOrigen().trim());
            if (m.getMaterial() != null && !m.getMaterial().trim().isEmpty()) materialesSet.add(m.getMaterial().trim());
            if (m.getEstadoConservacion() != null && !m.getEstadoConservacion().trim().isEmpty()) estadosSet.add(m.getEstadoConservacion().trim());
        }
        List<String> paises = new ArrayList<>(paisesSet);
        List<String> materiales = new ArrayList<>(materialesSet);
        List<String> estados = new ArrayList<>(estadosSet);
        Collections.sort(paises);
        Collections.sort(materiales);
        Collections.sort(estados);

        spPais.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, paises));
        spMaterial.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, materiales));
        spEstado.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, estados));

        // Make them behave like exposed dropdowns
        spPais.setThreshold(0);
        spPais.setOnFocusChangeListener((view, hasFocus) -> { if (hasFocus) spPais.showDropDown(); });
        spPais.setOnClickListener(v -> spPais.showDropDown());

        spMaterial.setThreshold(0);
        spMaterial.setOnFocusChangeListener((view, hasFocus) -> { if (hasFocus) spMaterial.showDropDown(); });
        spMaterial.setOnClickListener(v -> spMaterial.showDropDown());

        spEstado.setThreshold(0);
        spEstado.setOnFocusChangeListener((view, hasFocus) -> { if (hasFocus) spEstado.showDropDown(); });
        spEstado.setOnClickListener(v -> spEstado.showDropDown());

        // Prefill con valores actuales del filtro
        if (filtroPais != null) spPais.setText(filtroPais, false);
        if (filtroMaterial != null) spMaterial.setText(filtroMaterial, false);
        if (filtroEstado != null) spEstado.setText(filtroEstado, false);
        if (filtroAnioDesde != null) etAnioDesde.setText(String.valueOf(filtroAnioDesde));
        if (filtroAnioHasta != null) etAnioHasta.setText(String.valueOf(filtroAnioHasta));

        // Limpiar
        btnClear.setOnClickListener(v -> {
            filtroPais = null;
            filtroMaterial = null;
            filtroEstado = null;
            filtroAnioDesde = null;
            filtroAnioHasta = null;
            applyFilters();
            dialog.dismiss();
        });

        // Aplicar: leer valores y guardarlos en variables de filtro
        btnApply.setOnClickListener(v -> {
            String p = textOrNull(spPais.getText());
            filtroPais = p;

            String mat = textOrNull(spMaterial.getText());
            filtroMaterial = mat;

            String est = textOrNull(spEstado.getText());
            filtroEstado = est;

            // año desde/hasta -> parse int con seguridad
            String sDesde = (etAnioDesde.getText() == null) ? "" : etAnioDesde.getText().toString().trim();
            String sHasta = (etAnioHasta.getText() == null) ? "" : etAnioHasta.getText().toString().trim();
            try {
                filtroAnioDesde = sDesde.isEmpty() ? null : Integer.parseInt(sDesde);
            } catch (NumberFormatException ex) { filtroAnioDesde = null; }
            try {
                filtroAnioHasta = sHasta.isEmpty() ? null : Integer.parseInt(sHasta);
            } catch (NumberFormatException ex) { filtroAnioHasta = null; }

            // Si se pasa un rango inválido (desde > hasta) podemos ignorar o intercambiar. Aquí ignoramos el rango.
            if (filtroAnioDesde != null && filtroAnioHasta != null && filtroAnioDesde > filtroAnioHasta) {
                // opcional: invertir
                int tmp = filtroAnioDesde; filtroAnioDesde = filtroAnioHasta; filtroAnioHasta = tmp;
            }

            applyFilters();
            dialog.dismiss();
        });

        dialog.show();
    }

    private String textOrNull(CharSequence cs) {
        if (cs == null) return null;
        String s = cs.toString().trim();
        return s.isEmpty() ? null : s;
    }
}
