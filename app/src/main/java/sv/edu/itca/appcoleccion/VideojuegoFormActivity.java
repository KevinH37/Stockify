package sv.edu.itca.appcoleccion;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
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
import androidx.recyclerview.widget.LinearLayoutManager; // <-- Movida aquí
import androidx.recyclerview.widget.RecyclerView; // <-- Movida aquí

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

import sv.edu.itca.appcoleccion.database.dao.ImagenDAO;
import sv.edu.itca.appcoleccion.database.dao.PlataformaDAO;
import sv.edu.itca.appcoleccion.database.dao.VideojuegoDAO;
import sv.edu.itca.appcoleccion.models.Imagen; // <-- Movida aquí
import sv.edu.itca.appcoleccion.models.Plataforma;
import sv.edu.itca.appcoleccion.models.Videojuego;

public class VideojuegoFormActivity extends AppCompatActivity {

    public static final String EXTRA_VIDEOJUEGO_ID = "videojuego_id";
    private static final int PICK_IMAGES_REQUEST_CODE = 1;

    private ImagenDAO imagenDAO;
    private TextInputEditText etNombre, etAnioLanzamiento, etPrecioCompra, etValorActual, etFaltantes, etDanosVisibles, etNotas;
    private AutoCompleteTextView actvPlataforma, actvGenero, actvEstadoFisico, actvTipoEdicion;
    private CheckBox cbCompleto;
    private MaterialButton btnGuardar, btnEliminar, btnAgregarImagen;
    private RecyclerView rvImagenes;
    private ArrayList<Uri> listaUrisImagenes = new ArrayList<>();
    private TextInputLayout tilFaltantes, tilDanosVisibles;
    private TextInputLayout tilPlataforma, tilGenero, tilEstadoFisico, tilTipoEdicion;
    private RadioGroup rgFuncionalidad;
    private RadioButton rbSiFunc, rbNoFunc;

    private VideojuegoDAO videojuegoDAO;
    private PlataformaDAO plataformaDAO;
    private long videojuegoId = -1;
    private List<Plataforma> plataformas = new ArrayList<>();

    private final String[] generos = {
            "Acción", "Aventura", "Estrategia", "Rol", "Deportes", "Carreras",
            "Lucha", "Plataformas", "Puzzle", "Shooter", "Simulación", "Terror"
    };

    private final String[] estadosFisicos = {"Nuevo", "Usado", "Sellado"};
    private final String[] tiposEdicion = {"Estándar", "Edición Especial", "Edición Coleccionista", "Edición Limitada", "Edición de Lujo"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_videojuego_form);

