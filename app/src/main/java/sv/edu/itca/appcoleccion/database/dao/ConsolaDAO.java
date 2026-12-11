package sv.edu.itca.appcoleccion.database.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import sv.edu.itca.appcoleccion.database.DatabaseHelper;
import sv.edu.itca.appcoleccion.models.Consola;

public class ConsolaDAO {
    private SQLiteDatabase db;
    private DatabaseHelper dbHelper;
    private Context context;

    public ConsolaDAO(Context context) {
        this.context = context;
        dbHelper = new DatabaseHelper(context);
    }

    public void open() {
        db = dbHelper.getWritableDatabase();
    }

    public void close() {
        dbHelper.close();
    }



    // Insertar una nueva consola o control
    public long agregarConsola(Consola consola) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.KEY_NOMBRE, consola.getNombre());
        values.put(DatabaseHelper.KEY_TIPO, consola.getTipo()); // 'consola' o 'control'
        
        if (consola.getModelo() != null) {
            values.put(DatabaseHelper.KEY_MODELO, consola.getModelo());
        }
        
        if (consola.getIdPlataforma() != null) {
            values.put(DatabaseHelper.KEY_ID_PLATAFORMA, consola.getIdPlataforma());
        }
        
        values.put(DatabaseHelper.KEY_ESTADO_FISICO, consola.getEstadoFisico());

        if (consola.getEstadoFisico() != null && !consola.getEstadoFisico().equalsIgnoreCase("Sellado")) {
            values.put(DatabaseHelper.KEY_FUNCIONALIDAD, consola.getFuncionalidad()); // "Si" o "No" según radio
            values.put(DatabaseHelper.KEY_DANOS_VISIBLES, consola.getDanosVisibles());
            values.put(DatabaseHelper.KEY_COMPLETO, consola.isCompleto() ? 1 : 0);
            if (!consola.isCompleto()) {
                values.put(DatabaseHelper.KEY_FALTANTES, consola.getFaltantes());
            }
        } else {
            // Para Sellado: coherente con la UI (radio oculto y marcado en Sí)
            values.put(DatabaseHelper.KEY_FUNCIONALIDAD, "Si");
            values.putNull(DatabaseHelper.KEY_DANOS_VISIBLES);
            values.put(DatabaseHelper.KEY_COMPLETO, 1);
            values.putNull(DatabaseHelper.KEY_FALTANTES);
        }
        
        values.put(DatabaseHelper.KEY_TIPO_EDICION, consola.getTipoEdicion());
        values.put(DatabaseHelper.KEY_PRECIO_COMPRA, consola.getPrecioCompra());
        values.put(DatabaseHelper.KEY_VALOR_ACTUAL, consola.getValorActual());
        values.put(DatabaseHelper.KEY_ANIO_LANZAMIENTO, consola.getAnioLanzamiento());
        values.put(DatabaseHelper.KEY_NOTA, consola.getNotas());

        return db.insert(DatabaseHelper.TABLE_CONSOLAS, null, values);
    }

    // Obtener una consola por su ID
    public Consola obtenerConsola(int id) {
        String[] columns = {
                DatabaseHelper.KEY_ID,
                DatabaseHelper.KEY_NOMBRE,
                DatabaseHelper.KEY_TIPO,
                DatabaseHelper.KEY_MODELO,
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
                DatabaseHelper.KEY_NOTA,
                DatabaseHelper.KEY_FECHA_CREACION
        };

        String selection = DatabaseHelper.KEY_ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_CONSOLAS,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            Consola consola = cursorAConsola(cursor);
            cursor.close();
            return consola;
        }
        
        if (cursor != null) {
            cursor.close();
        }
        
        return null;
    }

    // Obtener todas las consolas y controles
    public List<Consola> obtenerTodasLasConsolas() {
        List<Consola> consolas = new ArrayList<>();

        String[] columns = {
                DatabaseHelper.KEY_ID,
                DatabaseHelper.KEY_NOMBRE,
                DatabaseHelper.KEY_TIPO,
                DatabaseHelper.KEY_MODELO,
                DatabaseHelper.KEY_ESTADO_FISICO,
                DatabaseHelper.KEY_TIPO_EDICION,
                DatabaseHelper.KEY_FUNCIONALIDAD,   // <- NUEVO
                DatabaseHelper.KEY_VALOR_ACTUAL,
                DatabaseHelper.KEY_ID_PLATAFORMA,
                DatabaseHelper.KEY_COMPLETO
        };

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_CONSOLAS,
                columns,
                null,
                null,
                null,
                null,
                DatabaseHelper.KEY_TIPO + ", " + DatabaseHelper.KEY_NOMBRE
        );

        if (cursor != null && cursor.moveToFirst()) {
            int idColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID);
            int nombreColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_NOMBRE);
            int tipoColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_TIPO);
            int modeloColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_MODELO);
            int estadoFisicoColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ESTADO_FISICO);
            int valorActualColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_VALOR_ACTUAL);
            int idPlataformaColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID_PLATAFORMA); // agregado
            int completoColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_COMPLETO); // agregado

            do {
                Consola consola = new Consola();
                consola.setId(cursor.getInt(idColIndex));
                consola.setNombre(cursor.getString(nombreColIndex));
                consola.setTipo(cursor.getString(tipoColIndex));

                if (!cursor.isNull(modeloColIndex)) {
                    consola.setModelo(cursor.getString(modeloColIndex));
                }

                consola.setEstadoFisico(cursor.getString(estadoFisicoColIndex));
                consola.setValorActual(cursor.getDouble(valorActualColIndex));

                // asignar idPlataforma si existe
                if (!cursor.isNull(idPlataformaColIndex)) {
                    consola.setIdPlataforma(cursor.getLong(idPlataformaColIndex));
                }

                // asignar completo (0 o 1)
                consola.setCompleto(cursor.getInt(completoColIndex));

                int funcionalidadColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_FUNCIONALIDAD);

                if (!cursor.isNull(funcionalidadColIndex)) {
                    consola.setFuncionalidad(cursor.getString(funcionalidadColIndex));
                }
                int tipoEdicionColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_TIPO_EDICION);
                if (!cursor.isNull(tipoEdicionColIndex)) {
                    consola.setTipoEdicion(cursor.getString(tipoEdicionColIndex));
                }

                consolas.add(consola);
            } while (cursor.moveToNext());

            cursor.close();
        }

        return consolas;
    }

    // Obtener consolas/controles por tipo
    public List<Consola> obtenerConsolasPorTipo(String tipo) {
        List<Consola> consolas = new ArrayList<>();

        String[] columns = {
                DatabaseHelper.KEY_ID,
                DatabaseHelper.KEY_NOMBRE,
                DatabaseHelper.KEY_MODELO,
                DatabaseHelper.KEY_ESTADO_FISICO,
                DatabaseHelper.KEY_TIPO_EDICION,
                DatabaseHelper.KEY_FUNCIONALIDAD,   // <- NUEVO
                DatabaseHelper.KEY_VALOR_ACTUAL,
                DatabaseHelper.KEY_ID_PLATAFORMA,
                DatabaseHelper.KEY_COMPLETO
        };

        String selection = DatabaseHelper.KEY_TIPO + " = ?";
        String[] selectionArgs = {tipo};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_CONSOLAS,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseHelper.KEY_NOMBRE
        );

        if (cursor != null && cursor.moveToFirst()) {
            int idColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID);
            int nombreColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_NOMBRE);
            int modeloColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_MODELO);
            int estadoFisicoColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ESTADO_FISICO);
            int valorActualColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_VALOR_ACTUAL);
            int idPlataformaColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID_PLATAFORMA); // agregado
            int completoColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_COMPLETO); // agregado

            do {
                Consola consola = new Consola();
                consola.setId(cursor.getInt(idColIndex));
                consola.setNombre(cursor.getString(nombreColIndex));
                consola.setTipo(tipo);

                if (!cursor.isNull(modeloColIndex)) {
                    consola.setModelo(cursor.getString(modeloColIndex));
                }

                consola.setEstadoFisico(cursor.getString(estadoFisicoColIndex));
                consola.setValorActual(cursor.getDouble(valorActualColIndex));

                if (!cursor.isNull(idPlataformaColIndex)) {
                    consola.setIdPlataforma(cursor.getLong(idPlataformaColIndex));
                }

                consola.setCompleto(cursor.getInt(completoColIndex));

                int funcionalidadColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_FUNCIONALIDAD);

                if (!cursor.isNull(funcionalidadColIndex)) {
                    consola.setFuncionalidad(cursor.getString(funcionalidadColIndex));
                }
                int tipoEdicionColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_TIPO_EDICION);
                if (!cursor.isNull(tipoEdicionColIndex)) {
                    consola.setTipoEdicion(cursor.getString(tipoEdicionColIndex));
                }

                consolas.add(consola);
            } while (cursor.moveToNext());

            cursor.close();
        }

        return consolas;
    }

    // Actualizar una consola/control
    public int actualizarConsola(Consola consola) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.KEY_NOMBRE, consola.getNombre());
        values.put(DatabaseHelper.KEY_TIPO, consola.getTipo());
        
        if (consola.getModelo() != null) {
            values.put(DatabaseHelper.KEY_MODELO, consola.getModelo());
        } else {
            values.putNull(DatabaseHelper.KEY_MODELO);
        }
        
        if (consola.getIdPlataforma() != null) {
            values.put(DatabaseHelper.KEY_ID_PLATAFORMA, consola.getIdPlataforma());
        } else {
            values.putNull(DatabaseHelper.KEY_ID_PLATAFORMA);
        }
        
        values.put(DatabaseHelper.KEY_ESTADO_FISICO, consola.getEstadoFisico());
        
        if (consola.getEstadoFisico() != null && !consola.getEstadoFisico().equalsIgnoreCase("Sellado")) {
            values.put(DatabaseHelper.KEY_FUNCIONALIDAD, consola.getFuncionalidad());
            values.put(DatabaseHelper.KEY_DANOS_VISIBLES, consola.getDanosVisibles());
            values.put(DatabaseHelper.KEY_COMPLETO, consola.isCompleto() ? 1 : 0);
            
            if (!consola.isCompleto()) {
                values.put(DatabaseHelper.KEY_FALTANTES, consola.getFaltantes());
            } else {
                values.putNull(DatabaseHelper.KEY_FALTANTES);
            }
        } else {
            values.put(DatabaseHelper.KEY_FUNCIONALIDAD, "Si"); // <- no null
            values.putNull(DatabaseHelper.KEY_DANOS_VISIBLES);
            values.put(DatabaseHelper.KEY_COMPLETO, 1);
            values.putNull(DatabaseHelper.KEY_FALTANTES);
        }
        
        values.put(DatabaseHelper.KEY_TIPO_EDICION, consola.getTipoEdicion());
        values.put(DatabaseHelper.KEY_PRECIO_COMPRA, consola.getPrecioCompra());
        values.put(DatabaseHelper.KEY_VALOR_ACTUAL, consola.getValorActual());
        values.put(DatabaseHelper.KEY_ANIO_LANZAMIENTO, consola.getAnioLanzamiento());
        values.put(DatabaseHelper.KEY_NOTA, consola.getNotas());

        return db.update(
                DatabaseHelper.TABLE_CONSOLAS,
                values,
                DatabaseHelper.KEY_ID + " = ?",
                new String[]{String.valueOf(consola.getId())}
        );
    }

    // Eliminar una consola/control
    public int eliminarConsola(int id) {
        // ... el código para eliminar imágenes se queda igual ...
        ImagenDAO imagenDAO = new ImagenDAO(context);
        imagenDAO.open();
        imagenDAO.eliminarImagenesPorItem(id, "consola");
        imagenDAO.close();

        // La función db.delete devuelve un int (el número de filas borradas).
        // Ahora, el método retornará ese número.
        return db.delete(
                DatabaseHelper.TABLE_CONSOLAS,
                DatabaseHelper.KEY_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // Buscar consolas/controles por nombre
    public List<Consola> buscarConsolas(String busqueda) {
        List<Consola> consolas = new ArrayList<>();

        String[] columns = {
                DatabaseHelper.KEY_ID,
                DatabaseHelper.KEY_NOMBRE,
                DatabaseHelper.KEY_TIPO,
                DatabaseHelper.KEY_MODELO,
                DatabaseHelper.KEY_ESTADO_FISICO,
                DatabaseHelper.KEY_TIPO_EDICION,
                DatabaseHelper.KEY_FUNCIONALIDAD,   // <- NUEVO
                DatabaseHelper.KEY_VALOR_ACTUAL,
                DatabaseHelper.KEY_ID_PLATAFORMA,
                DatabaseHelper.KEY_COMPLETO
        };

        String selection = DatabaseHelper.KEY_NOMBRE + " LIKE ?";
        String[] selectionArgs = {"%" + busqueda + "%"};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_CONSOLAS,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseHelper.KEY_NOMBRE
        );

        if (cursor != null && cursor.moveToFirst()) {
            int idColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID);
            int nombreColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_NOMBRE);
            int tipoColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_TIPO);
            int modeloColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_MODELO);
            int estadoFisicoColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ESTADO_FISICO);
            int valorActualColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_VALOR_ACTUAL);
            int idPlataformaColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID_PLATAFORMA); // agregado
            int completoColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_COMPLETO); // agregado

            do {
                Consola consola = new Consola();
                consola.setId(cursor.getInt(idColIndex));
                consola.setNombre(cursor.getString(nombreColIndex));
                consola.setTipo(cursor.getString(tipoColIndex));

                if (!cursor.isNull(modeloColIndex)) {
                    consola.setModelo(cursor.getString(modeloColIndex));
                }

                consola.setEstadoFisico(cursor.getString(estadoFisicoColIndex));
                consola.setValorActual(cursor.getDouble(valorActualColIndex));

                if (!cursor.isNull(idPlataformaColIndex)) {
                    consola.setIdPlataforma(cursor.getLong(idPlataformaColIndex));
                }

                consola.setCompleto(cursor.getInt(completoColIndex));

                int funcionalidadColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_FUNCIONALIDAD);

                if (!cursor.isNull(funcionalidadColIndex)) {
                    consola.setFuncionalidad(cursor.getString(funcionalidadColIndex));
                }
                int tipoEdicionColIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_TIPO_EDICION);
                if (!cursor.isNull(tipoEdicionColIndex)) {
                    consola.setTipoEdicion(cursor.getString(tipoEdicionColIndex));
                }

                consolas.add(consola);
            } while (cursor.moveToNext());

            cursor.close();
        }

        return consolas;
    }

    // Método auxiliar para convertir un cursor a un objeto Consola
    private Consola cursorAConsola(Cursor cursor) {
        // --- INICIO DE LA SOLUCIÓN ---
        // 1. Obtenemos todos los índices de las columnas UNA SOLA VEZ
        int idCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID);
        int nombreCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_NOMBRE);
        int tipoCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_TIPO);
        int modeloCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_MODELO);
        int idPlataformaCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID_PLATAFORMA);
        int estadoFisicoCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ESTADO_FISICO);
        int funcionalidadCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_FUNCIONALIDAD);
        int danosVisiblesCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_DANOS_VISIBLES);
        int completoCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_COMPLETO);
        int faltantesCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_FALTANTES);
        int tipoEdicionCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_TIPO_EDICION);
        int precioCompraCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_PRECIO_COMPRA);
        int valorActualCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_VALOR_ACTUAL);
        int anioLanzCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ANIO_LANZAMIENTO);
        int notaCol = cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_NOTA);
        // --- FIN DE LA OBTENCIÓN DE ÍNDICES ---

        Consola consola = new Consola();

        // 2. Usamos los índices para asignar valores al objeto
        consola.setId(cursor.getInt(idCol));
        consola.setNombre(cursor.getString(nombreCol));
        consola.setTipo(cursor.getString(tipoCol));

        // 3. Verificamos los nulos de forma segura
        if (!cursor.isNull(modeloCol)) {
            consola.setModelo(cursor.getString(modeloCol));
        }

        if (!cursor.isNull(idPlataformaCol)) {
            // Corrección: Usamos getLong() para que coincida con el tipo del setter
            consola.setIdPlataforma(cursor.getLong(idPlataformaCol));
        }

        consola.setEstadoFisico(cursor.getString(estadoFisicoCol));

        if (!cursor.isNull(funcionalidadCol)) {
            consola.setFuncionalidad(cursor.getString(funcionalidadCol));
        }

        if (!cursor.isNull(danosVisiblesCol)) {
            consola.setDanosVisibles(cursor.getString(danosVisiblesCol));
        }

        // Corrección: Pasamos un int (0 o 1) como espera el setter
        consola.setCompleto(cursor.getInt(completoCol));

        if (!cursor.isNull(faltantesCol)) {
            consola.setFaltantes(cursor.getString(faltantesCol));
        }

        consola.setTipoEdicion(cursor.getString(tipoEdicionCol));
        consola.setPrecioCompra(cursor.getDouble(precioCompraCol));
        consola.setValorActual(cursor.getDouble(valorActualCol));

        if (!cursor.isNull(anioLanzCol)) {
            consola.setAnioLanzamiento(cursor.getInt(anioLanzCol)); // <<-- NUEVO
        } else {
            consola.setAnioLanzamiento(0);
        }

        if (!cursor.isNull(notaCol)) {
            consola.setNotas(cursor.getString(notaCol));
        }

        return consola;
    }
}
