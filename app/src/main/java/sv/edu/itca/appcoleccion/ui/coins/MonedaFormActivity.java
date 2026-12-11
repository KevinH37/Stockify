package sv.edu.itca.appcoleccion.ui.coins;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.*;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.*;

import java.io.*;
import java.util.*;

import sv.edu.itca.appcoleccion.R;
import sv.edu.itca.appcoleccion.database.dao.ImagenDAO;
import sv.edu.itca.appcoleccion.database.dao.MonedaDAO;
import sv.edu.itca.appcoleccion.models.Imagen;
import sv.edu.itca.appcoleccion.models.Moneda;

public class MonedaFormActivity extends AppCompatActivity {

    public static final String EXTRA_MONEDA_ID = "moneda_id";
    private static final int PICK_IMAGES = 101;

    private TextInputEditText etTitulo, etAnio, etDenominacion, etCeca, etValor, etNotas;
    private AutoCompleteTextView actvEstado, actvMaterial, actvPais;
    private TextInputLayout tilCeca, tilPais, tilMaterial, tilEstado;
    private MaterialButton btnGuardar, btnEliminar, btnAgregarImagen;
    private RecyclerView rvImagenes;

    private final ArrayList<Uri> imagenUris = new ArrayList<>();

    private MonedaDAO dao;
    private ImagenDAO imagenDAO;
    private int monedaId = -1;

    private final String[] estados = {"Sin Circular (SC)","Excelente (EBC)","Muy Buena (MBC)","Buena (BC)","Regular"};
    private final String[] paises = new String[]{
            "El Salvador","Guatemala","Honduras","Nicaragua","Costa Rica","Panamá",
            "México","Estados Unidos","Canadá","España","Argentina","Chile","Colombia",
            "Perú","Brasil","Uruguay","Paraguay","Ecuador","Bolivia","Venezuela"
    };

