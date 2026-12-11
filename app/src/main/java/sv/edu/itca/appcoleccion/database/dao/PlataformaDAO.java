package sv.edu.itca.appcoleccion.database.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import sv.edu.itca.appcoleccion.database.DatabaseHelper;
import sv.edu.itca.appcoleccion.models.Plataforma;

public class PlataformaDAO {
    private SQLiteDatabase db;
    private DatabaseHelper dbHelper;

    public PlataformaDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public void open() {
        db = dbHelper.getWritableDatabase();
    }

    public void close() {
        dbHelper.close();
    }

    // Obtener todas las plataformas
    public List<Plataforma> obtenerTodasLasPlataformas() {
        List<Plataforma> plataformas = new ArrayList<>();
        
        String[] columns = {
                DatabaseHelper.KEY_ID,
                DatabaseHelper.KEY_NOMBRE,
                DatabaseHelper.KEY_FABRICANTE
        };

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_PLATAFORMAS,
                columns,
                null,
                null,
                null,
                null,
                DatabaseHelper.KEY_FABRICANTE + ", " + DatabaseHelper.KEY_NOMBRE
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Plataforma plataforma = new Plataforma();
                plataforma.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID)));
                plataforma.setNombre(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_NOMBRE)));
                plataforma.setFabricante(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_FABRICANTE)));
                
                plataformas.add(plataforma);
            } while (cursor.moveToNext());
            
            cursor.close();
        }
        
        return plataformas;
    }

    // Obtener plataformas por fabricante
    public List<Plataforma> obtenerPlataformasPorFabricante(String fabricante) {
        List<Plataforma> plataformas = new ArrayList<>();
        
        String[] columns = {
                DatabaseHelper.KEY_ID,
                DatabaseHelper.KEY_NOMBRE,
                DatabaseHelper.KEY_FABRICANTE
        };

        String selection = DatabaseHelper.KEY_FABRICANTE + " = ?";
        String[] selectionArgs = {fabricante};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_PLATAFORMAS,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseHelper.KEY_NOMBRE
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Plataforma plataforma = new Plataforma();
                plataforma.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID)));
                plataforma.setNombre(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_NOMBRE)));
                plataforma.setFabricante(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_FABRICANTE)));
                
                plataformas.add(plataforma);
            } while (cursor.moveToNext());
            
            cursor.close();
        }
        
        return plataformas;
    }

    // Obtener una plataforma por ID
    public Plataforma obtenerPlataforma(int id) {
        String[] columns = {
                DatabaseHelper.KEY_ID,
                DatabaseHelper.KEY_NOMBRE,
                DatabaseHelper.KEY_FABRICANTE
        };

        String selection = DatabaseHelper.KEY_ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_PLATAFORMAS,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            Plataforma plataforma = new Plataforma();
            plataforma.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID)));
            plataforma.setNombre(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_NOMBRE)));
            plataforma.setFabricante(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_FABRICANTE)));
            
            cursor.close();
            return plataforma;
        }
        
        if (cursor != null) {
            cursor.close();
        }
        
        return null;
    }

    // Obtener lista de fabricantes únicos
    public List<String> obtenerFabricantes() {
        List<String> fabricantes = new ArrayList<>();
        
        Cursor cursor = db.query(
                true, // distinct
                DatabaseHelper.TABLE_PLATAFORMAS,
                new String[]{DatabaseHelper.KEY_FABRICANTE},
                null,
                null,
                null,
                null,
                DatabaseHelper.KEY_FABRICANTE,
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                fabricantes.add(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_FABRICANTE)));
            } while (cursor.moveToNext());
            
            cursor.close();
        }
        
        return fabricantes;
    }
    public List<String> obtenerNombresDePlataformas() {
        List<String> nombres = new ArrayList<>();
        // La consulta SQL selecciona únicamente la columna del nombre.
        Cursor cursor = db.query(DatabaseHelper.TABLE_PLATAFORMAS,
                new String[]{DatabaseHelper.KEY_NOMBRE},
                null, null, null, null, DatabaseHelper.KEY_NOMBRE + " ASC"); // Ordena alfabéticamente

        if (cursor != null) {
            cursor.moveToFirst();
            while (!cursor.isAfterLast()) {
                // Obtiene el string de la columna del nombre (índice 0 de nuestra selección)
                nombres.add(cursor.getString(0));
                cursor.moveToNext();
            }
            // ¡Importante! Siempre cierra el cursor cuando termines de usarlo.
            cursor.close();
        }
        return nombres;
    }
}
