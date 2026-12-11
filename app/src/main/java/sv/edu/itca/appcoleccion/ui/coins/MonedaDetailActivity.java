package sv.edu.itca.appcoleccion.ui.coins;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import sv.edu.itca.appcoleccion.ImageThumbAdapter;
import sv.edu.itca.appcoleccion.R;
import sv.edu.itca.appcoleccion.database.dao.ImagenDAO;
import sv.edu.itca.appcoleccion.database.dao.MonedaDAO;
import sv.edu.itca.appcoleccion.models.Imagen;
import sv.edu.itca.appcoleccion.models.Moneda;

public class MonedaDetailActivity extends AppCompatActivity {

    public static final String EXTRA_MONEDA_ID = "moneda_id";
    private int monedaId = -1;

    private MonedaDAO monedaDAO;
    private ImagenDAO imagenDAO;

    private ImageView ivImagenPrincipal;
    private androidx.recyclerview.widget.RecyclerView rvImagenesDetalle;
    private ImageThumbAdapter thumbAdapter;
    private String currentMainImageRuta = null;

    private TextView tvTitulo, tvPais, tvAnio, tvDen, tvMat, tvCeca, tvEstado, tvValor, tvNotas;
    private MaterialButton btnEditar, btnEliminar;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_moneda_detail);

        if (getIntent() != null && getIntent().hasExtra(EXTRA_MONEDA_ID)) {
            monedaId = getIntent().getIntExtra(EXTRA_MONEDA_ID, -1);
        }
        android.util.Log.d("MonedaDetail", "onCreate -> received EXTRA_MONEDA_ID = " + monedaId);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        ivImagenPrincipal = findViewById(R.id.ivImagenPrincipalMoneda);
        rvImagenesDetalle = findViewById(R.id.rvImagenesDetalleMoneda);

        tvTitulo = findViewById(R.id.tvTituloDetalleMoneda);
        tvPais = findViewById(R.id.tvPaisDetalle);
        tvAnio = findViewById(R.id.tvAnioAcunacionDetalle);
        tvDen = findViewById(R.id.tvDenominacionDetalle);
        tvMat = findViewById(R.id.tvMaterialDetalle);
        tvCeca = findViewById(R.id.tvCecaDetalle);
        tvEstado = findViewById(R.id.tvEstadoFisicoDetalle);
        tvValor = findViewById(R.id.tvValorEstimadoDetalle);
        tvNotas = findViewById(R.id.tvNotasDetalleMoneda);

        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);

        monedaDAO = new MonedaDAO(this);
        imagenDAO = new ImagenDAO(this);

        // Setup thumb RecyclerView and adapter
        if (rvImagenesDetalle == null) {
            android.util.Log.e("MonedaDetail", "rvImagenesDetalle is null - check layout id");
        } else {
            rvImagenesDetalle.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        }
        thumbAdapter = new ImageThumbAdapter(this, new ArrayList<>());
        if (rvImagenesDetalle != null) rvImagenesDetalle.setAdapter(thumbAdapter);

        // assign listener so thumbnail clicks call setMainImage
        thumbAdapter.setListener(ruta -> {
            android.util.Log.d("MonedaDetail", "thumb clicked ruta=" + ruta);
            setMainImage(ruta);
        });

        // iv principal click -> fullscreen
        if (ivImagenPrincipal != null) {
            ivImagenPrincipal.setOnClickListener(v -> {
                if (currentMainImageRuta == null || currentMainImageRuta.isEmpty()) return;
                Intent it = new Intent(MonedaDetailActivity.this, sv.edu.itca.appcoleccion.FullscreenImageActivity.class);
                it.putExtra("image_uri", currentMainImageRuta);
                startActivity(it);
            });
        } else {
            android.util.Log.e("MonedaDetail", "ivImagenPrincipalMoneda is null - check layout id");
        }

        if (monedaId == -1) {
            android.util.Log.d("MonedaDetail", "No EXTRA_MONEDA_ID in intent");
        }

        btnEditar.setOnClickListener(v -> {
            if (monedaId != -1) {
                Intent i = new Intent(MonedaDetailActivity.this, sv.edu.itca.appcoleccion.ui.coins.MonedaFormActivity.class);
                i.putExtra(sv.edu.itca.appcoleccion.ui.coins.MonedaFormActivity.EXTRA_MONEDA_ID, monedaId);
                startActivityForResult(i, 1001);
            }
        });

        btnEliminar.setOnClickListener(v -> {
            new AlertDialog.Builder(MonedaDetailActivity.this)
                    .setTitle(R.string.confirmar_eliminar)
                    .setMessage(R.string.confirmar_eliminar_moneda)
                    .setPositiveButton(R.string.eliminar, (dialog, which) -> {
                        monedaDAO.open();
                        int rows = monedaDAO.eliminarMoneda((int) monedaId);
                        monedaDAO.close();
                        if (rows > 0) {
                            setResult(RESULT_OK);
                            finish();
                        } else {
                            new AlertDialog.Builder(MonedaDetailActivity.this)
                                    .setMessage(R.string.error_eliminar)
                                    .setPositiveButton(android.R.string.ok, null)
                                    .show();
                        }
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        });

        loadMoneda();
    }

    private void loadMoneda() {
        android.util.Log.d("MonedaDetail", "loadMoneda start for id=" + monedaId);
        if (monedaId == -1) {
            android.util.Log.w("MonedaDetail", "monedaId == -1 -> nothing to load");
            return;
        }

        monedaDAO.open();
        Moneda m = monedaDAO.obtenerMoneda((int) monedaId);
        monedaDAO.close();

        android.util.Log.d("MonedaDetail", "Moneda loaded? " + (m != null));

        if (m == null) {
            // If m == null it's almost always DB/schema issue. Log and return.
            android.util.Log.e("MonedaDetail", "La moneda es null. Revisa la base de datos o el schema.");
            return;
        }

        // llenar campos
        try {
            tvTitulo.setText(m.getTitulo() != null ? m.getTitulo() : "");
            tvPais.setText(m.getPaisOrigen() != null ? m.getPaisOrigen() : "");
            tvAnio.setText(m.getAnioAcunacion() != null ? String.valueOf(m.getAnioAcunacion()) : "N/A");
            tvDen.setText(m.getDenominacion() != null ? m.getDenominacion() : "");
            tvMat.setText(m.getMaterial() != null ? m.getMaterial() : "");
            tvCeca.setText(m.getCeca() != null && !m.getCeca().isEmpty() ? m.getCeca() : "-");
            tvEstado.setText(m.getEstadoConservacion() != null ? m.getEstadoConservacion() : "");
            tvNotas.setText(m.getNotas() != null && !m.getNotas().isEmpty() ? m.getNotas() : "-");

            if (m.getValorEstimado() != null && m.getValorEstimado() > 0) {
                java.text.NumberFormat nf = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("es", "SV"));
                nf.setMaximumFractionDigits(2);
                nf.setMinimumFractionDigits(2);
                tvValor.setText(nf.format(m.getValorEstimado()));
            } else {
                tvValor.setText("N/A");
            }
        } catch (Exception e) {
            android.util.Log.e("MonedaDetail", "Error al setear textos: ", e);
        }

        // cargar imágenes asociadas desde ImagenDAO
        imagenDAO.open();
        List<Imagen> imagenes = imagenDAO.obtenerImagenesPorItem((int) monedaId, "moneda");
        imagenDAO.close();

        android.util.Log.d("MonedaDetail", "imagenes obtenidas count=" + (imagenes == null ? "null" : imagenes.size()));

        // asignar main image como en ConsolaDetail (robusto)
        if (imagenes != null && !imagenes.isEmpty()) {
            String ruta = imagenes.get(0).getRutaImagen();
            android.util.Log.d("MonedaDetail", "ruta principal encontrada=" + ruta);
            if (ruta != null && !ruta.isEmpty()) {
                try {
                    Uri uri = null;
                    try { uri = Uri.parse(ruta); } catch (Exception ex) { uri = null; }

                    if (ruta.startsWith("/")) {
                        java.io.File file = new java.io.File(ruta);
                        if (file.exists()) {
                            Glide.with(this).load(file).placeholder(R.drawable.ic_placeholder).centerCrop().into(ivImagenPrincipal);
                            currentMainImageRuta = ruta;
                        } else {
                            android.util.Log.w("MonedaDetail", "Archivo no existe: " + ruta);
                            ivImagenPrincipal.setImageResource(R.drawable.ic_placeholder);
                            currentMainImageRuta = null;
                        }
                    } else if (uri != null && ("content".equals(uri.getScheme()) || "file".equals(uri.getScheme()) || uri.getScheme() == null)) {
                        Glide.with(this).load(uri).placeholder(R.drawable.ic_placeholder).centerCrop().into(ivImagenPrincipal);
                        currentMainImageRuta = ruta;
                    } else {
                        java.io.File f = new java.io.File(ruta);
                        if (f.exists()) {
                            Glide.with(this).load(f).placeholder(R.drawable.ic_placeholder).centerCrop().into(ivImagenPrincipal);
                            currentMainImageRuta = ruta;
                        } else {
                            android.util.Log.w("MonedaDetail", "No se pudo resolver ruta imagen: " + ruta);
                            ivImagenPrincipal.setImageResource(R.drawable.ic_placeholder);
                            currentMainImageRuta = null;
                        }
                    }
                } catch (Exception e) {
                    android.util.Log.e("MonedaDetail", "Error cargando imagen principal: " + ruta, e);
                    ivImagenPrincipal.setImageResource(R.drawable.ic_placeholder);
                    currentMainImageRuta = null;
                }
            } else {
                ivImagenPrincipal.setImageResource(R.drawable.ic_placeholder);
                currentMainImageRuta = null;
            }
        } else {
            ivImagenPrincipal.setImageResource(R.drawable.ic_placeholder);
            currentMainImageRuta = null;
        }

        List<String> rutas = new ArrayList<>();
        if (imagenes != null) {
            for (Imagen img : imagenes) {
                if (img != null && img.getRutaImagen() != null && !img.getRutaImagen().isEmpty()) rutas.add(img.getRutaImagen());
            }
        }
        thumbAdapter.updateData(rutas);
    }

    public void setMainImage(String ruta) {
        currentMainImageRuta = ruta;
        if (ivImagenPrincipal == null) return;

        if (ruta == null || ruta.isEmpty()) {
            ivImagenPrincipal.setImageResource(R.drawable.ic_placeholder);
            return;
        }

        try {
            Uri uri = Uri.parse(ruta);
            if (ruta.startsWith("/")) {
                java.io.File f = new java.io.File(ruta);
                if (f.exists()) {
                    Glide.with(this).load(f).placeholder(R.drawable.ic_placeholder).centerCrop().into(ivImagenPrincipal);
                    return;
                }
            }
            Glide.with(this).load(uri).placeholder(R.drawable.ic_placeholder).centerCrop().into(ivImagenPrincipal);
        } catch (Exception e) {
            android.util.Log.e("MonedaDetail", "Error setMainImage ruta=" + ruta, e);
            ivImagenPrincipal.setImageResource(R.drawable.ic_placeholder);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1001 && resultCode == RESULT_OK) {
            loadMoneda();
            setResult(RESULT_OK);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
