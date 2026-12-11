package sv.edu.itca.appcoleccion.database.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import sv.edu.itca.appcoleccion.database.DatabaseHelper;
import sv.edu.itca.appcoleccion.models.Videojuego;

public class VideojuegoDAO {
    private SQLiteDatabase db;
    private DatabaseHelper dbHelper;
    private Context context;

    public VideojuegoDAO(Context context) {
        this.context = context;
        dbHelper = new DatabaseHelper(context);
    }

    public void open() {
        db = dbHelper.getWritableDatabase();
    }

    public void close() {
        dbHelper.close();
    }

    // Insertar un nuevo videojuego
    public long agregarVideojuego(Videojuego videojuego) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.KEY_NOMBRE, videojuego.getNombre());
        values.put(DatabaseHelper.KEY_ID_PLATAFORMA, videojuego.getIdPlataforma());
        values.put(DatabaseHelper.KEY_ESTADO_FISICO, videojuego.getEstadoFisico());
        
        if (videojuego.getEstadoFisico() != null && !videojuego.getEstadoFisico().equalsIgnoreCase("Sellado")) {
            values.put(DatabaseHelper.KEY_FUNCIONALIDAD, videojuego.getFuncionalidad());
            values.put(DatabaseHelper.KEY_DANOS_VISIBLES, videojuego.getDanosVisibles());
            values.put(DatabaseHelper.KEY_COMPLETO, videojuego.isCompleto() ? 1 : 0);
            
            if (!videojuego.isCompleto()) {
                values.put(DatabaseHelper.KEY_FALTANTES, videojuego.getFaltantes());
            }
        }
        
        values.put(DatabaseHelper.KEY_TIPO_EDICION, videojuego.getTipoEdicion());
        values.put(DatabaseHelper.KEY_PRECIO_COMPRA, videojuego.getPrecioCompra());
        values.put(DatabaseHelper.KEY_VALOR_ACTUAL, videojuego.getValorActual());
        values.put(DatabaseHelper.KEY_ANIO_LANZAMIENTO, videojuego.getAnioLanzamiento());
        values.put(DatabaseHelper.KEY_GENERO, videojuego.getGenero());
        values.put(DatabaseHelper.KEY_NOTA, videojuego.getNotas());

        return db.insert(DatabaseHelper.TABLE_VIDEOJUEGOS, null, values);
    }

    // Obtener un videojuego por su ID
    public Videojuego obtenerVideojuego(int id) {
        String[] columns = {
                DatabaseHelper.KEY_ID,
                DatabaseHelper.KEY_NOMBRE,
                DatabaseHelper.KEY_ID_PLATAFORMA,
                DatabaseHelper.KEY_ESTADO_FISICO,
                DatabaseHelper.KEY_FUNCIONALIDAD,
                DatabaseHelper.KEY_DANOS_VISIBLES,
                DatabaseHelper.KEY_COMPLETO,
                DatabaseHelper.KEY_FALTANTES,
                DatabaseHelper.KEY_TIPO_EDICION,
                DatabaseHelper.KEY_PRECIO_COMPRA,
                DatabaseHelper.KEY_VALOR_ACTUAL,
                DatabaseHelper.KEY_ANIO_LANZAMIENTO,
                DatabaseHelper.KEY_GENERO,
                DatabaseHelper.KEY_NOTA,
                DatabaseHelper.KEY_FECHA_CREACION
        };

        String selection = DatabaseHelper.KEY_ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_VIDEOJUEGOS,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            Videojuego videojuego = cursorAVideojuego(cursor);
            cursor.close();
            return videojuego;
        }
        
        if (cursor != null) {
            cursor.close();
        }
        
        return null;
    }

    // Obtener todos los videojuegos
    public List<Videojuego> obtenerTodosLosVideojuegos() {
        List<Videojuego> videojuegos = new ArrayList<>();

        String[] columns = {
                DatabaseHelper.KEY_ID,
                DatabaseHelper.KEY_NOMBRE,
                DatabaseHelper.KEY_ID_PLATAFORMA,
                DatabaseHelper.KEY_GENERO,          // <-- NUEVO
                DatabaseHelper.KEY_ESTADO_FISICO,
                DatabaseHelper.KEY_FUNCIONALIDAD,   // <-- NUEVO
                DatabaseHelper.KEY_TIPO_EDICION,
                DatabaseHelper.KEY_VALOR_ACTUAL,
                DatabaseHelper.KEY_COMPLETO
        };

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_VIDEOJUEGOS,
                columns,
                null,
                null,
                null,
                null,
                DatabaseHelper.KEY_NOMBRE
        );

        if (cursor != null && cursor.moveToFirst()) {
            // indices
            int idCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID);
            int nombreCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_NOMBRE);
            int idPlataformaCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID_PLATAFORMA);
            int generoCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_GENERO);                // <-- NUEVO
            int estadoFisicoCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ESTADO_FISICO);
            int funcionalidadCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_FUNCIONALIDAD); // <-- NUEVO
            int tipoEdicionCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_TIPO_EDICION);
            int valorActualCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_VALOR_ACTUAL);
            int completoCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_COMPLETO);

            do {
                Videojuego videojuego = new Videojuego();
                videojuego.setId(cursor.getInt(idCol));
                videojuego.setNombre(cursor.getString(nombreCol));

                if (!cursor.isNull(idPlataformaCol))
                    videojuego.setIdPlataforma(cursor.getLong(idPlataformaCol));

                if (!cursor.isNull(generoCol))                                         // <-- NUEVO
                    videojuego.setGenero(cursor.getString(generoCol));                 // <-- NUEVO

                if (!cursor.isNull(estadoFisicoCol))
                    videojuego.setEstadoFisico(cursor.getString(estadoFisicoCol));

                if (!cursor.isNull(funcionalidadCol))                                  // <-- NUEVO
                    videojuego.setFuncionalidad(cursor.getString(funcionalidadCol));   // <-- NUEVO

                if (!cursor.isNull(tipoEdicionCol))
                    videojuego.setTipoEdicion(cursor.getString(tipoEdicionCol));

                if (!cursor.isNull(valorActualCol))
                    videojuego.setValorActual(cursor.getDouble(valorActualCol));

                videojuego.setCompleto(cursor.getInt(completoCol));

                videojuegos.add(videojuego);
            } while (cursor.moveToNext());

            cursor.close();
        }

        return videojuegos;
    }


    // Obtener videojuegos por plataforma
    public List<Videojuego> obtenerVideojuegosPorPlataforma(int idPlataforma) {
        List<Videojuego> videojuegos = new ArrayList<>();

        String[] columns = {
                DatabaseHelper.KEY_ID,
                DatabaseHelper.KEY_NOMBRE,
                DatabaseHelper.KEY_ID_PLATAFORMA,   // <-- NUEVO
                DatabaseHelper.KEY_GENERO,          // <-- NUEVO
                DatabaseHelper.KEY_ESTADO_FISICO,
                DatabaseHelper.KEY_FUNCIONALIDAD,   // <-- NUEVO
                DatabaseHelper.KEY_TIPO_EDICION,
                DatabaseHelper.KEY_VALOR_ACTUAL,
                DatabaseHelper.KEY_COMPLETO
        };

        String selection = DatabaseHelper.KEY_ID_PLATAFORMA + " = ?";
        String[] selectionArgs = {String.valueOf(idPlataforma)};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_VIDEOJUEGOS,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseHelper.KEY_NOMBRE
        );

        if (cursor != null && cursor.moveToFirst()) {
            int idCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID);
            int nombreCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_NOMBRE);
            int idPlataformaCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID_PLATAFORMA); // <-- NUEVO
            int generoCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_GENERO);              // <-- NUEVO
            int estadoFisicoCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ESTADO_FISICO);
            int funcionalidadCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_FUNCIONALIDAD);// <-- NUEVO
            int tipoEdicionCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_TIPO_EDICION);
            int valorActualCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_VALOR_ACTUAL);
            int completoCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_COMPLETO);

            do {
                Videojuego videojuego = new Videojuego();
                videojuego.setId(cursor.getInt(idCol));
                videojuego.setNombre(cursor.getString(nombreCol));

                if (!cursor.isNull(idPlataformaCol))
                    videojuego.setIdPlataforma(cursor.getLong(idPlataformaCol));
                else
                    videojuego.setIdPlataforma(idPlataforma); // fallback

                if (!cursor.isNull(generoCol))
                    videojuego.setGenero(cursor.getString(generoCol));

                if (!cursor.isNull(estadoFisicoCol))
                    videojuego.setEstadoFisico(cursor.getString(estadoFisicoCol));

                if (!cursor.isNull(funcionalidadCol))
                    videojuego.setFuncionalidad(cursor.getString(funcionalidadCol));

                if (!cursor.isNull(tipoEdicionCol))
                    videojuego.setTipoEdicion(cursor.getString(tipoEdicionCol));

                if (!cursor.isNull(valorActualCol))
                    videojuego.setValorActual(cursor.getDouble(valorActualCol));

                videojuego.setCompleto(cursor.getInt(completoCol));

                videojuegos.add(videojuego);
            } while (cursor.moveToNext());

            cursor.close();
        }

        return videojuegos;
    }
    public List<String> obtenerGenerosUnicos() {
        List<String> generos = new ArrayList<>();
        Cursor c = db.rawQuery(
                "SELECT DISTINCT " + DatabaseHelper.KEY_GENERO + " FROM " + DatabaseHelper.TABLE_VIDEOJUEGOS +
                        " WHERE " + DatabaseHelper.KEY_GENERO + " IS NOT NULL AND " + DatabaseHelper.KEY_GENERO + " <> '' " +
                        " ORDER BY " + DatabaseHelper.KEY_GENERO + " COLLATE NOCASE ASC", null);
        if (c != null) {
            while (c.moveToNext()) {
                generos.add(c.getString(0));
            }
            c.close();
        }
        return generos;
    }

    // Actualizar un videojuego
    public int actualizarVideojuego(Videojuego videojuego) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.KEY_NOMBRE, videojuego.getNombre());
        values.put(DatabaseHelper.KEY_ID_PLATAFORMA, videojuego.getIdPlataforma());
        values.put(DatabaseHelper.KEY_ESTADO_FISICO, videojuego.getEstadoFisico());
        
        if (videojuego.getEstadoFisico() != null && !videojuego.getEstadoFisico().equalsIgnoreCase("Sellado")) {
            values.put(DatabaseHelper.KEY_FUNCIONALIDAD, videojuego.getFuncionalidad());
            values.put(DatabaseHelper.KEY_DANOS_VISIBLES, videojuego.getDanosVisibles());
            values.put(DatabaseHelper.KEY_COMPLETO, videojuego.isCompleto() ? 1 : 0);
            
            if (!videojuego.isCompleto()) {
                values.put(DatabaseHelper.KEY_FALTANTES, videojuego.getFaltantes());
            } else {
                values.putNull(DatabaseHelper.KEY_FALTANTES);
            }
        } else {
            values.putNull(DatabaseHelper.KEY_FUNCIONALIDAD);
            values.putNull(DatabaseHelper.KEY_DANOS_VISIBLES);
            values.put(DatabaseHelper.KEY_COMPLETO, 1);
            values.putNull(DatabaseHelper.KEY_FALTANTES);
        }
        
        values.put(DatabaseHelper.KEY_TIPO_EDICION, videojuego.getTipoEdicion());
        values.put(DatabaseHelper.KEY_PRECIO_COMPRA, videojuego.getPrecioCompra());
        values.put(DatabaseHelper.KEY_VALOR_ACTUAL, videojuego.getValorActual());
        values.put(DatabaseHelper.KEY_ANIO_LANZAMIENTO, videojuego.getAnioLanzamiento());
        values.put(DatabaseHelper.KEY_GENERO, videojuego.getGenero());
        values.put(DatabaseHelper.KEY_NOTA, videojuego.getNotas());

        return db.update(
                DatabaseHelper.TABLE_VIDEOJUEGOS,
                values,
                DatabaseHelper.KEY_ID + " = ?",
                new String[]{String.valueOf(videojuego.getId())}
        );
    }

    // Eliminar un videojuego
    public int eliminarVideojuego(int id) {
        // ... (el código para eliminar imágenes se queda igual)
        ImagenDAO imagenDAO = new ImagenDAO(context);
        imagenDAO.open();
        imagenDAO.eliminarImagenesPorItem(id, "videojuego");
        imagenDAO.close();

        // La función db.delete devuelve un int (el número de filas borradas).
        // Ahora, el método retornará ese número.
        return db.delete(
                DatabaseHelper.TABLE_VIDEOJUEGOS,
                DatabaseHelper.KEY_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // Buscar videojuegos por nombre
    public List<Videojuego> buscarVideojuegos(String busqueda) {
        List<Videojuego> videojuegos = new ArrayList<>();

        String[] columns = {
                DatabaseHelper.KEY_ID,
                DatabaseHelper.KEY_NOMBRE,
                DatabaseHelper.KEY_ID_PLATAFORMA,
                DatabaseHelper.KEY_GENERO,          // <-- NUEVO
                DatabaseHelper.KEY_ESTADO_FISICO,
                DatabaseHelper.KEY_FUNCIONALIDAD,   // <-- NUEVO
                DatabaseHelper.KEY_TIPO_EDICION,
                DatabaseHelper.KEY_VALOR_ACTUAL,
                DatabaseHelper.KEY_COMPLETO
        };

        String selection = DatabaseHelper.KEY_NOMBRE + " LIKE ?";
        String[] selectionArgs = {"%" + busqueda + "%"};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_VIDEOJUEGOS,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseHelper.KEY_NOMBRE
        );

        if (cursor != null && cursor.moveToFirst()) {
            int idCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID);
            int nombreCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_NOMBRE);
            int idPlataformaCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID_PLATAFORMA);
            int generoCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_GENERO);              // <-- NUEVO
            int estadoFisicoCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ESTADO_FISICO);
            int funcionalidadCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_FUNCIONALIDAD);// <-- NUEVO
            int tipoEdicionCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_TIPO_EDICION);
            int valorActualCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_VALOR_ACTUAL);
            int completoCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_COMPLETO);

            do {
                Videojuego videojuego = new Videojuego();
                videojuego.setId(cursor.getInt(idCol));
                videojuego.setNombre(cursor.getString(nombreCol));

                if (!cursor.isNull(idPlataformaCol))
                    videojuego.setIdPlataforma(cursor.getLong(idPlataformaCol));

                if (!cursor.isNull(generoCol))
                    videojuego.setGenero(cursor.getString(generoCol));

                if (!cursor.isNull(estadoFisicoCol))
                    videojuego.setEstadoFisico(cursor.getString(estadoFisicoCol));

                if (!cursor.isNull(funcionalidadCol))
                    videojuego.setFuncionalidad(cursor.getString(funcionalidadCol));

                if (!cursor.isNull(tipoEdicionCol))
                    videojuego.setTipoEdicion(cursor.getString(tipoEdicionCol));

                if (!cursor.isNull(valorActualCol))
                    videojuego.setValorActual(cursor.getDouble(valorActualCol));

                videojuego.setCompleto(cursor.getInt(completoCol));

                videojuegos.add(videojuego);
            } while (cursor.moveToNext());

            cursor.close();
        }

        return videojuegos;
    }

    // Método auxiliar para convertir un cursor a un objeto Videojuego
    private Videojuego cursorAVideojuego(Cursor cursor) {
        // --- INICIO DE LA SOLUCIÓN ---
        // 1. Obtenemos todos los índices de las columnas UNA SOLA VEZ
        int idCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID);
        int nombreCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_NOMBRE);
        int idPlataformaCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID_PLATAFORMA);
        int estadoFisicoCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ESTADO_FISICO);
        int funcionalidadCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_FUNCIONALIDAD);
        int danosVisiblesCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_DANOS_VISIBLES);
        int completoCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_COMPLETO);
        int faltantesCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_FALTANTES);
        int tipoEdicionCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_TIPO_EDICION);
        int precioCompraCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_PRECIO_COMPRA);
        int valorActualCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_VALOR_ACTUAL);
        int anioLanzamientoCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ANIO_LANZAMIENTO);
        int generoCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_GENERO);
        int notaCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_NOTA);
        // --- FIN DE LA OBTENCIÓN DE ÍNDICES ---

        Videojuego videojuego = new Videojuego();

        // 2. Usamos los índices para asignar valores y verificamos nulos de forma segura
        videojuego.setId(cursor.getInt(idCol));
        videojuego.setNombre(cursor.getString(nombreCol));
        videojuego.setIdPlataforma(cursor.getLong(idPlataformaCol)); // Corregido a getLong
        videojuego.setEstadoFisico(cursor.getString(estadoFisicoCol));

        if (!cursor.isNull(funcionalidadCol)) {
            videojuego.setFuncionalidad(cursor.getString(funcionalidadCol));
        }

        if (!cursor.isNull(danosVisiblesCol)) {
            videojuego.setDanosVisibles(cursor.getString(danosVisiblesCol));
        }

        // Corrección: Pasamos un int (0 o 1) como espera el setter
        videojuego.setCompleto(cursor.getInt(completoCol));

        if (!cursor.isNull(faltantesCol)) {
            videojuego.setFaltantes(cursor.getString(faltantesCol));
        }

        videojuego.setTipoEdicion(cursor.getString(tipoEdicionCol));
        videojuego.setPrecioCompra(cursor.getDouble(precioCompraCol));
        videojuego.setValorActual(cursor.getDouble(valorActualCol));

        if (!cursor.isNull(anioLanzamientoCol)) {
            videojuego.setAnioLanzamiento(cursor.getInt(anioLanzamientoCol));
        }

        if (!cursor.isNull(generoCol)) {
            videojuego.setGenero(cursor.getString(generoCol));
        }

        if (!cursor.isNull(notaCol)) {
            videojuego.setNotas(cursor.getString(notaCol));
        }

        return videojuego;
    }
}
