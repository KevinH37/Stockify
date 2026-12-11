package sv.edu.itca.appcoleccion;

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
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.chip.Chip;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import sv.edu.itca.appcoleccion.database.dao.ImagenDAO;
import sv.edu.itca.appcoleccion.database.dao.PlataformaDAO;
import sv.edu.itca.appcoleccion.database.dao.VideojuegoDAO;
import sv.edu.itca.appcoleccion.models.Imagen;
import sv.edu.itca.appcoleccion.models.Plataforma;
import sv.edu.itca.appcoleccion.models.Videojuego;

public class VideojuegoDetailActivity extends AppCompatActivity {

    public static final String EXTRA_VIDEOJUEGO_ID = "videojuego_id_detail";
    private static final int REQ_EDIT = 2001;

    private long videojuegoId = -1;
    private VideojuegoDAO videojuegoDAO;
    private PlataformaDAO plataformaDAO;
    private ImagenDAO imagenDAO;

    private ImageView ivImagenPrincipal;
    private RecyclerView rvImagenesDetalle;
    private ImageThumbAdapter thumbAdapter;

    private TextView tvNombre, tvPlataforma, tvEstadoFisico, tvFuncionalidad, tvValorActual, tvNotas, tvAnio, tvGenero, tvTipoEdicion, tvPrecioCompra, tvFaltantes, tvDanos;
    private Chip chipEstado;
    private MaterialButton btnEditar, btnEliminar;

    private String currentMainImageRuta = null;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_videojuego_detail);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        ivImagenPrincipal = findViewById(R.id.ivImagenPrincipal);
        rvImagenesDetalle = findViewById(R.id.rvImagenesDetalle);
        rvImagenesDetalle.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        thumbAdapter = new ImageThumbAdapter(this, new ArrayList<>());
        rvImagenesDetalle.setAdapter(thumbAdapter);

        tvNombre = findViewById(R.id.tvNombreDetalle);
        tvPlataforma = findViewById(R.id.tvPlataformaDetalle);
        tvAnio = findViewById(R.id.tvAnioDetalle);
        tvGenero = findViewById(R.id.tvGeneroDetalle);
        tvTipoEdicion = findViewById(R.id.tvTipoEdicionDetalle);
        tvPrecioCompra = findViewById(R.id.tvPrecioCompraDetalle);
        tvFaltantes = findViewById(R.id.tvFaltantesDetalle);
        tvDanos = findViewById(R.id.tvDanosDetalle);
        tvEstadoFisico = findViewById(R.id.tvEstadoFisicoDetalle);
        tvFuncionalidad = findViewById(R.id.tvFuncionalidadDetalle);
        tvValorActual = findViewById(R.id.tvValorActualDetalle);
        tvNotas = findViewById(R.id.tvNotasDetalle);
        chipEstado = findViewById(R.id.chipEstadoDetalle);
        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);

        videojuegoDAO = new VideojuegoDAO(this);
        plataformaDAO = new PlataformaDAO(this);
        imagenDAO = new ImagenDAO(this);

        if (getIntent() != null && getIntent().hasExtra(EXTRA_VIDEOJUEGO_ID)) {
            videojuegoId = getIntent().getLongExtra(EXTRA_VIDEOJUEGO_ID, -1);
        }

        // click en imagen principal para pantalla full (usa FullscreenImageActivity si ya lo creaste)
        ivImagenPrincipal.setOnClickListener(v -> {
            if (currentMainImageRuta == null || currentMainImageRuta.isEmpty()) return;
            Intent it = new Intent(VideojuegoDetailActivity.this, FullscreenImageActivity.class);
            it.putExtra("image_uri", currentMainImageRuta);
            startActivity(it);
        });

        loadVideojuego();

        btnEditar.setOnClickListener(v -> {
            if (videojuegoId != -1) {
                Intent i = new Intent(VideojuegoDetailActivity.this, sv.edu.itca.appcoleccion.VideojuegoFormActivity.class);
                i.putExtra(sv.edu.itca.appcoleccion.VideojuegoFormActivity.EXTRA_VIDEOJUEGO_ID, videojuegoId);
                startActivityForResult(i, REQ_EDIT);
            }
        });

        btnEliminar.setOnClickListener(v -> {
            new AlertDialog.Builder(VideojuegoDetailActivity.this)
                    .setTitle(R.string.confirmar_eliminar)
                    .setMessage(R.string.confirmar_eliminar_videojuego)
                    .setPositiveButton(R.string.eliminar, (dialog, which) -> {
                        videojuegoDAO.open();
                        int rows = videojuegoDAO.eliminarVideojuego((int) videojuegoId);
                        videojuegoDAO.close();
                        if (rows > 0) {
                            setResult(RESULT_OK);
                            finish();
                        } else {
                            new AlertDialog.Builder(VideojuegoDetailActivity.this)
                                    .setMessage(R.string.error_eliminar)
                                    .setPositiveButton(android.R.string.ok, null)
                                    .show();
                        }
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        });
    }

    private void loadVideojuego() {
        if (videojuegoId == -1) return;

        videojuegoDAO.open();
        Videojuego vj = videojuegoDAO.obtenerVideojuego((int) videojuegoId);
        videojuegoDAO.close();
        if (vj == null) return;

        tvNombre.setText(vj.getNombre());
        tvEstadoFisico.setText(vj.getEstadoFisico() != null ? vj.getEstadoFisico() : "");
        String func = vj.getFuncionalidad() != null ? vj.getFuncionalidad().trim() : "";
        if (func.equalsIgnoreCase("si") || func.equalsIgnoreCase("sí")) {
            tvFuncionalidad.setText("Sí");
        } else if (func.equalsIgnoreCase("no")) {
            tvFuncionalidad.setText("No");
        } else {
            tvFuncionalidad.setText("");
        }
        tvNotas.setText(vj.getNotas() != null ? vj.getNotas() : "");

        if (vj.getIdPlataforma() > 0) {
            plataformaDAO.open();
            Plataforma p = plataformaDAO.obtenerPlataforma((int) vj.getIdPlataforma());
            plataformaDAO.close();
            if (p != null) tvPlataforma.setText(p.getNombre());
            else tvPlataforma.setText(R.string.plataforma_desconocida);
        } else {
            tvPlataforma.setText(R.string.plataforma_desconocida);
        }

        if (vj.isCompleto()) {
            chipEstado.setText(R.string.completo);
            chipEstado.setChipBackgroundColorResource(R.color.green_500);
            chipEstado.setTextColor(getResources().getColor(R.color.white));
        } else {
            chipEstado.setText(R.string.incompleto);
            chipEstado.setChipBackgroundColorResource(R.color.red_500);
            chipEstado.setTextColor(getResources().getColor(R.color.white));
        }

        if (vj.getValorActual() > 0) {
            java.text.NumberFormat nf = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("es", "SV"));
            nf.setMaximumFractionDigits(2);
            nf.setMinimumFractionDigits(2);
            tvValorActual.setText(nf.format(vj.getValorActual()));
        } else {
            tvValorActual.setText("N/A");
        }
        if (vj.getAnioLanzamiento() > 0) {
            tvAnio.setText(String.valueOf(vj.getAnioLanzamiento()));
        } else {
            tvAnio.setText("N/A");
        }

        tvGenero.setText(vj.getGenero() != null ? vj.getGenero() : "");
        tvTipoEdicion.setText(vj.getTipoEdicion() != null ? vj.getTipoEdicion() : "");

// Precio de compra: formatear en moneda como el valor actual
        if (vj.getPrecioCompra() > 0) {
            java.text.NumberFormat nf2 = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("es", "SV"));
            nf2.setMaximumFractionDigits(2);
            nf2.setMinimumFractionDigits(2);
            tvPrecioCompra.setText(nf2.format(vj.getPrecioCompra()));
        } else {
            tvPrecioCompra.setText("N/A");
        }