        // Configurar botón de retroceso
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.nuevo_videojuego));
        }

        // Inicializar DAOs
        videojuegoDAO = new VideojuegoDAO(this);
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
        if (getIntent().hasExtra(EXTRA_VIDEOJUEGO_ID)) {
            videojuegoId = getIntent().getLongExtra(EXTRA_VIDEOJUEGO_ID, -1);
            if (videojuegoId != -1) {
                cargarVideojuego(videojuegoId);
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle(getString(R.string.editar_videojuego));
                }
                btnEliminar.setVisibility(View.VISIBLE);
            }
        }
    }

    private void initViews() {
        etNombre = findViewById(R.id.etNombre);
        actvPlataforma = findViewById(R.id.actvPlataforma);
        tilPlataforma = findViewById(R.id.tilPlataforma);
        etAnioLanzamiento = findViewById(R.id.etAnioLanzamiento);
        actvGenero = findViewById(R.id.actvGenero);
        tilGenero = findViewById(R.id.tilGenero);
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
        etNotas = findViewById(R.id.etNotas);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnEliminar = findViewById(R.id.btnEliminar);
        rvImagenes = findViewById(R.id.rvImagenes);
        btnAgregarImagen = findViewById(R.id.btnAgregarImagen);
        rgFuncionalidad = findViewById(R.id.rgFuncionalidad);
        rbSiFunc = findViewById(R.id.rbSiFunc);
        rbNoFunc = findViewById(R.id.rbNoFunc);
    }
    private void setupImagePicker() {
        rvImagenes.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        // Adaptador genérico simple para el RecyclerView
        RecyclerView.Adapter<RecyclerView.ViewHolder> adapter = new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            @NonNull
            @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull android.view.ViewGroup parent, int viewType) {
                View view = getLayoutInflater().inflate(R.layout.item_image_simple, parent, false);
                return new RecyclerView.ViewHolder(view) {};
            }

            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
                ImageView imageView = holder.itemView.findViewById(R.id.imageViewSimple);
                Uri imageUri = listaUrisImagenes.get(position);

                // Glide: permite content://, file://, etc. Añadimos placeholder y centerCrop
                try {
                    com.bumptech.glide.Glide.with(VideojuegoFormActivity.this)
                            .load(imageUri)
                            .placeholder(R.drawable.ic_placeholder)
                            .error(R.drawable.ic_placeholder)
                            .centerCrop()
                            .into(imageView);
                } catch (Exception e) {
                    imageView.setImageResource(R.drawable.ic_placeholder);
                }
            }

            @Override
            public int getItemCount() {
                return listaUrisImagenes.size();
            }
        };

        rvImagenes.setAdapter(adapter);
    }

    private void setupAutoCompleteAdapters() {
        // Configurar adaptadores para los AutoCompleteTextView
        ArrayAdapter<String> generosAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, generos);
        actvGenero.setAdapter(generosAdapter);

        ArrayAdapter<String> estadosFisicosAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, estadosFisicos);
        actvEstadoFisico.setAdapter(estadosFisicosAdapter);

        ArrayAdapter<String> tiposEdicionAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, tiposEdicion);
        actvTipoEdicion.setAdapter(tiposEdicionAdapter);
    }

    private void cargarPlataformas() {
        plataformaDAO.open(); // <-- ABRIR la conexión
        plataformas = plataformaDAO.obtenerTodasLasPlataformas();
        plataformaDAO.close(); // <-- CERRAR la conexión

        List<String> nombresPlataformas = new ArrayList<>();
        for (Plataforma plataforma : plataformas) {
            nombresPlataformas.add(plataforma.getNombre());
        }

        ArrayAdapter<String> plataformasAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, nombresPlataformas);
        actvPlataforma.setAdapter(plataformasAdapter);
    }

    private void cargarVideojuego(long id) {
        videojuegoDAO.open();
        Videojuego videojuego = videojuegoDAO.obtenerVideojuego((int) id);
        videojuegoDAO.close();

        if (videojuego != null) {
            etNombre.setText(videojuego.getNombre());
            etAnioLanzamiento.setText(String.valueOf(videojuego.getAnioLanzamiento()));
            actvGenero.setText(videojuego.getGenero(), false);
            actvEstadoFisico.setText(videojuego.getEstadoFisico(), false);
            actvTipoEdicion.setText(videojuego.getTipoEdicion(), false);
            etPrecioCompra.setText(String.valueOf(videojuego.getPrecioCompra()));
            etValorActual.setText(String.valueOf(videojuego.getValorActual()));
            cbCompleto.setChecked(videojuego.getCompleto() == 1);
            etFaltantes.setText(videojuego.getFaltantes());
            etDanosVisibles.setText(videojuego.getDanosVisibles());
            etNotas.setText(videojuego.getNotas());

            // Cargar el nombre de la plataforma
            plataformaDAO.open();
            Plataforma plataforma = plataformaDAO.obtenerPlataforma((int) videojuego.getIdPlataforma());
            plataformaDAO.close();

            if (plataforma != null) {
                actvPlataforma.setText(plataforma.getNombre(), false);
            }

            // Mostrar/ocultar campos según el estado físico
            actualizarVisibilidadCampos(actvEstadoFisico.getText().toString());
            // --- MARCAR RADIO DE FUNCIONALIDAD (SI/NO) SEGÚN VALOR GUARDADO ---
            String funcionalidadGuardada = videojuego.getFuncionalidad();
            if (funcionalidadGuardada != null) {
                String f = funcionalidadGuardada.trim().toLowerCase();
                if (f.equals("si") || f.equals("sí") || f.equals("yes")) {
                    rbSiFunc.setChecked(true);
                } else if (f.equals("no")) {
                    rbNoFunc.setChecked(true);
                } else {
                    // valor por defecto si está vacío/otro
                    rbSiFunc.setChecked(true);
                }
            } else {
                rbSiFunc.setChecked(true);
            }

            // --- CARGAR IMÁGENES EXISTENTES (para edición) ---
            imagenDAO.open();
            List<Imagen> imagenesGuardadas = imagenDAO.obtenerImagenesPorItem((int) id, "videojuego");
            imagenDAO.close();

            listaUrisImagenes.clear();
            if (imagenesGuardadas != null && !imagenesGuardadas.isEmpty()) {
                for (Imagen im : imagenesGuardadas) {
                    if (im == null) continue;
                    String ruta = im.getRutaImagen();
                    if (ruta == null || ruta.isEmpty()) continue;
                    java.io.File f = new java.io.File(ruta);
                    if (f.exists()) {
                        // convertimos path absoluto a Uri para que el adapter lo muestre
                        listaUrisImagenes.add(android.net.Uri.fromFile(f));
                    } else {
                        android.util.Log.w("VideojuegoFormActivity", "Archivo de imagen guardado no existe: " + ruta);
                    }
                }
                // Notificar al adapter del RecyclerView de imágenes
                if (rvImagenes.getAdapter() != null) {
                    rvImagenes.getAdapter().notifyDataSetChanged();
                }
            }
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
        btnGuardar.setOnClickListener(v -> guardarVideojuego());

        // Botón Eliminar
        btnEliminar.setOnClickListener(v -> {
            if (videojuegoId != -1) {
                eliminarVideojuego(videojuegoId);
            }
        });
        btnAgregarImagen.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT); // <- galería/chooser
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

            // ocultar funcionalidad (sellado = no aplica)
            if (rgFuncionalidad != null) rgFuncionalidad.setVisibility(View.GONE);
        } else {
            tilDanosVisibles.setVisibility(View.VISIBLE);
            cbCompleto.setEnabled(true);
            tilFaltantes.setVisibility(cbCompleto.isChecked() ? View.GONE : View.VISIBLE);

            // mostrar funcionalidad
            if (rgFuncionalidad != null) rgFuncionalidad.setVisibility(View.VISIBLE);
        }
    }

    private void guardarVideojuego() {
        if (!validarCampos()) return;

        String nombre = Objects.requireNonNull(etNombre.getText()).toString().trim();
        String nombrePlataforma = actvPlataforma.getText().toString().trim();
        int anioLanzamiento = Integer.parseInt(Objects.requireNonNull(etAnioLanzamiento.getText()).toString().trim());
        String genero = actvGenero.getText().toString().trim();
        String estadoFisico = actvEstadoFisico.getText().toString().trim();
        String tipoEdicion = actvTipoEdicion.getText().toString().trim();
        String precioStr = etPrecioCompra.getText() != null ? etPrecioCompra.getText().toString().trim() : "";
        String valorStr = etValorActual.getText() != null ? etValorActual.getText().toString().trim() : "";
        double precioCompra = precioStr.isEmpty() ? 0 : Double.parseDouble(precioStr);
        double valorActual = valorStr.isEmpty() ? 0 : Double.parseDouble(valorStr);
        int completo = cbCompleto.isChecked() ? 1 : 0;
        String faltantes = completo == 1 ? "" : Objects.requireNonNull(etFaltantes.getText()).toString().trim();
        String danosVisibles = "Sellado".equalsIgnoreCase(estadoFisico) ? "" : Objects.requireNonNull(etDanosVisibles.getText()).toString().trim();
        String notas = Objects.requireNonNull(etNotas.getText()).toString().trim();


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

        // --- LEER FUNCIONALIDAD (RadioGroup) ---
        String funcionalidad;
        int checkedId = rgFuncionalidad.getCheckedRadioButtonId();
        if (checkedId == R.id.rbSiFunc) {
            funcionalidad = "Si";
        } else if (checkedId == R.id.rbNoFunc) {
            funcionalidad = "No";
        } else {
            funcionalidad = "";
        }

        Videojuego videojuego = new Videojuego();
        videojuego.setNombre(nombre);
        videojuego.setIdPlataforma(idPlataforma);
        videojuego.setAnioLanzamiento(anioLanzamiento);
        videojuego.setGenero(genero);
        videojuego.setEstadoFisico(estadoFisico);
        videojuego.setTipoEdicion(tipoEdicion);
        videojuego.setPrecioCompra(precioCompra);
        videojuego.setValorActual(valorActual);
        videojuego.setCompleto(completo);
        videojuego.setFaltantes(faltantes);
        videojuego.setDanosVisibles(danosVisibles);
        videojuego.setNotas(notas);

        videojuego.setFuncionalidad(funcionalidad);

        videojuegoDAO.open();
        long resultadoId;
        if (videojuegoId == -1) {
            resultadoId = videojuegoDAO.agregarVideojuego(videojuego);
            if (resultadoId != -1) {
                guardarImagenes(resultadoId); // Guardar imágenes para el nuevo artículo
                Toast.makeText(this, "Videojuego agregado correctamente", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Error al agregar el videojuego", Toast.LENGTH_SHORT).show();
            }
        } else {
            videojuego.setId(videojuegoId);
            int filasAfectadas = videojuegoDAO.actualizarVideojuego(videojuego);
            if (filasAfectadas > 0) {
                guardarImagenes(videojuegoId); // Actualizar imágenes para el artículo existente
                Toast.makeText(this, "Videojuego actualizado correctamente", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Error al actualizar el videojuego", Toast.LENGTH_SHORT).show();
            }
        }
        videojuegoDAO.close();
    }

    private void guardarImagenes(long idArticulo) {
        if (idArticulo <= 0) return;

        imagenDAO.open();

        try {
            // Borramos las filas antiguas (seguimos con ese comportamiento)
            imagenDAO.eliminarImagenesPorItem((int) idArticulo, "videojuego");
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (listaUrisImagenes != null && !listaUrisImagenes.isEmpty()) {
            for (Uri uri : listaUrisImagenes) {
                if (uri == null) continue;

                // Si la uri es file:// y apunta a nuestro internal files/ -> insertar ruta tal cual
                if ("file".equals(uri.getScheme())) {
                    String path = uri.getPath();
                    if (path != null && path.startsWith(getFilesDir().getAbsolutePath())) {
                        Imagen imagen = new Imagen();
                        imagen.setIdItem((int) idArticulo);
                        imagen.setTipoItem("videojuego");
                        imagen.setRutaImagen(path);
                        imagenDAO.agregarImagen(imagen);
                        continue;
                    }
                }

                // Si es content:// u otro, copiamos a internal storage y guardamos la ruta nueva
                try {
                    String fileName = "videojuego_" + System.currentTimeMillis() + "_" + (int) (Math.random() * 1000) + ".jpg";
                    String rutaGuardada = saveImageToInternalStorage(uri, fileName);

                    if (rutaGuardada != null) {
                        Imagen imagen = new Imagen();
                        imagen.setIdItem((int) idArticulo);
                        imagen.setTipoItem("videojuego");
                        imagen.setRutaImagen(rutaGuardada);

                        imagenDAO.agregarImagen(imagen);
                    } else {
                        android.util.Log.w("VideojuegoFormActivity", "No se pudo guardar imagen desde uri: " + uri);
                    }
                } catch (Exception e) {
                    android.util.Log.e("VideojuegoFormActivity", "Error guardando imagen desde uri: " + uri, e);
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

        if (TextUtils.isEmpty(actvPlataforma.getText())) {
            tilPlataforma.setError("La plataforma es obligatoria");
            valido = false;
        } else {
            tilPlataforma.setError(null);
        }

        String anioStr = etAnioLanzamiento.getText() != null ? etAnioLanzamiento.getText().toString().trim() : "";
        if (anioStr.isEmpty()) {
            etAnioLanzamiento.setError("El año de lanzamiento es obligatorio");
            valido = false;
        } else if (!esEnteroValido(anioStr)) {
            etAnioLanzamiento.setError("Ingrese un año válido");
            valido = false;
        } else {
            etAnioLanzamiento.setError(null);
        }

        if (TextUtils.isEmpty(actvGenero.getText())) {
            tilGenero.setError("El género es obligatorio");
            valido = false;
        } else {
            tilGenero.setError(null);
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

    private void eliminarVideojuego(long id) {
        videojuegoDAO.open();
        int filasEliminadas = videojuegoDAO.eliminarVideojuego((int) id);
        videojuegoDAO.close();

        if (filasEliminadas > 0) {
            Toast.makeText(this, "Videojuego eliminado correctamente", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Error al eliminar el videojuego", Toast.LENGTH_SHORT).show();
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
        if (videojuegoDAO != null) {
            videojuegoDAO.close();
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

            return imageFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            try { if (is != null) is.close(); } catch (IOException ignored) {}
            try { if (os != null) os.close(); } catch (IOException ignored) {}
        }
    }
}
