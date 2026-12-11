package sv.edu.itca.appcoleccion.ui.consolas;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;


import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import sv.edu.itca.appcoleccion.R;
import sv.edu.itca.appcoleccion.VideojuegoFormActivity;
import sv.edu.itca.appcoleccion.database.DatabaseHelper;
import sv.edu.itca.appcoleccion.database.dao.ConsolaDAO;
import sv.edu.itca.appcoleccion.database.dao.ImagenDAO;
import sv.edu.itca.appcoleccion.database.dao.PlataformaDAO;
import sv.edu.itca.appcoleccion.models.Consola;
import sv.edu.itca.appcoleccion.models.Imagen;
import sv.edu.itca.appcoleccion.models.Plataforma;

public class ConsolaFormActivity extends AppCompatActivity {

    public static final String EXTRA_CONSOLA_ID = "consola_id";
    private static final int PICK_IMAGES_REQUEST_CODE = 1;

    private ImagenDAO imagenDAO;
    
    private TextInputEditText etNombre, etModelo, etAnioLanzamiento, etPrecioCompra, etValorActual, etFaltantes, etDanosVisibles, etNotas;
    private AutoCompleteTextView actvTipo, actvPlataforma, actvEstadoFisico, actvTipoEdicion;
    private CheckBox cbCompleto;
    private MaterialButton btnGuardar, btnEliminar, btnAgregarImagen;
    private RecyclerView rvImagenes;
    private ArrayList<Uri> listaUrisImagenes = new ArrayList<>();
    private TextInputLayout tilFaltantes, tilDanosVisibles;
    private TextInputLayout tilTipo, tilPlataforma, tilEstadoFisico, tilTipoEdicion;
    private RadioGroup rgFuncionalidadConsola;
    private RadioButton rbSiFuncConsola;
    private RadioButton rbNoFuncConsola;
    
    private ConsolaDAO consolaDAO;
    private PlataformaDAO plataformaDAO;
    private long consolaId = -1;
    private List<Plataforma> plataformas = new ArrayList<>();
    
    private final String[] tiposConsola = {"Consola", "Control"};
    private final String[] estadosFisicos = {"Nuevo", "Usado", "Sellado"};
    private final String[] tiposEdicion = {"Estándar", "Edición Especial", "Edición Coleccionista", "Edición Limitada"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_consola_form);
        