// Faltantes y daños visibles
        tvFaltantes.setText(vj.getFaltantes() != null ? vj.getFaltantes() : "");
        tvDanos.setText(vj.getDanosVisibles() != null ? vj.getDanosVisibles() : "");
// --- FIN: Mostrar campos adicionales ---

        imagenDAO.open();
        List<Imagen> imagenes = imagenDAO.obtenerImagenesPorItem((int) videojuegoId, "videojuego");
        imagenDAO.close();

        // cargar primera imagen a main
        if (imagenes != null && !imagenes.isEmpty()) {
            String ruta = imagenes.get(0).getRutaImagen();
            setMainImage(ruta);
        } else {
            ivImagenPrincipal.setImageResource(R.drawable.ic_placeholder);
        }

        // preparar lista de rutas y actualizar thumbs
        List<String> rutas = new ArrayList<>();
        if (imagenes != null) {
            for (Imagen im : imagenes) {
                if (im != null && im.getRutaImagen() != null && !im.getRutaImagen().isEmpty()) {
                    rutas.add(im.getRutaImagen());
                }
            }
        }
        thumbAdapter.updateData(rutas);
    }

    public void setMainImage(String ruta) {
        currentMainImageRuta = ruta;
        if (ruta == null || ruta.isEmpty()) {
            ivImagenPrincipal.setImageResource(R.drawable.ic_placeholder);
            return;
        }
        try {
            Uri uri = Uri.parse(ruta);
            if (ruta.startsWith("/")) {
                java.io.File f = new java.io.File(ruta);
                if (f.exists()) {
                    Glide.with(this).load(f).placeholder(R.drawable.ic_placeholder).error(R.drawable.ic_placeholder).centerCrop().into(ivImagenPrincipal);
                    return;
                }
            }
            Glide.with(this).load(uri).placeholder(R.drawable.ic_placeholder).error(R.drawable.ic_placeholder).centerCrop().into(ivImagenPrincipal);
        } catch (Exception e) {
            ivImagenPrincipal.setImageResource(R.drawable.ic_placeholder);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_EDIT && resultCode == RESULT_OK) {
            loadVideojuego();
            setResult(RESULT_OK);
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
}