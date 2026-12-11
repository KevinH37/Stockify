package sv.edu.itca.appcoleccion.ui.consoles;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.EditText;

import android.text.TextWatcher;
import android.text.Editable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import sv.edu.itca.appcoleccion.ConsolaAdapter;
import sv.edu.itca.appcoleccion.MainActivity;
import sv.edu.itca.appcoleccion.R;
import sv.edu.itca.appcoleccion.database.dao.ConsolaDAO;
import sv.edu.itca.appcoleccion.database.dao.VideojuegoDAO;
import sv.edu.itca.appcoleccion.models.Consola;
import sv.edu.itca.appcoleccion.models.Videojuego;

public class ConsolesFragment extends Fragment {

    private RecyclerView recyclerView;
    private ConsolaAdapter adapter;
    private List<Consola> consolas = new ArrayList<>();
    private SwipeRefreshLayout swipeRefreshLayout;
    private TextView tvEmptyView;

    private List<Consola> allConsolas = new ArrayList<>();
    private String searchQuery = "";

    // === Estado de datos y filtros ===

    // Filtros actuales (null = “cualquiera”)
    @Nullable private String filtroTipo = null;          // "Consola" | "Control"
    @Nullable private Long   filtroPlataformaId = null;  // id de Plataforma
    @Nullable private String filtroEstado = null;        // "Nuevo" | "Usado" | "Sellado"
    @Nullable private String filtroEdicion = null;       // "Estándar" | "Edición Especial" | ...
    @Nullable private Boolean filtroFunciona = null;     // true=Sí, false=No, null=Cualquiera
    @Nullable private Boolean filtroCompleto = null;     // true=Sí, false=No, null=Cualquiera

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        // La única responsabilidad de onCreateView es inflar la vista y devolverla.
        return inflater.inflate(R.layout.fragment_consoles, container, false);
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Ahora, en onViewCreated, es seguro encontrar y configurar todas las vistas.
        // La variable 'view' es la misma que devolvió onCreateView.