        // Configurar botón de retroceso
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.nueva_consola));
        }
        
        // Inicializar DAOs
        consolaDAO = new ConsolaDAO(this);
        plataformaDAO = new PlataformaDAO(this);
        imagenDAO = new ImagenDAO(this);
        
        // Inicializar vistas
        initViews();

        setupImagePicker();
        
        // Configurar adaptadores para los AutoCompleteTextView
        setupAutoCompleteAdapters();
        
        // Configurar listeners
        setupListeners();
        
        // Cargar plataformas
        cargarPlataformas();
        
        // Verificar si es edición
        if (getIntent().hasExtra(EXTRA_CONSOLA_ID)) {
            consolaId = getIntent().getLongExtra(EXTRA_CONSOLA_ID, -1);
            if (consolaId != -1) {
                cargarConsola(consolaId);
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle(getString(R.string.editar_consola));
                }
                btnEliminar.setVisibility(View.VISIBLE);
            }
        }
    }
    
    private void initViews() {
        etNombre = findViewById(R.id.etNombre);
        actvTipo = findViewById(R.id.actvTipo);
        tilTipo = findViewById(R.id.tilTipo);
        etModelo = findViewById(R.id.etModelo);
        actvPlataforma = findViewById(R.id.actvPlataforma);
        tilPlataforma = findViewById(R.id.tilPlataforma);
        etAnioLanzamiento = findViewById(R.id.etAnioLanzamiento);
        actvEstadoFisico = findViewById(R.id.actvEstadoFisico);
        tilEstadoFisico = findViewById(R.id.tilEstadoFisico);
        actvTipoEdicion = findViewById(R.id.actvTipoEdicion);
        tilTipoEdicion = findViewById(R.id.tilTipoEdicion);
        etPrecioCompra = findViewById(R.id.etPrecioCompra);
        etValorActual = findViewById(R.id.etValorActual);
        cbCompleto = findViewById(R.id.cbCompleto);
        etFaltantes = findViewById(R.id.etFaltantes);
        tilFaltantes = findViewById(R.id.tilFaltantes);
        etDanosVisibles = findViewById(R.id.etDanosVisibles);
        tilDanosVisibles = findViewById(R.id.tilDanosVisibles);
        rgFuncionalidadConsola = findViewById(R.id.rgFuncionalidadConsola);
        rbSiFuncConsola = findViewById(R.id.rbSiFuncConsola);
        rbNoFuncConsola = findViewById(R.id.rbNoFuncConsola);
        etNotas = findViewById(R.id.etNotas);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnEliminar = findViewById(R.id.btnEliminar);
        rvImagenes = findViewById(R.id.rvImagenes);
        btnAgregarImagen = findViewById(R.id.btnAgregarImagen);
    }
    private void setupImagePicker() {
        rvImagenes.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        // Adaptador genérico simple para el RecyclerView
        RecyclerView.Adapter<RecyclerView.ViewHolder> adapter = new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            @NonNull
            @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull android.view.ViewGroup parent, int viewType) {
                // Usamos el nuevo layout simple que creamos
                View view = getLayoutInflater().inflate(R.layout.item_image_simple, parent, false);
                return new RecyclerView.ViewHolder(view) {};
            }

            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
                // Encontramos el ImageView dentro del item
                ImageView imageView = holder.itemView.findViewById(R.id.imageViewSimple);
                // Obtenemos la Uri de la imagen para esta posición
                Uri imageUri = listaUrisImagenes.get(position);

                // *** LA MAGIA DE GLIDE ***
                // Glide se encarga de cargar la imagen desde la Uri en el ImageView
                com.bumptech.glide.Glide.with(ConsolaFormActivity.this)
                        .load(imageUri)
                        .into(imageView);
            }

            @Override
            public int getItemCount() {
                return listaUrisImagenes.size();
            }
        };

        // Asignamos el nuevo adaptador al RecyclerView
        rvImagenes.setAdapter(adapter);
    }
    
    private void setupAutoCompleteAdapters() {
        // Configurar adaptadores para los AutoCompleteTextView
        ArrayAdapter<String> tiposAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, tiposConsola);
        actvTipo.setAdapter(tiposAdapter);
        
        ArrayAdapter<String> estadosFisicosAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, estadosFisicos);
        actvEstadoFisico.setAdapter(estadosFisicosAdapter);
        
        ArrayAdapter<String> tiposEdicionAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, tiposEdicion);
        actvTipoEdicion.setAdapter(tiposEdicionAdapter);
    }
    
    private void cargarPlataformas() {
        plataformaDAO.open();
        plataformas = plataformaDAO.obtenerTodasLasPlataformas();
        plataformaDAO.close();
        
        List<String> nombresPlataformas = new ArrayList<>();
        for (Plataforma plataforma : plataformas) {
            nombresPlataformas.add(plataforma.getNombre());
        }
        
        ArrayAdapter<String> plataformasAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, nombresPlataformas);
        actvPlataforma.setAdapter(plataformasAdapter);
    }
    
    private void cargarConsola(long id) {
        consolaDAO.open();
        Consola consola = consolaDAO.obtenerConsola((int) id);
        consolaDAO.close();

        if (consola == null) {
            Toast.makeText(this, "No se encontró la consola", Toast.LENGTH_SHORT).show();
            return;
        }

        etNombre.setText(consola.getNombre());
        actvTipo.setText(consola.getTipo(), false);
        etModelo.setText(consola.getModelo());
        etAnioLanzamiento.setText(String.valueOf(consola.getAnioLanzamiento()));
        actvEstadoFisico.setText(consola.getEstadoFisico(), false);
        actvTipoEdicion.setText(consola.getTipoEdicion(), false);
        etPrecioCompra.setText(String.valueOf(consola.getPrecioCompra()));
        etValorActual.setText(String.valueOf(consola.getValorActual()));
        cbCompleto.setChecked(consola.getCompleto() == 1);
        etFaltantes.setText(consola.getFaltantes());
        etDanosVisibles.setText(consola.getDanosVisibles());
        etNotas.setText(consola.getNotas());

        if (consola.getIdPlataforma() != null && consola.getIdPlataforma() > 0) {
            plataformaDAO.open();
            Plataforma plataforma = plataformaDAO.obtenerPlataforma(consola.getIdPlataforma().intValue());
            plataformaDAO.close();

            if (plataforma != null) {
                actvPlataforma.setText(plataforma.getNombre(), false);
            }
        }

        actualizarVisibilidadCampos(actvEstadoFisico.getText().toString());

        if (consola.getFuncionalidad() != null) {
            String func = consola.getFuncionalidad().trim();
            if (func.equalsIgnoreCase("Si") || func.equalsIgnoreCase("Sí")) {
                rbSiFuncConsola.setChecked(true);
            } else {
                rbNoFuncConsola.setChecked(true);
            }
        } else {
            rbSiFuncConsola.setChecked(true);
        }

        imagenDAO.open();
        List<Imagen> imagenesGuardadas = imagenDAO.obtenerImagenesPorItem((int) id, "consola");
        imagenDAO.close();

        listaUrisImagenes.clear();
        if (imagenesGuardadas != null) {
            for (Imagen im : imagenesGuardadas) {
                if (im == null) continue;
                String ruta = im.getRutaImagen();
                if (ruta == null || ruta.isEmpty()) continue;
                File f = new File(ruta);
                if (f.exists()) {
                    listaUrisImagenes.add(Uri.fromFile(f));
                } else {
                    android.util.Log.w("ConsolaFormActivity", "Archivo de imagen no existe: " + ruta);
                }
            }
        }
        if (rvImagenes.getAdapter() != null) {
            rvImagenes.getAdapter().notifyDataSetChanged();
        }
    }
    
    private void setupListeners() {
        // Cambio en el estado del checkbox "Completo"
        cbCompleto.setOnCheckedChangeListener((buttonView, isChecked) -> {
            tilFaltantes.setVisibility(isChecked ? View.GONE : View.VISIBLE);
            if (isChecked) {
                etFaltantes.setText("");
            }
        });
        
        // Cambio en el estado físico
        actvEstadoFisico.setOnItemClickListener((parent, view, position, id) -> {
            String estadoSeleccionado = (String) parent.getItemAtPosition(position);
            actualizarVisibilidadCampos(estadoSeleccionado);
        });
        
        // Botón Guardar
        btnGuardar.setOnClickListener(v -> guardarConsola());
        
        // Botón Eliminar
        btnEliminar.setOnClickListener(v -> {
            if (consolaId != -1) {
                eliminarConsola(consolaId);
            }
        });
        btnAgregarImagen.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT); // <-- Galería/chooser
            intent.setType("image/*");
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivityForResult(
                    Intent.createChooser(intent, getString(R.string.select_images)),
                    PICK_IMAGES_REQUEST_CODE
            );
        });
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGES_REQUEST_CODE && resultCode == RESULT_OK && data != null) {

            if (data.getClipData() != null) {
                int count = data.getClipData().getItemCount();
                for (int i = 0; i < count; i++) {
                    Uri imageUri = data.getClipData().getItemAt(i).getUri();
                    if (imageUri != null && !listaUrisImagenes.contains(imageUri)) {
                        listaUrisImagenes.add(imageUri);
                    }
                }
            } else if (data.getData() != null) {
                Uri imageUri = data.getData();
                if (imageUri != null && !listaUrisImagenes.contains(imageUri)) {
                    listaUrisImagenes.add(imageUri);
                }
            }

            // refrescar thumbnails
            if (rvImagenes.getAdapter() != null) {
                rvImagenes.getAdapter().notifyDataSetChanged();
            }
        }
    }
    
    private void actualizarVisibilidadCampos(String estadoFisico) {
        if (estadoFisico.equalsIgnoreCase("Sellado")) {
            tilDanosVisibles.setVisibility(View.GONE);
            etDanosVisibles.setText("");
            cbCompleto.setChecked(true);
            cbCompleto.setEnabled(false);
            tilFaltantes.setVisibility(View.GONE);
            etFaltantes.setText("");
            if (rgFuncionalidadConsola != null) {
                rgFuncionalidadConsola.setVisibility(View.GONE);
                rbSiFuncConsola.setChecked(true);
            }
        } else {
            tilDanosVisibles.setVisibility(View.VISIBLE);
            cbCompleto.setEnabled(true);
            tilFaltantes.setVisibility(cbCompleto.isChecked() ? View.GONE : View.VISIBLE);
            if (rgFuncionalidadConsola != null) {
                rgFuncionalidadConsola.setVisibility(View.VISIBLE);
            }
        }
    }
    
    private void guardarConsola() {
        // Validar campos obligatorios
        if (!validarCampos()) {
            return;
        }
        
        // Obtener los valores de los campos
        String nombre = Objects.requireNonNull(etNombre.getText()).toString().trim();
        String tipo = actvTipo.getText().toString().trim();
        String modelo = Objects.requireNonNull(etModelo.getText()).toString().trim();
        String nombrePlataforma = actvPlataforma.getText().toString().trim();
        String anioStr = etAnioLanzamiento.getText() != null ? etAnioLanzamiento.getText().toString().trim() : "";
        int anioLanzamiento = anioStr.isEmpty() ? 0 : Integer.parseInt(anioStr);
        String estadoFisico = actvEstadoFisico.getText().toString().trim();
        String tipoEdicion = actvTipoEdicion.getText().toString().trim();
        String precioStr = etPrecioCompra.getText() != null ? etPrecioCompra.getText().toString().trim() : "";
        String valorStr = etValorActual.getText() != null ? etValorActual.getText().toString().trim() : "";
        double precioCompra = precioStr.isEmpty() ? 0 : Double.parseDouble(precioStr);
        double valorActual = valorStr.isEmpty() ? 0 : Double.parseDouble(valorStr);
        int completo = cbCompleto.isChecked() ? 1 : 0;
        String faltantes = completo == 1 ? "" : Objects.requireNonNull(etFaltantes.getText()).toString().trim();
        String danosVisibles = estadoFisico.equalsIgnoreCase("Sellado") ? "" : 
                Objects.requireNonNull(etDanosVisibles.getText()).toString().trim();
        String notas = Objects.requireNonNull(etNotas.getText()).toString().trim();
        
        // Obtener el ID de la plataforma seleccionada
        long idPlataforma = -1;
        for (Plataforma plataforma : plataformas) {
            if (plataforma.getNombre().equals(nombrePlataforma)) {
                idPlataforma = plataforma.getId();
                break;
            }
        }
        
        if (idPlataforma == -1) {
            Toast.makeText(this, "Seleccione una plataforma válida", Toast.LENGTH_SHORT).show();
            return;
        }
        // leer funcionalidad desde los radiobuttons
        String funcionalidad;
        if (rgFuncionalidadConsola != null && rbSiFuncConsola != null) {
            funcionalidad = rbSiFuncConsola.isChecked() ? "Si" : "No";
        } else {
            funcionalidad = "";
        }
        
        // Crear objeto Consola
        Consola consola = new Consola();
        consola.setNombre(nombre);
        consola.setTipo(tipo);
        consola.setModelo(modelo);
        consola.setIdPlataforma(idPlataforma);
        consola.setAnioLanzamiento(anioLanzamiento);
        consola.setEstadoFisico(estadoFisico);
        consola.setTipoEdicion(tipoEdicion);
        consola.setPrecioCompra(precioCompra);
        consola.setValorActual(valorActual);
        consola.setCompleto(completo);
        consola.setFaltantes(faltantes);
        consola.setDanosVisibles(danosVisibles);
        consola.setNotas(notas);

        consola.setFuncionalidad(funcionalidad);
        
        // Guardar en la base de datos
        consolaDAO.open();
        long resultado;
        if (consolaId == -1) {
            // Nueva consola
            resultado = consolaDAO.agregarConsola(consola);
            if (resultado != -1) {
                guardarImagenes(resultado);
                Toast.makeText(this, "Consola agregada correctamente", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
        } else {
                Toast.makeText(this, "Error al agregar la consola", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Actualizar consola existente
            consola.setId(consolaId);
            int filasAfectadas = consolaDAO.actualizarConsola(consola);
            if (filasAfectadas > 0) {
                guardarImagenes(consolaId);
                Toast.makeText(this, "Consola actualizada correctamente", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Error al actualizar la consola", Toast.LENGTH_SHORT).show();
            }
        }
        
        consolaDAO.close();
    }
    private void guardarImagenes(long idArticulo) {
        if (idArticulo <= 0) return;

        imagenDAO.open();

        // Si hay imágenes previas, las eliminamos para evitar duplicados
        try {
            imagenDAO.eliminarImagenesPorItem((int) idArticulo, "consola");
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Guardar todas las imágenes seleccionadas
        if (listaUrisImagenes != null && !listaUrisImagenes.isEmpty()) {
            for (Uri uri : listaUrisImagenes) {
                if (uri == null) continue;

                // Conservar las imágenes que ya viven en el almacenamiento interno
                if ("file".equals(uri.getScheme())) {
                    String path = uri.getPath();
                    if (path != null && path.startsWith(getFilesDir().getAbsolutePath())) {
                        Imagen imagen = new Imagen();
                        imagen.setIdItem((int) idArticulo);
                        imagen.setTipoItem("consola");
                        imagen.setRutaImagen(path);
                        imagenDAO.agregarImagen(imagen);
                        continue;
                    }
                }

                // Copiar nuevas imágenes (content://) al almacenamiento interno
                String fileName = "consola_" + System.currentTimeMillis() + "_" + (int) (Math.random() * 1000) + ".jpg";
                String rutaGuardada = saveImageToInternalStorage(uri, fileName);

                if (rutaGuardada != null) {
                    Imagen imagen = new Imagen();
                    imagen.setIdItem((int) idArticulo);
                    imagen.setTipoItem("consola");
                    imagen.setRutaImagen(rutaGuardada);
                    imagenDAO.agregarImagen(imagen);
                }
            }
        }

        imagenDAO.close();
    }
    
    private boolean validarCampos() {
        boolean valido = true;

        if (TextUtils.isEmpty(etNombre.getText())) {
            etNombre.setError("El nombre es obligatorio");
            valido = false;
        }

        if (TextUtils.isEmpty(actvTipo.getText())) {
            tilTipo.setError("El tipo es obligatorio");
            valido = false;
        } else {
            tilTipo.setError(null);
        }

        if (TextUtils.isEmpty(actvPlataforma.getText())) {
            tilPlataforma.setError("La plataforma es obligatoria");
            valido = false;
        } else {
            tilPlataforma.setError(null);
        }

        if (TextUtils.isEmpty(actvEstadoFisico.getText())) {
            tilEstadoFisico.setError("El estado físico es obligatorio");
            valido = false;
        } else {
            tilEstadoFisico.setError(null);
        }

        if (TextUtils.isEmpty(actvTipoEdicion.getText())) {
            tilTipoEdicion.setError("El tipo de edición es obligatorio");
            valido = false;
        } else {
            tilTipoEdicion.setError(null);
        }

        String anioStr = etAnioLanzamiento.getText() != null ? etAnioLanzamiento.getText().toString().trim() : "";
        if (!anioStr.isEmpty() && !esEnteroValido(anioStr)) {
            etAnioLanzamiento.setError("Ingrese un año válido");
            valido = false;
        } else {
            etAnioLanzamiento.setError(null);
        }

        String precioStr = etPrecioCompra.getText() != null ? etPrecioCompra.getText().toString().trim() : "";
        if (!precioStr.isEmpty() && !esDecimalValido(precioStr)) {
            etPrecioCompra.setError("Ingrese un precio válido");
            valido = false;
        } else {
            etPrecioCompra.setError(null);
        }

        String valorStr = etValorActual.getText() != null ? etValorActual.getText().toString().trim() : "";
        if (!valorStr.isEmpty() && !esDecimalValido(valorStr)) {
            etValorActual.setError("Ingrese un valor válido");
            valido = false;
        } else {
            etValorActual.setError(null);
        }

        if (rgFuncionalidadConsola != null
                && rgFuncionalidadConsola.getVisibility() == View.VISIBLE
                && rgFuncionalidadConsola.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Seleccione si funciona o no", Toast.LENGTH_SHORT).show();
            valido = false;
        }

        return valido;
    }

    private boolean esEnteroValido(String valor) {
        try {
            Integer.parseInt(valor);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean esDecimalValido(String valor) {
        try {
            Double.parseDouble(valor);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    private void eliminarConsola(long id) {
        consolaDAO.open();
        int filasEliminadas = consolaDAO.eliminarConsola((int) id);
        consolaDAO.close();
        
        if (filasEliminadas > 0) {
            Toast.makeText(this, "Consola eliminada correctamente", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Error al eliminar la consola", Toast.LENGTH_SHORT).show();
        }
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (consolaDAO != null) {
            consolaDAO.close();
        }
        if (plataformaDAO != null) {
            plataformaDAO.close();
        }
    }
    private String saveImageToInternalStorage(Uri imageUri, String fileName) {
        if (imageUri == null) return null;
        InputStream is = null;
        OutputStream os = null;
        try {
            is = getContentResolver().openInputStream(imageUri);
            if (is == null) return null;

            File directory = new File(getFilesDir(), "images");
            if (!directory.exists()) {
                directory.mkdirs();
            }

            File imageFile = new File(directory, fileName);
            os = new FileOutputStream(imageFile);

            byte[] buffer = new byte[4096];
            int read;
            while ((read = is.read(buffer)) != -1) {
                os.write(buffer, 0, read);
            }
            os.flush();

            return imageFile.getAbsolutePath(); // devuelve la ruta absoluta guardada en BD
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            try { if (is != null) is.close(); } catch (IOException ignored) {}
            try { if (os != null) os.close(); } catch (IOException ignored) {}
        }
    }
}
