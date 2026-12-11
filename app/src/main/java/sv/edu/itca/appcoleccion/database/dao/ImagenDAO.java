package sv.edu.itca.appcoleccion.database.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import sv.edu.itca.appcoleccion.database.DatabaseHelper;
import sv.edu.itca.appcoleccion.models.Imagen;

public class ImagenDAO {
    private SQLiteDatabase db;
    private DatabaseHelper dbHelper;

    public ImagenDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public void open() {
        db = dbHelper.getWritableDatabase();
    }

    public void close() {
        dbHelper.close();
    }

    // Insertar una nueva imagen
    public long agregarImagen(Imagen imagen) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.KEY_ID_ITEM, imagen.getIdItem());
        values.put(DatabaseHelper.KEY_TIPO_ITEM, imagen.getTipoItem());
        values.put(DatabaseHelper.KEY_RUTA_IMAGEN, imagen.getRutaImagen());

        return db.insert(DatabaseHelper.TABLE_IMAGENES, null, values);
    }

    // Obtener una imagen por su ID
    public Imagen obtenerImagen(int id) {
        String[] columns = {
                DatabaseHelper.KEY_ID,
                DatabaseHelper.KEY_ID_ITEM,
                DatabaseHelper.KEY_TIPO_ITEM,
                DatabaseHelper.KEY_RUTA_IMAGEN,
                DatabaseHelper.KEY_FECHA_CREACION
        };

        String selection = DatabaseHelper.KEY_ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_IMAGENES,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            Imagen imagen = cursorAImagen(cursor);
            cursor.close();
            return imagen;
        }
        
        if (cursor != null) {
            cursor.close();
        }
        
        return null;
    }

    // Obtener todas las imágenes de un ítem
    public List<Imagen> obtenerImagenesPorItem(int idItem, String tipoItem) {
        List<Imagen> imagenes = new ArrayList<>();
        
        String[] columns = {
                DatabaseHelper.KEY_ID,
                DatabaseHelper.KEY_RUTA_IMAGEN,
                DatabaseHelper.KEY_FECHA_CREACION
        };

        String selection = DatabaseHelper.KEY_ID_ITEM + " = ? AND " + 
                          DatabaseHelper.KEY_TIPO_ITEM + " = ?";
        String[] selectionArgs = {String.valueOf(idItem), tipoItem};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_IMAGENES,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseHelper.KEY_FECHA_CREACION + " DESC"
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Imagen imagen = new Imagen();
                imagen.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID)));
                imagen.setIdItem(idItem);
                imagen.setTipoItem(tipoItem);
                imagen.setRutaImagen(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_RUTA_IMAGEN)));
                
                imagenes.add(imagen);
            } while (cursor.moveToNext());
            
            cursor.close();
        }
        
        return imagenes;
    }

    // Eliminar una imagen
    public void eliminarImagen(int id) {
        db.delete(
                DatabaseHelper.TABLE_IMAGENES,
                DatabaseHelper.KEY_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // Eliminar todas las imágenes de un ítem
    public void eliminarImagenesPorItem(int idItem, String tipoItem) {
        db.delete(
                DatabaseHelper.TABLE_IMAGENES,
                DatabaseHelper.KEY_ID_ITEM + " = ? AND " + DatabaseHelper.KEY_TIPO_ITEM + " = ?",
                new String[]{String.valueOf(idItem), tipoItem}
        );
    }

    public int eliminarImagenesPorArticulo(long idItem, String tipoItem) {
        if (db == null || !db.isOpen()) {
            return 0; // O lanza una excepción, dependiendo de tu manejo de errores
        }

        String whereClause = DatabaseHelper.KEY_ID_ITEM + " = ? AND " + DatabaseHelper.KEY_TIPO_ITEM + " = ?";
        String[] whereArgs = { String.valueOf(idItem), tipoItem };

        return db.delete(DatabaseHelper.TABLE_IMAGENES, whereClause, whereArgs);
    }

    // Método auxiliar para convertir un cursor a un objeto Imagen
    private Imagen cursorAImagen(Cursor cursor) {
        Imagen imagen = new Imagen();
        imagen.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID)));
        imagen.setIdItem(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID_ITEM)));
        imagen.setTipoItem(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_TIPO_ITEM)));
        imagen.setRutaImagen(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_RUTA_IMAGEN)));
        
        return imagen;
    }
}
