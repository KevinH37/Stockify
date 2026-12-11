package sv.edu.itca.appcoleccion.database.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import sv.edu.itca.appcoleccion.database.DatabaseHelper;
import sv.edu.itca.appcoleccion.models.Moneda;

public class MonedaDAO {
    private SQLiteDatabase db;
    private final DatabaseHelper dbHelper;
    private final Context context;

    public MonedaDAO(Context ctx) {
        this.context = ctx;
        this.dbHelper = new DatabaseHelper(ctx);
    }

    public void open() { db = dbHelper.getWritableDatabase(); }
    public void close() { dbHelper.close(); }

    public long agregarMoneda(Moneda m) {
        ContentValues v = new ContentValues();
        v.put(DatabaseHelper.KEY_TITULO, m.getTitulo());
        v.put(DatabaseHelper.KEY_PAIS_ORIGEN, m.getPaisOrigen());
        if (m.getAnioAcunacion() != null) v.put(DatabaseHelper.KEY_ANIO_ACUNACION, m.getAnioAcunacion());
        v.put(DatabaseHelper.KEY_DENOMINACION, m.getDenominacion());
        v.put(DatabaseHelper.KEY_MATERIAL, m.getMaterial());
        if (m.getCeca() != null && !m.getCeca().trim().isEmpty()) v.put(DatabaseHelper.KEY_CECA, m.getCeca());
        v.put(DatabaseHelper.KEY_ESTADO_CONSERVACION, m.getEstadoConservacion());
        if (m.getValorEstimado() != null) v.put(DatabaseHelper.KEY_VALOR_ESTIMADO, m.getValorEstimado());
        if (m.getNotas() != null && !m.getNotas().trim().isEmpty()) v.put(DatabaseHelper.KEY_NOTA, m.getNotas());
        return db.insert(DatabaseHelper.TABLE_MONEDAS, null, v);
    }

    public int actualizarMoneda(Moneda m) {
        ContentValues v = new ContentValues();
        v.put(DatabaseHelper.KEY_TITULO, m.getTitulo());
        v.put(DatabaseHelper.KEY_PAIS_ORIGEN, m.getPaisOrigen());
        if (m.getAnioAcunacion() != null) v.put(DatabaseHelper.KEY_ANIO_ACUNACION, m.getAnioAcunacion());
        else v.putNull(DatabaseHelper.KEY_ANIO_ACUNACION);
        v.put(DatabaseHelper.KEY_DENOMINACION, m.getDenominacion());
        v.put(DatabaseHelper.KEY_MATERIAL, m.getMaterial());
        if (m.getCeca() != null && !m.getCeca().trim().isEmpty()) v.put(DatabaseHelper.KEY_CECA, m.getCeca());
        else v.putNull(DatabaseHelper.KEY_CECA);
        v.put(DatabaseHelper.KEY_ESTADO_CONSERVACION, m.getEstadoConservacion());
        if (m.getValorEstimado() != null) v.put(DatabaseHelper.KEY_VALOR_ESTIMADO, m.getValorEstimado());
        else v.putNull(DatabaseHelper.KEY_VALOR_ESTIMADO);
        if (m.getNotas() != null && !m.getNotas().trim().isEmpty()) v.put(DatabaseHelper.KEY_NOTA, m.getNotas());
        else v.putNull(DatabaseHelper.KEY_NOTA);

        return db.update(DatabaseHelper.TABLE_MONEDAS, v,
                DatabaseHelper.KEY_ID + "=?", new String[]{String.valueOf(m.getId())});
    }

    public int eliminarMoneda(int id) {
        // borra imágenes asociadas
        ImagenDAO imgDao = new ImagenDAO(context);
        imgDao.open();
        imgDao.eliminarImagenesPorItem(id, "moneda");
        imgDao.close();

        return db.delete(DatabaseHelper.TABLE_MONEDAS,
                DatabaseHelper.KEY_ID + "=?", new String[]{String.valueOf(id)});
    }

    public Moneda obtenerMoneda(int id) {
        String[] cols = {
                DatabaseHelper.KEY_ID,
                DatabaseHelper.KEY_TITULO,
                DatabaseHelper.KEY_PAIS_ORIGEN,
                DatabaseHelper.KEY_ANIO_ACUNACION,
                DatabaseHelper.KEY_DENOMINACION,
                DatabaseHelper.KEY_MATERIAL,
                DatabaseHelper.KEY_CECA,
                DatabaseHelper.KEY_ESTADO_CONSERVACION,
                DatabaseHelper.KEY_VALOR_ESTIMADO,
                DatabaseHelper.KEY_NOTA,
                DatabaseHelper.KEY_FECHA_CREACION
        };
        Cursor c = db.query(DatabaseHelper.TABLE_MONEDAS, cols,
                DatabaseHelper.KEY_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);
        if (c != null && c.moveToFirst()) {
            Moneda m = cursorAMoneda(c);
            c.close();
            return m;
        }
        if (c != null) c.close();
        return null;
    }