    private final String[] materiales = new String[]{
            "Cobre","Bronce","Níquel","Cupro-níquel","Aluminio","Zinc","Latón",
            "Acero inoxidable","Plata","Oro","Bimetálica","Polímero"
    };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.fragment_moneda_form);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.nueva_moneda));
        }

        dao = new MonedaDAO(this);
        imagenDAO = new ImagenDAO(this);

        initViews();
        setupEstadoAdapter();
        setupPaisAdapter();        // ← NUEVO
        setupMaterialAdapter();    // ← NUEVO
        setupImagePicker();
        setupListeners();

        if (getIntent().hasExtra(EXTRA_MONEDA_ID)) {
            monedaId = getIntent().getIntExtra(EXTRA_MONEDA_ID, -1);
            if (monedaId != -1) {
                cargarMoneda(monedaId);
                if (getSupportActionBar() != null) getSupportActionBar().setTitle(R.string.editar_moneda);
                btnEliminar.setVisibility(View.VISIBLE);
            }
        }
    }

    private void initViews() {
        etTitulo = findViewById(R.id.etTitulo);
        actvPais = findViewById(R.id.actvPais);
        etAnio = findViewById(R.id.etAnioAcunacion);
        etDenominacion = findViewById(R.id.etDenominacion);
        actvMaterial = findViewById(R.id.actvMaterial);
        etCeca = findViewById(R.id.etCeca);
        actvEstado = findViewById(R.id.actvEstadoConservacion);
        etValor = findViewById(R.id.etValorEstimado);
        etNotas = findViewById(R.id.etNotas);
        tilCeca = findViewById(R.id.tilCeca);
        tilPais = findViewById(R.id.tilPais);
        tilMaterial = findViewById(R.id.tilMaterial);
        tilEstado = findViewById(R.id.tilEstadoConservacion);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnEliminar = findViewById(R.id.btnEliminar);
        btnAgregarImagen = findViewById(R.id.btnAgregarImagen);
        rvImagenes = findViewById(R.id.rvImagenes);
    }

    private void setupEstadoAdapter() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, estados);
        actvEstado.setAdapter(adapter);
    }
    private void setupPaisAdapter() {
        ArrayAdapter<String> ad = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, paises);
        actvPais.setAdapter(ad);
        actvPais.setThreshold(0);
        actvPais.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) actvPais.showDropDown(); });
        actvPais.setOnClickListener(v -> actvPais.showDropDown());
    }

    private void setupMaterialAdapter() {
        ArrayAdapter<String> ad = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, materiales);
        actvMaterial.setAdapter(ad);
        actvMaterial.setThreshold(0);
        actvMaterial.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) actvMaterial.showDropDown(); });
        actvMaterial.setOnClickListener(v -> actvMaterial.showDropDown());
    }

    private void setupImagePicker() {
        rvImagenes.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        RecyclerView.Adapter<RecyclerView.ViewHolder> ad = new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            @NonNull @Override public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup p, int vtype) {
                View v = getLayoutInflater().inflate(R.layout.item_image_simple, p, false);
                return new RecyclerView.ViewHolder(v) {};
            }
            @Override public void onBindViewHolder(@NonNull RecyclerView.ViewHolder h, int pos) {
                ImageView img = h.itemView.findViewById(R.id.imageViewSimple);
                com.bumptech.glide.Glide.with(MonedaFormActivity.this).load(imagenUris.get(pos)).into(img);
            }
            @Override public int getItemCount() { return imagenUris.size(); }
        };
        rvImagenes.setAdapter(ad);
    }

    private void setupListeners() {
        btnAgregarImagen.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_GET_CONTENT);
            i.setType("image/*");
            i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(Intent.createChooser(i, getString(R.string.select_images)), PICK_IMAGES);
        });

        btnGuardar.setOnClickListener(v -> guardar());
        btnEliminar.setOnClickListener(v -> {
            if (monedaId != -1) eliminar((int) monedaId);
        });
    }

    @Override protected void onActivityResult(int req, int res, @Nullable Intent data) {
        super.onActivityResult(req, res, data);
        if (req == PICK_IMAGES && res == RESULT_OK && data != null) {
            if (data.getClipData() != null) {
                int count = data.getClipData().getItemCount();
                for (int i=0;i<count;i++) {
                    Uri u = data.getClipData().getItemAt(i).getUri();
                    if (u != null && !imagenUris.contains(u)) imagenUris.add(u);
                }
            } else if (data.getData() != null) {
                Uri u = data.getData();
                if (u != null && !imagenUris.contains(u)) imagenUris.add(u);
            }
            if (rvImagenes.getAdapter() != null) rvImagenes.getAdapter().notifyDataSetChanged();
        }
    }

    private boolean validar() {
        boolean ok = true;

        if (TextUtils.isEmpty(etTitulo.getText())) {
            etTitulo.setError(getString(R.string.obligatorio)); ok = false;
        }

        if (TextUtils.isEmpty(actvPais.getText())) {
            tilPais.setError(getString(R.string.obligatorio));
            ok = false;
        } else {
            tilPais.setError(null);
        }

        if (TextUtils.isEmpty(etDenominacion.getText())) {
            etDenominacion.setError(getString(R.string.obligatorio)); ok = false;
        }

        if (TextUtils.isEmpty(actvMaterial.getText())) {
            tilMaterial.setError(getString(R.string.obligatorio));
            ok = false;
        } else {
            tilMaterial.setError(null);
        }

        if (TextUtils.isEmpty(actvEstado.getText())) {
            tilEstado.setError(getString(R.string.obligatorio));
            ok = false;
        } else {
            tilEstado.setError(null);
        }

        String anioStr = etAnio.getText() != null ? etAnio.getText().toString().trim() : "";
        if (!anioStr.isEmpty() && !esEnteroValido(anioStr)) {
            etAnio.setError("Ingrese un año válido");
            ok = false;
        } else {
            etAnio.setError(null);
        }

        String valorStr = etValor.getText() != null ? etValor.getText().toString().trim() : "";
        if (!valorStr.isEmpty() && !esDecimalValido(valorStr)) {
            etValor.setError("Ingrese un valor válido");
            ok = false;
        } else {
            etValor.setError(null);
        }

        return ok;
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

    private void guardar() {
        if (!validar()) return;

        Moneda m = new Moneda();
        m.setTitulo(Objects.requireNonNull(etTitulo.getText()).toString().trim());
        m.setPaisOrigen(actvPais.getText() == null ? "" : actvPais.getText().toString().trim());
        String anioStr = (etAnio.getText()==null) ? "" : etAnio.getText().toString().trim();
        if (!anioStr.isEmpty()) m.setAnioAcunacion(Integer.parseInt(anioStr));
        m.setDenominacion(Objects.requireNonNull(etDenominacion.getText()).toString().trim());
        m.setMaterial(actvMaterial.getText() == null ? "" : actvMaterial.getText().toString().trim());
        m.setCeca(etCeca.getText()==null ? "" : etCeca.getText().toString().trim());
        m.setEstadoConservacion(actvEstado.getText().toString().trim());
        String valorStr = (etValor.getText()==null) ? "" : etValor.getText().toString().trim();
        if (!valorStr.isEmpty()) m.setValorEstimado(Double.parseDouble(valorStr));
        m.setNotas(etNotas.getText()==null ? "" : etNotas.getText().toString().trim());

        dao.open();
        long res;
        if (monedaId == -1) {
            res = dao.agregarMoneda(m);
            if (res != -1) {
                guardarImagenes(res);
                Toast.makeText(this, R.string.creado_ok, Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK); finish();
            } else Toast.makeText(this, R.string.error_crear, Toast.LENGTH_SHORT).show();
        } else {
            m.setId(monedaId);
            int rows = dao.actualizarMoneda(m);
            if (rows > 0) {
                guardarImagenes(monedaId);
                Toast.makeText(this, R.string.actualizado_ok, Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK); finish();
            } else Toast.makeText(this, R.string.error_actualizar, Toast.LENGTH_SHORT).show();
        }
        dao.close();
    }

    private void eliminar(int id) {
        dao.open();
        int rows = dao.eliminarMoneda(id);
        dao.close();
        if (rows > 0) {
            Toast.makeText(this, R.string.eliminado_ok, Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK); finish();
        } else {
            Toast.makeText(this, R.string.error_eliminar, Toast.LENGTH_SHORT).show();
        }
    }

    private void cargarMoneda(int id) {
        dao.open();
        Moneda m = dao.obtenerMoneda(id);
        dao.close();
        if (m == null) return;

        etTitulo.setText(m.getTitulo());
        actvPais.setText(m.getPaisOrigen(), false);
        if (m.getAnioAcunacion()!=null) etAnio.setText(String.valueOf(m.getAnioAcunacion()));
        etDenominacion.setText(m.getDenominacion());
        actvMaterial.setText(m.getMaterial(), false);
        if (m.getCeca()!=null) etCeca.setText(m.getCeca());
        actvEstado.setText(m.getEstadoConservacion(), false);
        if (m.getValorEstimado()!=null) etValor.setText(String.valueOf(m.getValorEstimado()));
        if (m.getNotas()!=null) etNotas.setText(m.getNotas());
        try {
            imagenDAO.open();
            List<Imagen> imgs = imagenDAO.obtenerImagenesPorItem(id, "moneda");
            imagenDAO.close();

            imagenUris.clear();
            if (imgs != null && !imgs.isEmpty()) {
                for (Imagen img : imgs) {
                    if (img == null) continue;
                    String ruta = img.getRutaImagen();
                    if (ruta == null || ruta.trim().isEmpty()) continue;

                    Uri u;
                    // si guardaste rutas absolutas ("/storage/...") úsalas como file URIs
                    if (ruta.startsWith("/")) {
                        java.io.File f = new java.io.File(ruta);
                        if (f.exists()) u = Uri.fromFile(f);
                        else u = Uri.parse(ruta); // fallback
                    } else {
                        u = Uri.parse(ruta);
                    }
                    imagenUris.add(u);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (imagenDAO != null) imagenDAO.close(); } catch (Exception ignore) {}
        }

// Notificar al adapter del RecyclerView (si ya fue inicializado)
        if (rvImagenes.getAdapter() != null) rvImagenes.getAdapter().notifyDataSetChanged();
    }

    private void guardarImagenes(long idItem) {
        if (idItem <= 0 || imagenUris.isEmpty()) return;
        imagenDAO.open();
        try { imagenDAO.eliminarImagenesPorItem((int) idItem, "moneda"); } catch (Exception ignore) {}
        for (Uri u : imagenUris) {
            if (u == null) continue;

            if ("file".equals(u.getScheme())) {
                String path = u.getPath();
                if (path != null && path.startsWith(getFilesDir().getAbsolutePath())) {
                    Imagen img = new Imagen();
                    img.setIdItem((int) idItem);
                    img.setTipoItem("moneda");
                    img.setRutaImagen(path);
                    imagenDAO.agregarImagen(img);
                    continue;
                }
            }

            String fileName = "moneda_" + System.currentTimeMillis() + "_" + (int)(Math.random()*1000) + ".jpg";
            String ruta = saveImageToInternal(u, fileName);
            if (ruta != null) {
                Imagen img = new Imagen();
                img.setIdItem((int) idItem);
                img.setTipoItem("moneda");
                img.setRutaImagen(ruta);
                imagenDAO.agregarImagen(img);
            }
        }
        imagenDAO.close();
    }

    private String saveImageToInternal(Uri uri, String fileName) {
        if (uri == null) return null;
        InputStream is = null; OutputStream os = null;
        try {
            is = getContentResolver().openInputStream(uri);
            if (is == null) return null;
            File dir = new File(getFilesDir(), "images");
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, fileName);
            os = new FileOutputStream(out);
            byte[] buf = new byte[4096]; int read;
            while ((read = is.read(buf)) != -1) os.write(buf, 0, read);
            os.flush();
            return out.getAbsolutePath();
        } catch (Exception e) { e.printStackTrace(); return null; }
        finally {
            try { if (is!=null) is.close(); } catch (IOException ignored) {}
            try { if (os!=null) os.close(); } catch (IOException ignored) {}
        }
    }

    @Override public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId()==android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