        // Inicializar vistas
        recyclerView = view.findViewById(R.id.recycler_view);
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_layout);
        tvEmptyView = view.findViewById(R.id.tv_empty_view);

        // --- CÓDIGO DE DEFENSA (OPCIONAL PERO RECOMENDADO) ---
        // Verificamos que las vistas cruciales no sean nulas para evitar crashes inesperados.
        if (recyclerView == null || swipeRefreshLayout == null || tvEmptyView == null) {
            // Si algo falla al inflar el layout, evitamos un crash.
            // Puedes poner un Log.e() aquí para depurar.
            return;
        }

        // Configurar RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        // Creamos la lista vacía aquí para asegurar que no sea nula.
        if (consolas == null) {
            consolas = new ArrayList<>();
        }
        adapter = new ConsolaAdapter(consolas, this::onConsolaClick, getContext());
        recyclerView.setAdapter(adapter);

        // Buscar por nombre/título (filtro dinámico)
        EditText etBuscarConsola = view.findViewById(R.id.etBuscarConsola);
        if (etBuscarConsola != null) {
            etBuscarConsola.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    searchQuery = (s != null) ? s.toString().trim() : "";
                    applyFilters();   // aplica búsqueda + filtros actuales
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }
        com.google.android.material.textfield.TextInputLayout tilBuscarConsola = view.findViewById(R.id.tilBuscarConsola);
        if (tilBuscarConsola != null) {
            tilBuscarConsola.setEndIconOnClickListener(v -> showFilterSheet());
        }


        // Configurar SwipeRefreshLayout
        swipeRefreshLayout.setOnRefreshListener(this::cargarDatos);

        // Configurar botón flotante
        FloatingActionButton fabAdd = view.findViewById(R.id.fab_add);
        if (fabAdd != null) {
            fabAdd.setOnClickListener(v -> abrirFormularioNuevo());
        }

        // Cargar datos iniciales
        cargarDatos();
    }

    private void cargarDatos() {
        swipeRefreshLayout.setRefreshing(true);
        
        // Obtener consolas de la base de datos en un hilo separado
        new Thread(() -> {
            ConsolaDAO consolaDAO = new ConsolaDAO(getContext());
            consolaDAO.open();
            final List<Consola> listaConsolas = consolaDAO.obtenerTodasLasConsolas();
            consolaDAO.close();

            // Actualizar la UI en el hilo principal
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    List<Consola> current = (listaConsolas != null) ? listaConsolas : new ArrayList<>();

                    // Actualiza el adapter con la nueva data (esto resetea el filtro sobre la data fresca)
                    allConsolas.clear();
                    if (listaConsolas != null) {
                        allConsolas.addAll(listaConsolas);
                    }
                    applyFilters();  // esto actualizará el adapter con el resultado combinado

                    // Mostrar/ocultar vacío lo decide applyFilters(), pero si quieres mantener:
                    swipeRefreshLayout.setRefreshing(false);
                });
            }
        }).start();
    }

    private void onVideojuegoClick(Videojuego videojuego) {
        // Manejar clic en un videojuego
        // Por ejemplo, abrir la pantalla de detalles
        // Intent intent = new Intent(getContext(), DetalleVideojuegoActivity.class);
        // intent.putExtra("videojuego_id", videojuego.getId());
        // startActivity(intent);
    }
    private static final int REQ_DETAIL_CONSOLA = 2001;
    private static final int REQ_ADD_CONSOLA    = 2002;

    private void onConsolaClick(Consola consola) {
        if (consola == null) return;

        // Abrir la pantalla de detalle y pedir resultado para poder refrescar la lista si se edita/elimina
        android.content.Intent intent = new android.content.Intent(getContext(), sv.edu.itca.appcoleccion.ConsolaDetailActivity.class);
        // Usamos la constante EXTRA_CONSOLA_ID que definimos en la activity detalle
        intent.putExtra(sv.edu.itca.appcoleccion.ConsolaDetailActivity.EXTRA_CONSOLA_ID, consola.getId());
        startActivityForResult(intent, REQ_DETAIL_CONSOLA);
    }

    private void abrirFormularioNuevo() {
        android.content.Intent intent = new android.content.Intent(
                requireActivity(),
                sv.edu.itca.appcoleccion.ui.consolas.ConsolaFormActivity.class
        );
        startActivityForResult(intent, REQ_ADD_CONSOLA);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == android.app.Activity.RESULT_OK &&
                (requestCode == REQ_DETAIL_CONSOLA || requestCode == REQ_ADD_CONSOLA)) {
            cargarDatos();
        }
    }
    private void applyFilters() {
        List<Consola> result = new ArrayList<>();
        for (Consola c : allConsolas) {
            if (matchesSearch(c) && matchesFilter(c)) {
                result.add(c);
            }
        }
        if (adapter != null) {
            adapter.updateData(result);
        }

        // Empty state
        if (result.isEmpty()) {
            tvEmptyView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            tvEmptyView.setText(R.string.no_consoles);
        } else {
            tvEmptyView.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private boolean matchesSearch(Consola c) {
        if (searchQuery == null || searchQuery.isEmpty()) return true;
        String nombre = c.getNombre() != null ? c.getNombre() : "";
        String modelo = c.getModelo() != null ? c.getModelo() : "";
        return nombre.toLowerCase().contains(searchQuery.toLowerCase())
                || modelo.toLowerCase().contains(searchQuery.toLowerCase());
    }

    private boolean matchesFilter(Consola c) {
        // Tipo
        if (filtroTipo != null && (c.getTipo() == null || !filtroTipo.equalsIgnoreCase(c.getTipo())))
            return false;

        // Plataforma
        if (filtroPlataformaId != null) {
            Long idPl = c.getIdPlataforma();
            if (idPl == null || !filtroPlataformaId.equals(idPl)) return false;
        }

        // Estado físico
        if (filtroEstado != null && (c.getEstadoFisico() == null || !filtroEstado.equalsIgnoreCase(c.getEstadoFisico())))
            return false;

        // Tipo de edición
        if (filtroEdicion != null && (c.getTipoEdicion() == null || !filtroEdicion.equalsIgnoreCase(c.getTipoEdicion())))
            return false;

        // Funciona (comparación estricta con "Si")
        if (filtroFunciona != null) {
            String f = c.getFuncionalidad();
            String fNorm = (f == null) ? "" : f.trim();
            // Si solo guardas "Si" o "No", esta es la comparación más segura:
            boolean si = fNorm.equalsIgnoreCase("Si"); // si también guardas "Sí", añade: || fNorm.equalsIgnoreCase("Sí")

            if (!filtroFunciona.equals(si)) return false;
        }

        // Completo (tu modelo guarda 0/1 e isCompleto() lo expone como boolean)
        if (filtroCompleto != null) {
            boolean isComp = c.isCompleto();
            if (filtroCompleto != isComp) return false;
        }

        return true;
    }
    private void showFilterSheet() {
        com.google.android.material.bottomsheet.BottomSheetDialog dialog =
                new com.google.android.material.bottomsheet.BottomSheetDialog(requireContext());
        View sheet = getLayoutInflater().inflate(R.layout.bottom_sheet_filter_consolas, null, false);
        dialog.setContentView(sheet);

        // Dropdowns
        com.google.android.material.textfield.MaterialAutoCompleteTextView actvTipo =
                sheet.findViewById(R.id.spTipo);
        com.google.android.material.textfield.MaterialAutoCompleteTextView actvPlataforma =
                sheet.findViewById(R.id.spPlataforma);
        com.google.android.material.textfield.MaterialAutoCompleteTextView actvEstado =
                sheet.findViewById(R.id.spEstado);
        com.google.android.material.textfield.MaterialAutoCompleteTextView actvEdicion =
                sheet.findViewById(R.id.spEdicion);

        // RadioGroups
        android.widget.RadioGroup rgFunciona = sheet.findViewById(R.id.rgFunciona);
        android.widget.RadioButton rbFuncionaSi = sheet.findViewById(R.id.rbFuncionaSi);
        android.widget.RadioButton rbFuncionaNo = sheet.findViewById(R.id.rbFuncionaNo);
        android.widget.RadioButton rbFuncionaCualquiera = sheet.findViewById(R.id.rbFuncionaCualquiera);
        android.widget.RadioGroup rgCompleto = sheet.findViewById(R.id.rgCompleto);

        // Botones
        View btnClear = sheet.findViewById(R.id.btnLimpiarFiltros);
        View btnApply = sheet.findViewById(R.id.btnAplicarFiltros);

        // === Adaptadores para dropdowns ===
        actvTipo.setAdapter(new android.widget.ArrayAdapter<>(
                requireContext(), android.R.layout.simple_list_item_1,
                new String[]{"Consola", "Control"}));

        actvEstado.setAdapter(new android.widget.ArrayAdapter<>(
                requireContext(), android.R.layout.simple_list_item_1,
                new String[]{"Nuevo", "Usado", "Sellado"}));

        actvEdicion.setAdapter(new android.widget.ArrayAdapter<>(
                requireContext(), android.R.layout.simple_list_item_1,
                new String[]{"Estándar","Edición Especial","Edición Coleccionista","Edición Limitada"}));

        // === Plataformas desde BD ===
        List<Long> plataformasIds = new ArrayList<>();
        List<String> plataformasNombres = new ArrayList<>();
        sv.edu.itca.appcoleccion.database.dao.PlataformaDAO pdao =
                new sv.edu.itca.appcoleccion.database.dao.PlataformaDAO(requireContext());
        try {
            pdao.open();
            List<sv.edu.itca.appcoleccion.models.Plataforma> pls = pdao.obtenerTodasLasPlataformas();
            pdao.close();
            for (sv.edu.itca.appcoleccion.models.Plataforma p : pls) {
                plataformasIds.add(Long.valueOf(p.getId()));  // ← ahora es Long
                plataformasNombres.add(p.getNombre());
            }
        } catch (Exception ignored) {}

        actvPlataforma.setAdapter(new android.widget.ArrayAdapter<>(
                requireContext(), android.R.layout.simple_list_item_1, plataformasNombres));

        // === Make them behave like exposed dropdowns (show menu on touch/focus, avoid keyboard) ===
        // Tipo
        actvTipo.setThreshold(0);
        actvTipo.setInputType(android.text.InputType.TYPE_NULL);
        actvTipo.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) actvTipo.showDropDown(); });
        actvTipo.setOnClickListener(v -> actvTipo.showDropDown());

        // Plataforma
        actvPlataforma.setThreshold(0);
        actvPlataforma.setInputType(android.text.InputType.TYPE_NULL);
        actvPlataforma.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) actvPlataforma.showDropDown(); });
        actvPlataforma.setOnClickListener(v -> actvPlataforma.showDropDown());

        // Estado
        actvEstado.setThreshold(0);
        actvEstado.setInputType(android.text.InputType.TYPE_NULL);
        actvEstado.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) actvEstado.showDropDown(); });
        actvEstado.setOnClickListener(v -> actvEstado.showDropDown());

        // Edicion
        actvEdicion.setThreshold(0);
        actvEdicion.setInputType(android.text.InputType.TYPE_NULL);
        actvEdicion.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) actvEdicion.showDropDown(); });
        actvEdicion.setOnClickListener(v -> actvEdicion.showDropDown());

        // === Prefill filtros actuales ===
        if (filtroTipo != null) actvTipo.setText(filtroTipo, false);
        if (filtroEstado != null) actvEstado.setText(filtroEstado, false);
        if (filtroEdicion != null) actvEdicion.setText(filtroEdicion, false);
        if (filtroPlataformaId != null) {
            int idx = plataformasIds.indexOf(filtroPlataformaId);
            if (idx >= 0) actvPlataforma.setText(plataformasNombres.get(idx), false);
        }
        if (filtroFunciona == null) rgFunciona.check(R.id.rbFuncionaCualquiera);
        else rgFunciona.check(filtroFunciona ? R.id.rbFuncionaSi : R.id.rbFuncionaNo);

        if (filtroCompleto == null) rgCompleto.check(R.id.rbCompletoCualquiera);
        else rgCompleto.check(filtroCompleto ? R.id.rbCompletoSi : R.id.rbCompletoNo);

        // === Limpiar ===
        btnClear.setOnClickListener(v -> {
            filtroTipo = null;
            filtroPlataformaId = null;
            filtroEstado = null;
            filtroEdicion = null;
            filtroFunciona = null;
            filtroCompleto = null;
            applyFilters();
            dialog.dismiss();
        });

        // === Aplicar ===
        btnApply.setOnClickListener(v -> {
            filtroTipo = textOrNull(actvTipo.getText());
            filtroEstado = textOrNull(actvEstado.getText());
            filtroEdicion = textOrNull(actvEdicion.getText());

            String pl = textOrNull(actvPlataforma.getText());
            if (pl != null) {
                int idxSel = plataformasNombres.indexOf(pl);
                filtroPlataformaId = (idxSel >= 0) ? plataformasIds.get(idxSel) : null;
            } else filtroPlataformaId = null;

            // Funciona (usar radios directamente)
            if (rbFuncionaSi != null && rbFuncionaSi.isChecked()) {
                filtroFunciona = Boolean.TRUE;
            } else if (rbFuncionaNo != null && rbFuncionaNo.isChecked()) {
                filtroFunciona = Boolean.FALSE;
            } else {
                filtroFunciona = null; // Cualquiera
            }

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

    @Override
    public void onResume() {
        super.onResume();
        // Recargar datos cuando el fragmento se vuelve visible
        cargarDatos();
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).showMainFab(false);
        }
    }
}
