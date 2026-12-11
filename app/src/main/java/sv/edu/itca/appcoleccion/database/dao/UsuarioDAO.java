package sv.edu.itca.appcoleccion.database.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import sv.edu.itca.appcoleccion.database.DatabaseHelper;
import sv.edu.itca.appcoleccion.models.Usuario;
import sv.edu.itca.appcoleccion.utils.PasswordUtils;

public class UsuarioDAO {
    private SQLiteDatabase db;
    private DatabaseHelper dbHelper;

    public UsuarioDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public void open() {
        db = dbHelper.getWritableDatabase();
    }

    public void close() {
        dbHelper.close();
    }

    // Insertar un nuevo usuario
    public long agregarUsuario(Usuario usuario) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.KEY_NOMBRE, usuario.getNombre());
        values.put(DatabaseHelper.KEY_EMAIL, usuario.getEmail());
        String password = usuario.getPassword();
        values.put(DatabaseHelper.KEY_PASSWORD,
                PasswordUtils.isHashed(password) ? password : PasswordUtils.hash(password));
        values.put(DatabaseHelper.KEY_FOTO_PERFIL, usuario.getFotoPerfil());

        return db.insert(DatabaseHelper.TABLE_USUARIOS, null, values);
    }

    // Obtener un usuario por su ID
    public Usuario obtenerUsuario(int id) {
        String[] columns = {
                DatabaseHelper.KEY_ID,
                DatabaseHelper.KEY_NOMBRE,
                DatabaseHelper.KEY_EMAIL,
                DatabaseHelper.KEY_FOTO_PERFIL,
                DatabaseHelper.KEY_FECHA_CREACION
        };

        String selection = DatabaseHelper.KEY_ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_USUARIOS,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            Usuario usuario = new Usuario();
            usuario.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID)));
            usuario.setNombre(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_NOMBRE)));
            usuario.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_EMAIL)));
            usuario.setFotoPerfil(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_FOTO_PERFIL)));
            usuario.setFechaCreacion(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_FECHA_CREACION)));
            
            cursor.close();
            return usuario;
        }
        
        if (cursor != null) {
            cursor.close();
        }
        return null;
    }

    // Obtener un usuario por email y contraseña (para login)
    public Usuario login(String email, String password) {
        String[] columns = {
                DatabaseHelper.KEY_ID,
                DatabaseHelper.KEY_NOMBRE,
                DatabaseHelper.KEY_EMAIL,
                DatabaseHelper.KEY_PASSWORD,
                DatabaseHelper.KEY_FOTO_PERFIL,
                DatabaseHelper.KEY_FECHA_CREACION
        };

        String selection = DatabaseHelper.KEY_EMAIL + " = ?";
        String[] selectionArgs = {email};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_USUARIOS,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            String stored = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_PASSWORD));
            if (!PasswordUtils.verify(password, stored)) {
                cursor.close();
                return null;
            }

            Usuario usuario = new Usuario();
            usuario.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID)));
            usuario.setNombre(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_NOMBRE)));
            usuario.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_EMAIL)));
            usuario.setFotoPerfil(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_FOTO_PERFIL)));
            usuario.setFechaCreacion(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_FECHA_CREACION)));
            
            cursor.close();
            return usuario;
        }
        
        if (cursor != null) {
            cursor.close();
        }
        return null;
    }

    // Actualizar un usuario
    public int actualizarUsuario(Usuario usuario) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.KEY_NOMBRE, usuario.getNombre());
        values.put(DatabaseHelper.KEY_EMAIL, usuario.getEmail());
        if (usuario.getPassword() != null && !usuario.getPassword().isEmpty()) {
            String password = usuario.getPassword();
            values.put(DatabaseHelper.KEY_PASSWORD,
                    PasswordUtils.isHashed(password) ? password : PasswordUtils.hash(password));
        }
        if (usuario.getFotoPerfil() != null) {
            values.put(DatabaseHelper.KEY_FOTO_PERFIL, usuario.getFotoPerfil());
        }

        return db.update(
                DatabaseHelper.TABLE_USUARIOS,
                values,
                DatabaseHelper.KEY_ID + " = ?",
                new String[]{String.valueOf(usuario.getId())}
        );
    }

    // Eliminar un usuario
    public void eliminarUsuario(int id) {
        db.delete(
                DatabaseHelper.TABLE_USUARIOS,
                DatabaseHelper.KEY_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // Verificar si un correo ya está registrado
    public boolean existeEmail(String email) {
        String[] columns = {DatabaseHelper.KEY_ID};
        String selection = DatabaseHelper.KEY_EMAIL + " = ?";
        String[] selectionArgs = {email};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_USUARIOS,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        boolean existe = cursor != null && cursor.getCount() > 0;
        
        if (cursor != null) {
            cursor.close();
        }
        
        return existe;
    }
}
