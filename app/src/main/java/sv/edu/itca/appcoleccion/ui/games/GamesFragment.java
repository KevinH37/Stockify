package sv.edu.itca.appcoleccion.ui.games;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import sv.edu.itca.appcoleccion.MainActivity;
import sv.edu.itca.appcoleccion.R;
import sv.edu.itca.appcoleccion.VideojuegoAdapter;
import sv.edu.itca.appcoleccion.VideojuegoDetailActivity;
import sv.edu.itca.appcoleccion.VideojuegoFormActivity;
import sv.edu.itca.appcoleccion.database.dao.VideojuegoDAO;
import sv.edu.itca.appcoleccion.models.Videojuego;

/**
 * GamesFragment - muestra la lista de videojuegos (layout: fragment_games.xml esperado).
 * Asegúrate de que el layout tenga:
 * - RecyclerView con id "recycler_view"
 * - SwipeRefreshLayout con id "swipe_refresh_layout"
 * - TextView para empty state con id "tv_empty_view"
 * - FloatingActionButton con id "fab_add"
 */
public class GamesFragment extends Fragment {

    private RecyclerView recyclerView;
    private VideojuegoAdapter adapter;
    private List<Videojuego> videojuegos = new ArrayList<>();
    private SwipeRefreshLayout swipeRefreshLayout;
    private TextView tvEmptyView;
    private FloatingActionButton fabAdd;

    private VideojuegoDAO videojuegoDAO;
    private com.google.android.material.textfield.TextInputEditText etBuscarVideojuego;

    private ActivityResultLauncher<Intent> formLauncher;
    private ActivityResultLauncher<Intent> detailLauncher;

    private List<Videojuego> allVideojuegos = new ArrayList<>();
    private String searchQuery = "";

    // Filtros (null = cualquiera)
    @Nullable private Long   filtroPlataformaId = null;
    @Nullable private String filtroGenero = null;
    @Nullable private String filtroEstado = null;
    @Nullable private String filtroEdicion = null;
    @Nullable private Boolean filtroFunciona = null; // true=Sí, false=No, null=Cualquiera
    @Nullable private Boolean filtroCompleto = null; // true=Sí, false=No, null=Cualquiera

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Inicializar DAO (usar requireContext para evitar null)
        videojuegoDAO = new VideojuegoDAO(requireContext());

        // Launcher para agregar/editar desde el formulario (recarga si RESULT_OK)
        formLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result != null && result.getResultCode() == Activity.RESULT_OK) {
                        android.util.Log.d("GamesFragment", "formLauncher RESULT_OK -> recargando lista");
                        cargarDatos();
                    }
                }
        );

        // Launcher para detalle (si desde detalle se edita/elimina retornará RESULT_OK)
        detailLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result != null && result.getResultCode() == Activity.RESULT_OK) {
                        android.util.Log.d("GamesFragment", "detailLauncher RESULT_OK -> recargando lista");
                        cargarDatos();
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_games, container, false);

        // Vincular vistas (asegúrate de que los IDs coincidan con el layout)
        recyclerView = root.findViewById(R.id.recycler_view);
        swipeRefreshLayout = root.findViewById(R.id.swipe_refresh_layout);
        tvEmptyView = root.findViewById(R.id.tv_empty_view);
        fabAdd = root.findViewById(R.id.fab_add);
        // Vincular el EditText del buscador (debe existir en fragment_games.xml)
        etBuscarVideojuego = root.findViewById(R.id.etBuscarVideojuego);