    public List<Moneda> obtenerTodasLasMonedas() {
        List<Moneda> res = new ArrayList<>();
        String[] cols = {
                DatabaseHelper.KEY_ID,
                DatabaseHelper.KEY_TITULO,
                DatabaseHelper.KEY_PAIS_ORIGEN,
                DatabaseHelper.KEY_ANIO_ACUNACION,
                DatabaseHelper.KEY_DENOMINACION,
                DatabaseHelper.KEY_MATERIAL,
                DatabaseHelper.KEY_CECA,
                DatabaseHelper.KEY_ESTADO_CONSERVACION,
                DatabaseHelper.KEY_VALOR_ESTIMADO,
                DatabaseHelper.KEY_NOTA,
                DatabaseHelper.KEY_FECHA_CREACION
        };
        Cursor c = db.query(DatabaseHelper.TABLE_MONEDAS, cols,
                null, null, null, null,
                DatabaseHelper.KEY_TITULO);
        if (c != null && c.moveToFirst()) {
            do { res.add(cursorAMoneda(c)); } while (c.moveToNext());
            c.close();
        }
        return res;
    }

    public List<Moneda> buscarMonedas(String q) {
        List<Moneda> res = new ArrayList<>();
        String[] cols = {
                DatabaseHelper.KEY_ID,
                DatabaseHelper.KEY_TITULO,
                DatabaseHelper.KEY_PAIS_ORIGEN,
                DatabaseHelper.KEY_ANIO_ACUNACION,
                DatabaseHelper.KEY_DENOMINACION,
                DatabaseHelper.KEY_MATERIAL,
                DatabaseHelper.KEY_CECA,
                DatabaseHelper.KEY_ESTADO_CONSERVACION,
                DatabaseHelper.KEY_VALOR_ESTIMADO,
                DatabaseHelper.KEY_NOTA,
                DatabaseHelper.KEY_FECHA_CREACION
        };
        Cursor c = db.query(DatabaseHelper.TABLE_MONEDAS, cols,
                DatabaseHelper.KEY_TITULO + " LIKE ? OR " + DatabaseHelper.KEY_PAIS_ORIGEN + " LIKE ?",
                new String[]{"%" + q + "%", "%" + q + "%"},
                null, null, DatabaseHelper.KEY_TITULO);
        if (c != null && c.moveToFirst()) {
            do { res.add(cursorAMoneda(c)); } while (c.moveToNext());
            c.close();
        }
        return res;
    }

    private int idx(Cursor c, String col) { return c.getColumnIndex(col); }

    private Moneda cursorAMoneda(Cursor c) {
        Moneda m = new Moneda();
        int i;

        if ((i = idx(c, DatabaseHelper.KEY_ID)) != -1) m.setId(c.getInt(i));
        if ((i = idx(c, DatabaseHelper.KEY_TITULO)) != -1) m.setTitulo(c.getString(i));
        if ((i = idx(c, DatabaseHelper.KEY_PAIS_ORIGEN)) != -1) m.setPaisOrigen(c.getString(i));
        if ((i = idx(c, DatabaseHelper.KEY_ANIO_ACUNACION)) != -1 && !c.isNull(i)) m.setAnioAcunacion(c.getInt(i));
        if ((i = idx(c, DatabaseHelper.KEY_DENOMINACION)) != -1) m.setDenominacion(c.getString(i));
        if ((i = idx(c, DatabaseHelper.KEY_MATERIAL)) != -1) m.setMaterial(c.getString(i));
        if ((i = idx(c, DatabaseHelper.KEY_CECA)) != -1 && !c.isNull(i)) m.setCeca(c.getString(i));
        if ((i = idx(c, DatabaseHelper.KEY_ESTADO_CONSERVACION)) != -1) m.setEstadoConservacion(c.getString(i));
        if ((i = idx(c, DatabaseHelper.KEY_VALOR_ESTIMADO)) != -1 && !c.isNull(i)) m.setValorEstimado(c.getDouble(i));
        if ((i = idx(c, DatabaseHelper.KEY_NOTA)) != -1 && !c.isNull(i)) m.setNotas(c.getString(i));
        return m;
    }
}
