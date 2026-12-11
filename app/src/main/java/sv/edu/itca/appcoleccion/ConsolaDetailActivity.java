package sv.edu.itca.appcoleccion;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.chip.Chip;
import com.google.android.material.button.MaterialButton;

import java.util.List;

import sv.edu.itca.appcoleccion.R;
import sv.edu.itca.appcoleccion.database.dao.ConsolaDAO;
import sv.edu.itca.appcoleccion.database.dao.ImagenDAO;
import sv.edu.itca.appcoleccion.database.dao.PlataformaDAO;
import sv.edu.itca.appcoleccion.models.Consola;
import sv.edu.itca.appcoleccion.models.Imagen;
import sv.edu.itca.appcoleccion.models.Plataforma;

public class ConsolaDetailActivity extends AppCompatActivity {

    public static final String EXTRA_CONSOLA_ID = "consola_id_detail";

    private long consolaId = -1;
    private ConsolaDAO consolaDAO;
    private PlataformaDAO plataformaDAO;
    private ImagenDAO imagenDAO;
    private androidx.recyclerview.widget.RecyclerView rvImagenesDetalle;
    private ImageThumbAdapter thumbAdapter;

    private ImageView ivImagenPrincipal;
    private String currentMainImageRuta = null;
    private TextView tvNombre, tvTipo, tvPlataforma, tvEstadoFisico, tvTipoEdicion, tvFuncionalidad, tvValorActual, tvNotas, tvModelo, tvPrecioCompra, tvAnio, tvFaltantes, tvDanos;
    private Chip chipEstado;
    private MaterialButton btnEditar, btnEliminar;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consola_detail);

        // toolbar back
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        ivImagenPrincipal = findViewById(R.id.ivImagenPrincipal);
        ivImagenPrincipal.setOnClickListener(v -> {
            if (currentMainImageRuta == null || currentMainImageRuta.isEmpty()) return;
            Intent it = new Intent(ConsolaDetailActivity.this, FullscreenImageActivity.class);
            it.putExtra("image_uri", currentMainImageRuta);
            startActivity(it);
        });
        tvNombre = findViewById(R.id.tvNombreDetalle);
        tvTipo = findViewById(R.id.tvTipoDetalle);
        tvPlataforma = findViewById(R.id.tvPlataformaDetalle);
        tvEstadoFisico = findViewById(R.id.tvEstadoFisicoDetalle);
        tvTipoEdicion = findViewById(R.id.tvTipoEdicionDetalle);
        tvFuncionalidad = findViewById(R.id.tvFuncionalidadDetalle);
        tvValorActual = findViewById(R.id.tvValorActualDetalle);
        tvNotas = findViewById(R.id.tvNotasDetalle);
        chipEstado = findViewById(R.id.chipEstadoDetalle);
        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);
        tvModelo = findViewById(R.id.tvModeloDetalle);
        tvPrecioCompra = findViewById(R.id.tvPrecioCompraDetalle);
        tvAnio = findViewById(R.id.tvAnioDetalle);
        tvFaltantes = findViewById(R.id.tvFaltantesDetalle);
        tvDanos = findViewById(R.id.tvDanosDetalle);

        // Inicializar RecyclerView de miniaturas
        rvImagenesDetalle = findViewById(R.id.rvImagenesDetalle);
        rvImagenesDetalle.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this, androidx.recyclerview.widget.LinearLayoutManager.HORIZONTAL, false));
        // Inicializar adapter con lista vacía (evita nulls)
        thumbAdapter = new ImageThumbAdapter(this, new java.util.ArrayList<>());
        rvImagenesDetalle.setAdapter(thumbAdapter);

        consolaDAO = new ConsolaDAO(this);
        plataformaDAO = new PlataformaDAO(this);
        imagenDAO = new ImagenDAO(this);

        // obtener id desde intent
        if (getIntent() != null && getIntent().hasExtra(EXTRA_CONSOLA_ID)) {
            consolaId = getIntent().getLongExtra(EXTRA_CONSOLA_ID, -1);
        }

        // cargar datos
        loadConsola();

        // editar
        btnEditar.setOnClickListener(v -> {
            if (consolaId != -1) {
                Intent i = new Intent(ConsolaDetailActivity.this, sv.edu.itca.appcoleccion.ui.consolas.ConsolaFormActivity.class);
                i.putExtra(sv.edu.itca.appcoleccion.ui.consolas.ConsolaFormActivity.EXTRA_CONSOLA_ID, consolaId);
                startActivityForResult(i, 1001); // requestCode para refrescar luego
            }
        });

        // eliminar con confirmación
        btnEliminar.setOnClickListener(v -> {
            new AlertDialog.Builder(ConsolaDetailActivity.this)
                    .setTitle(R.string.confirmar_eliminar)
                    .setMessage(R.string.confirmar_eliminar_consola)
                    .setPositiveButton(R.string.eliminar, (dialog, which) -> {
                        consolaDAO.open();
                        int rows = consolaDAO.eliminarConsola((int) consolaId);
                        consolaDAO.close();
                        if (rows > 0) {
                            setResult(RESULT_OK);
                            finish();
                        } else {
                            // mostrar error
                            new AlertDialog.Builder(ConsolaDetailActivity.this)
                                    .setMessage(R.string.error_eliminar)
                                    .setPositiveButton(android.R.string.ok, null)
                                    .show();
                        }
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        });
    }

    private void loadConsola() {
        if (consolaId == -1) return;

        consolaDAO.open();
        Consola consola = consolaDAO.obtenerConsola((int) consolaId);
        consolaDAO.close();

        if (consola == null) return;

        tvNombre.setText(consola.getNombre());
        tvTipo.setText(consola.getTipo() != null ? consola.getTipo() : "");
        tvEstadoFisico.setText(consola.getEstadoFisico() != null ? consola.getEstadoFisico() : "");
        tvTipoEdicion.setText(consola.getTipoEdicion() != null ? consola.getTipoEdicion() : "");
        tvFuncionalidad.setText(consola.getFuncionalidad() != null ? consola.getFuncionalidad() : "");
        tvNotas.setText(consola.getNotas() != null ? consola.getNotas() : "");
        tvModelo.setText(consola.getModelo() != null ? consola.getModelo() : "");

// Moneda para precio de compra (igual que valor actual)
        java.text.NumberFormat nfMoney = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("es", "SV"));
        nfMoney.setMaximumFractionDigits(2);
        nfMoney.setMinimumFractionDigits(2);
        tvPrecioCompra.setText(consola.getPrecioCompra() > 0 ? nfMoney.format(consola.getPrecioCompra()) : "N/A");

// Año de lanzamiento
        tvAnio.setText(consola.getAnioLanzamiento() > 0 ? String.valueOf(consola.getAnioLanzamiento()) : "N/A");

// Faltantes / Daños visibles
        tvFaltantes.setText(consola.getFaltantes() != null ? consola.getFaltantes() : "");
        tvDanos.setText(consola.getDanosVisibles() != null ? consola.getDanosVisibles() : "");

        // Plataforma
        if (consola.getIdPlataforma() != null && consola.getIdPlataforma() > 0) {
            plataformaDAO.open();
            Plataforma p = plataformaDAO.obtenerPlataforma(consola.getIdPlataforma().intValue());
            plataformaDAO.close();
            if (p != null) tvPlataforma.setText(p.getNombre());
            else tvPlataforma.setText(R.string.plataforma_desconocida);
        } else {
            tvPlataforma.setText(R.string.plataforma_desconocida);
        }

        // Chip estado
        if (consola.isCompleto()) {
            chipEstado.setText(R.string.completo);
            chipEstado.setChipBackgroundColorResource(R.color.green_500);
            chipEstado.setTextColor(getResources().getColor(R.color.white));
        } else {
            chipEstado.setText(R.string.incompleto);
            chipEstado.setChipBackgroundColorResource(R.color.red_500);
            chipEstado.setTextColor(getResources().getColor(R.color.white));
        }

        // valor actual
        if (consola.getValorActual() > 0) {
            java.text.NumberFormat nf = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("es", "SV"));
            nf.setMaximumFractionDigits(2);
            nf.setMinimumFractionDigits(2);
            tvValorActual.setText(nf.format(consola.getValorActual()));
        } else {
            tvValorActual.setText("N/A");
        }

        // cargar primera imagen (robusto y con logs)
        imagenDAO.open();
        List<Imagen> imagenes = imagenDAO.obtenerImagenesPorItem((int) consolaId, "consola");
        imagenDAO.close();

        // DEBUG: listar rutas encontradas
        if (imagenes == null) {
            android.util.Log.d("ConsolaDetail", "imagenes == null para id " + consolaId);
        } else {
            android.util.Log.d("ConsolaDetail", "imagenes.size=" + imagenes.size() + " para id " + consolaId);
            for (int i = 0; i < imagenes.size(); i++) {
                Imagen im = imagenes.get(i);
                android.util.Log.d("ConsolaDetail", "imagen[" + i + "] ruta='" + (im == null ? "null" : im.getRutaImagen()) + "'");
            }
        }

        if (imagenes != null && !imagenes.isEmpty()) {
            String ruta = imagenes.get(0).getRutaImagen();
            if (ruta != null && !ruta.isEmpty()) {
                android.util.Log.d("ConsolaDetail", "Ruta imagen encontrada: " + ruta);
                try {
                    Uri uri = null;
                    try {
                        uri = Uri.parse(ruta);
                    } catch (Exception ex) {
                        uri = null;
                    }

                    // Si la ruta empieza por "/" la tratamos como file path absoluto
                    if (ruta.startsWith("/")) {
                        java.io.File file = new java.io.File(ruta);
                        if (file.exists()) {
                            Glide.with(this)
                                    .load(file)
                                    .placeholder(R.drawable.ic_placeholder)
                                    .error(R.drawable.ic_placeholder)
                                    .centerCrop()
                                    .into(ivImagenPrincipal);
                        } else {
                            android.util.Log.w("ConsolaDetail", "Archivo no existe: " + ruta);
                            ivImagenPrincipal.setImageResource(R.drawable.ic_placeholder);
                        }
                    } else if (uri != null && ("content".equals(uri.getScheme()) || "file".equals(uri.getScheme()) || uri.getScheme() == null)) {
                        // content://, file:// o sin esquema
                        Glide.with(this)
                                .load(uri)
                                .placeholder(R.drawable.ic_placeholder)
                                .error(R.drawable.ic_placeholder)
                                .centerCrop()
                                .into(ivImagenPrincipal);
                    } else {
                        // Intentar como File por si guardaron una ruta relativa
                        java.io.File f = new java.io.File(ruta);
                        if (f.exists()) {
                            Glide.with(this)
                                    .load(f)
                                    .placeholder(R.drawable.ic_placeholder)
                                    .error(R.drawable.ic_placeholder)
                                    .centerCrop()
                                    .into(ivImagenPrincipal);
                        } else {
                            android.util.Log.w("ConsolaDetail", "No se pudo resolver ruta imagen: " + ruta);
                            ivImagenPrincipal.setImageResource(R.drawable.ic_placeholder);
                        }
                    }
                } catch (Exception e) {
                    android.util.Log.e("ConsolaDetail", "Error cargando imagen: " + ruta, e);
                    ivImagenPrincipal.setImageResource(R.drawable.ic_placeholder);
                }
            } else {
                ivImagenPrincipal.setImageResource(R.drawable.ic_placeholder);
            }
        } else {
            ivImagenPrincipal.setImageResource(R.drawable.ic_placeholder);
        }
        java.util.List<String> rutas = new java.util.ArrayList<>();
        if (imagenes != null && !imagenes.isEmpty()) {
            for (Imagen img : imagenes) {
                if (img != null && img.getRutaImagen() != null && !img.getRutaImagen().isEmpty()) {
                    rutas.add(img.getRutaImagen());
                }
            }
        }
        thumbAdapter.updateData(rutas);
    }

    public void setMainImage(String ruta) {
        currentMainImageRuta = ruta;
        ImageView ivPrincipal = findViewById(R.id.ivImagenPrincipal);
        if (ivPrincipal == null) return;

        if (ruta == null || ruta.isEmpty()) {
            ivPrincipal.setImageResource(R.drawable.ic_placeholder);
            return;
        }

        try {
            Uri uri = Uri.parse(ruta);

            // Si la ruta empieza por "/" (path absoluto), intentar con File
            if (ruta.startsWith("/")) {
                java.io.File f = new java.io.File(ruta);
                if (f.exists()) {
                    Glide.with(this)
                            .load(f)
                            .placeholder(R.drawable.ic_placeholder)
                            .error(R.drawable.ic_placeholder)
                            .centerCrop()
                            .into(ivPrincipal);
                    return;
                }
            }

            // Para content://, file:// o http(s)
            Glide.with(this)
                    .load(uri)
                    .placeholder(R.drawable.ic_placeholder)
                    .error(R.drawable.ic_placeholder)
                    .centerCrop()
                    .into(ivPrincipal);

        } catch (Exception e) {
            android.util.Log.e("ConsolaDetail", "Error cargando main image: " + ruta, e);
            ivPrincipal.setImageResource(R.drawable.ic_placeholder);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // refrescar si se edita
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1001 && resultCode == RESULT_OK) {
            // volver a cargar los datos
            loadConsola();
            setResult(RESULT_OK); // avisar a quien abrió que cambió
        }
    }
}