// TextWatcher para búsqueda en caliente (ahora usa applyFilters en vez del filtro del adapter)
        etBuscarVideojuego.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = (s != null) ? s.toString().trim() : "";
                applyFilters();
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });
        com.google.android.material.textfield.TextInputLayout tilBuscar = root.findViewById(R.id.tilBuscarVideojuego);
        if (tilBuscar != null) {
            tilBuscar.setEndIconOnClickListener(v -> showFilterSheet());
        }

        // Configurar RecyclerView y adapter
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new VideojuegoAdapter(videojuegos, this::onVideojuegoClick, requireContext());
        recyclerView.setAdapter(adapter);

        // Swipe to refresh
        swipeRefreshLayout.setOnRefreshListener(this::cargarDatos);

        // Floating action button -> abrir formulario
        fabAdd.setOnClickListener(v -> abrirFormularioNuevo());

        // Inicialmente ocultar empty view si hay UI
        tvEmptyView.setVisibility(View.GONE);

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Recargar cada vez que vuelva a estar visible (útil para probar)
        cargarDatos();
        // Esconde el FAB global (naranja) para que se vea sólo el morado del fragment
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).showMainFab(false);
        }
    }

    // Carga los videojuegos desde la base de datos en un hilo y actualiza UI
    private void cargarDatos() {
        if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(true);

        new Thread(() -> {
            try {
                videojuegoDAO.open();
                final List<Videojuego> lista = videojuegoDAO.obtenerTodosLosVideojuegos();
                videojuegoDAO.close();

                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        allVideojuegos.clear();
                        if (lista != null) allVideojuegos.addAll(lista);
                        applyFilters(); // ← combina búsqueda + filtros y actualiza adapter/empty state
                        if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
                    });
                }
            } catch (Exception e) {
                android.util.Log.e("GamesFragment", "Error cargando datos", e);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
                        applyFilters(); // mantén estado de lista aunque haya fallo
                    });
                }
            }
        }).start();
    }

    private void applyFilters() {
        List<Videojuego> result = new ArrayList<>();
        for (Videojuego v : allVideojuegos) {
            if (matchesSearch(v) && matchesFilter(v)) {
                result.add(v);
            }
        }

        if (adapter != null) adapter.updateData(result);

        // Empty state
        boolean vacio = result.isEmpty();
        tvEmptyView.setVisibility(vacio ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(vacio ? View.GONE : View.VISIBLE);
        if (vacio) tvEmptyView.setText(getString(R.string.no_games));
    }

    private boolean matchesSearch(Videojuego v) {
        if (searchQuery == null || searchQuery.isEmpty()) return true;
        String nombre = v.getNombre() != null ? v.getNombre() : "";
        // puedes agregar más campos si quieres buscar por otros atributos
        return nombre.toLowerCase().contains(searchQuery.toLowerCase());
    }

    private boolean matchesFilter(Videojuego v) {
        // Plataforma
        if (filtroPlataformaId != null) {
            Long idPl = v.getIdPlataforma();
            if (idPl == null || !filtroPlataformaId.equals(idPl)) return false;
        }

        // Género
        if (filtroGenero != null) {
            String g = v.getGenero();
            if (g == null || !filtroGenero.equalsIgnoreCase(g.trim())) return false;
        }

        // Estado físico
        if (filtroEstado != null) {
            String e = v.getEstadoFisico();
            if (e == null || !filtroEstado.equalsIgnoreCase(e.trim())) return false;
        }

        // Tipo de edición
        if (filtroEdicion != null) {
            String te = v.getTipoEdicion();
            if (te == null || !filtroEdicion.equalsIgnoreCase(te.trim())) return false;
        }

        // Funciona (robusto a “Sí/Sí/si funciona/funciona”)
        if (filtroFunciona != null) {
            String f = v.getFuncionalidad();
            boolean si;
            if (f == null) {
                si = false; // trata null como “no/ desconocido”
            } else {
                String fNorm = f.trim().toLowerCase(java.util.Locale.ROOT);
                si = fNorm.equals("si") || fNorm.equals("sí") || fNorm.equals("funciona")
                        || fNorm.equals("si funciona") || fNorm.equals("sí funciona");
            }
            if (filtroFunciona != si) return false;
        }

        // Completo (usa tu getter booleano)
        if (filtroCompleto != null) {
            boolean isComp = v.isCompleto();
            if (filtroCompleto != isComp) return false;
        }

        return true;
    }
    private void showFilterSheet() {
        com.google.android.material.bottomsheet.BottomSheetDialog dialog =
                new com.google.android.material.bottomsheet.BottomSheetDialog(requireContext());
        View sheet = getLayoutInflater().inflate(R.layout.bottom_sheet_filter_videojuegos, null, false);
        dialog.setContentView(sheet);

        // Dropdowns
        com.google.android.material.textfield.MaterialAutoCompleteTextView spPlataforma = sheet.findViewById(R.id.spPlataforma);
        com.google.android.material.textfield.MaterialAutoCompleteTextView spGenero     = sheet.findViewById(R.id.spGenero);
        com.google.android.material.textfield.MaterialAutoCompleteTextView spEstado     = sheet.findViewById(R.id.spEstado);
        com.google.android.material.textfield.MaterialAutoCompleteTextView spEdicion    = sheet.findViewById(R.id.spEdicion);

        // RadioGroups
        android.widget.RadioGroup rgFunciona = sheet.findViewById(R.id.rgFunciona);
        android.widget.RadioGroup rgCompleto = sheet.findViewById(R.id.rgCompleto);

        // Botones
        View btnClear = sheet.findViewById(R.id.btnLimpiarFiltros);
        View btnApply = sheet.findViewById(R.id.btnAplicarFiltros);

        // === Plataformas desde BD ===
        java.util.List<Long> plataformasIds = new java.util.ArrayList<>();
        java.util.List<String> plataformasNombres = new java.util.ArrayList<>();
        sv.edu.itca.appcoleccion.database.dao.PlataformaDAO pdao =
                new sv.edu.itca.appcoleccion.database.dao.PlataformaDAO(requireContext());
        try {
            pdao.open();
            java.util.List<sv.edu.itca.appcoleccion.models.Plataforma> pls = pdao.obtenerTodasLasPlataformas();
            pdao.close();
            for (sv.edu.itca.appcoleccion.models.Plataforma p : pls) {
                plataformasIds.add(Long.valueOf(p.getId())); // ID
                plataformasNombres.add(p.getNombre());
            }
        } catch (Exception ignored) {}

        if (plataformasNombres.isEmpty()) {
            plataformasNombres.add("Nintendo");
            plataformasNombres.add("PlayStation");
            plataformasNombres.add("Xbox");
        }

        spPlataforma.setAdapter(new android.widget.ArrayAdapter<>(
                requireContext(), android.R.layout.simple_list_item_1, plataformasNombres));

        // === Géneros ===
        spGenero.setAdapter(new android.widget.ArrayAdapter<>(
                requireContext(), android.R.layout.simple_list_item_1,
                new String[]{"Acción", "Aventura", "Estrategia", "Rol", "Deportes", "Carreras",
                        "Lucha", "Plataformas", "Puzzle", "Shooter", "Simulación", "Terror"}
        ));

        // === Estado físico ===
        spEstado.setAdapter(new android.widget.ArrayAdapter<>(
                requireContext(), android.R.layout.simple_list_item_1,
                new String[]{"Nuevo", "Usado", "Sellado"}));

        // === Tipo de edición ===
        spEdicion.setAdapter(new android.widget.ArrayAdapter<>(
                requireContext(), android.R.layout.simple_list_item_1,
                new String[]{"Estándar", "Edición Especial", "Edición Coleccionista", "Edición Limitada"}));

        // 🔽 NUEVO BLOQUE — comportamiento de dropdown automático
        // permite mostrar opciones al tocar o enfocar (como en forms)
        spPlataforma.setThreshold(0);
        spPlataforma.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) spPlataforma.showDropDown(); });
        spPlataforma.setOnClickListener(v -> spPlataforma.showDropDown());

        spGenero.setThreshold(0);
        spGenero.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) spGenero.showDropDown(); });
        spGenero.setOnClickListener(v -> spGenero.showDropDown());

        spEstado.setThreshold(0);
        spEstado.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) spEstado.showDropDown(); });
        spEstado.setOnClickListener(v -> spEstado.showDropDown());

        spEdicion.setThreshold(0);
        spEdicion.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) spEdicion.showDropDown(); });
        spEdicion.setOnClickListener(v -> spEdicion.showDropDown());
        // 🔼 FIN BLOQUE NUEVO

        // === Prefill filtros actuales ===
        if (filtroPlataformaId != null) {
            int idx = plataformasIds.indexOf(filtroPlataformaId);
            if (idx >= 0) spPlataforma.setText(plataformasNombres.get(idx), false);
        }
        if (filtroGenero != null) spGenero.setText(filtroGenero, false);
        if (filtroEstado != null) spEstado.setText(filtroEstado, false);
        if (filtroEdicion != null) spEdicion.setText(filtroEdicion, false);

        if (filtroFunciona == null) rgFunciona.check(R.id.rbFuncionaCualquiera);
        else rgFunciona.check(filtroFunciona ? R.id.rbFuncionaSi : R.id.rbFuncionaNo);

        if (filtroCompleto == null) rgCompleto.check(R.id.rbCompletoCualquiera);
        else rgCompleto.check(filtroCompleto ? R.id.rbCompletoSi : R.id.rbCompletoNo);

        // === Limpiar ===
        btnClear.setOnClickListener(v -> {
            filtroPlataformaId = null;
            filtroGenero = null;
            filtroEstado = null;
            filtroEdicion = null;
            filtroFunciona = null;
            filtroCompleto = null;
            applyFilters();
            dialog.dismiss();
        });

        // === Aplicar ===
        btnApply.setOnClickListener(v -> {
            // Plataforma
            String pl = textOrNull(spPlataforma.getText());
            if (pl != null) {
                int idxSel = plataformasNombres.indexOf(pl);
                filtroPlataformaId = (idxSel >= 0) ? plataformasIds.get(idxSel) : null;
            } else filtroPlataformaId = null;

            // Género, Estado, Edición
            filtroGenero  = textOrNull(spGenero.getText());
            filtroEstado  = textOrNull(spEstado.getText());
            filtroEdicion = textOrNull(spEdicion.getText());

            // Funciona
            int idF = rgFunciona.getCheckedRadioButtonId();
            if (idF == R.id.rbFuncionaCualquiera) filtroFunciona = null;
            else filtroFunciona = (idF == R.id.rbFuncionaSi);

            // Completo
            int idC = rgCompleto.getCheckedRadioButtonId();
            if (idC == R.id.rbCompletoCualquiera) filtroCompleto = null;
            else filtroCompleto = (idC == R.id.rbCompletoSi);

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

    private void actualizarVisibilidadVacia() {
        boolean vacio = (adapter == null || adapter.getItemCount() == 0);
        if (vacio) {
            recyclerView.setVisibility(View.GONE);
            tvEmptyView.setVisibility(View.VISIBLE);
            tvEmptyView.setText(getString(R.string.no_games));
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            tvEmptyView.setVisibility(View.GONE);
        }
    }

    private void abrirFormularioNuevo() {
        Intent intent = new Intent(requireActivity(), VideojuegoFormActivity.class);
        formLauncher.launch(intent);
    }

    /**
     * Maneja el click sobre un videojuego (abre pantalla detalle).
     * Usamos detailLauncher para poder recibir RESULT_OK si el detalle edita/elimina.
     */
    private void onVideojuegoClick(Videojuego videojuego) {
        if (videojuego == null) return;
        android.util.Log.d("GamesFragment", "onVideojuegoClick id=" + videojuego.getId() + " nombre=" + videojuego.getNombre());

        Intent intent = new Intent(requireActivity(), VideojuegoDetailActivity.class);
        intent.putExtra(VideojuegoDetailActivity.EXTRA_VIDEOJUEGO_ID, videojuego.getId());

        try {
            detailLauncher.launch(intent);
        } catch (Exception e) {
            android.util.Log.e("GamesFragment", "Error al iniciar VideojuegoDetailActivity", e);
            // fallback: intentar startActivity para que al menos abra
            try {
                startActivity(intent);
            } catch (Exception ex) {
                android.util.Log.e("GamesFragment", "Error fallback startActivity", ex);
            }
        }
    }
}
