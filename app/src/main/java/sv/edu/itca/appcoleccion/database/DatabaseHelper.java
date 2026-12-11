package sv.edu.itca.appcoleccion.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import sv.edu.itca.appcoleccion.utils.PasswordUtils;

public class DatabaseHelper extends SQLiteOpenHelper {
    // Database Version
    private static final int DATABASE_VERSION = 1;
    
    // Database Name
    private static final String DATABASE_NAME = "AppColeccionDB";
    
    // Table Names
    public static final String TABLE_USUARIOS = "usuarios";
    public static final String TABLE_PLATAFORMAS = "plataformas";
    public static final String TABLE_VIDEOJUEGOS = "videojuegos";
    public static final String TABLE_CONSOLAS = "consolas";
    public static final String TABLE_IMAGENES = "imagenes";

    // Common column names
    public static final String KEY_ID = "id";
    public static final String KEY_NOMBRE = "nombre";
    public static final String KEY_FECHA_CREACION = "fecha_creacion";
    
    // Usuarios Table - column names
    public static final String KEY_EMAIL = "email";
    public static final String KEY_PASSWORD = "password";
    public static final String KEY_FOTO_PERFIL = "foto_perfil";
    
    // Plataformas Table - column names
    public static final String KEY_FABRICANTE = "fabricante"; // Nintendo, Sony, Microsoft
    
    // Videojuegos Table - column names
    public static final String KEY_ID_PLATAFORMA = "id_plataforma";
    public static final String KEY_ESTADO_FISICO = "estado_fisico"; // Nuevo, Usado, Sellado
    public static final String KEY_FUNCIONALIDAD = "funcionalidad"; // Funciona, No funciona
    public static final String KEY_DANOS_VISIBLES = "danos_visibles";
    public static final String KEY_COMPLETO = "completo"; // 1 para completo, 0 para incompleto
    public static final String KEY_FALTANTES = "faltantes";
    public static final String KEY_TIPO_EDICION = "tipo_edicion"; // Normal, Especial, Extranjera, Colección
    public static final String KEY_PRECIO_COMPRA = "precio_compra";
    public static final String KEY_VALOR_ACTUAL = "valor_actual";
    public static final String KEY_NOTA = "nota";
    public static final String KEY_ANIO_LANZAMIENTO = "anio_lanzamiento";
    public static final String KEY_GENERO = "genero";
    
    // Consolas Table - column names (similar a videojuegos pero para consolas/controles)
    public static final String KEY_TIPO = "tipo"; // Consola o Control
    public static final String KEY_MODELO = "modelo";

    // --- MONEDAS ---
    public static final String TABLE_MONEDAS = "monedas";

    public static final String KEY_TITULO               = "titulo";              // (si prefieres, puedes reutilizar KEY_NOMBRE)
    public static final String KEY_PAIS_ORIGEN          = "pais_origen";
    public static final String KEY_ANIO_ACUNACION       = "anio_acunacion";
    public static final String KEY_DENOMINACION         = "denominacion";
    public static final String KEY_MATERIAL             = "material";
    public static final String KEY_CECA                 = "ceca";                 // nullable
    public static final String KEY_ESTADO_CONSERVACION  = "estado_conservacion";
    public static final String KEY_VALOR_ESTIMADO       = "valor_estimado";
    
    // Imágenes Table - column names
    public static final String KEY_ID_ITEM = "id_item";
    public static final String KEY_TIPO_ITEM = "tipo_item"; // 'videojuego' o 'consola'
    public static final String KEY_RUTA_IMAGEN = "ruta_imagen";
    
    // Table Create Statements
    // Usuarios table create statement
    private static final String CREATE_TABLE_USUARIOS = "CREATE TABLE " + TABLE_USUARIOS + " (" +
            KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            KEY_NOMBRE + " TEXT NOT NULL, " +
            KEY_EMAIL + " TEXT UNIQUE NOT NULL, " +
            KEY_PASSWORD + " TEXT NOT NULL, " +
            KEY_FOTO_PERFIL + " TEXT, " +
            KEY_FECHA_CREACION + " DATETIME DEFAULT CURRENT_TIMESTAMP" +
            ")";
    
    // Plataformas table create statement
    private static final String CREATE_TABLE_PLATAFORMAS = "CREATE TABLE " + TABLE_PLATAFORMAS + " (" +
            KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            KEY_NOMBRE + " TEXT NOT NULL, " +
            KEY_FABRICANTE + " TEXT NOT NULL" +
            ")";
    
    // Videojuegos table create statement
    private static final String CREATE_TABLE_VIDEOJUEGOS = "CREATE TABLE " + TABLE_VIDEOJUEGOS + " (" +
            KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            KEY_NOMBRE + " TEXT NOT NULL, " +
            KEY_ID_PLATAFORMA + " INTEGER NOT NULL, " +
            KEY_ESTADO_FISICO + " TEXT NOT NULL, " +
            KEY_FUNCIONALIDAD + " TEXT, " +
            KEY_DANOS_VISIBLES + " TEXT, " +
            KEY_COMPLETO + " INTEGER DEFAULT 1, " +
            KEY_FALTANTES + " TEXT, " +
            KEY_TIPO_EDICION + " TEXT, " +
            KEY_PRECIO_COMPRA + " REAL, " +
            KEY_VALOR_ACTUAL + " REAL, " +
            KEY_ANIO_LANZAMIENTO + " INTEGER, " +
            KEY_GENERO + " TEXT, " +
            KEY_NOTA + " TEXT, " +
            KEY_FECHA_CREACION + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
            "FOREIGN KEY(" + KEY_ID_PLATAFORMA + ") REFERENCES " + TABLE_PLATAFORMAS + "(" + KEY_ID + ")" +
            ")";
    
    // Consolas table create statement
    private static final String CREATE_TABLE_CONSOLAS = "CREATE TABLE " + TABLE_CONSOLAS + " (" +
            KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            KEY_NOMBRE + " TEXT NOT NULL, " +
            KEY_TIPO + " TEXT NOT NULL, " + // 'consola' o 'control'
            KEY_MODELO + " TEXT, " +
            KEY_ID_PLATAFORMA + " INTEGER NOT NULL, " +
            KEY_ESTADO_FISICO + " TEXT NOT NULL, " +
            KEY_FUNCIONALIDAD + " TEXT, " +
            KEY_DANOS_VISIBLES + " TEXT, " +
            KEY_COMPLETO + " INTEGER DEFAULT 1, " +
            KEY_FALTANTES + " TEXT, " +
            KEY_TIPO_EDICION + " TEXT, " +
            KEY_PRECIO_COMPRA + " REAL, " +
            KEY_VALOR_ACTUAL + " REAL, " +
            KEY_ANIO_LANZAMIENTO + " INTEGER DEFAULT 0, " +
            KEY_NOTA + " TEXT, " +
            KEY_FECHA_CREACION + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
            "FOREIGN KEY(" + KEY_ID_PLATAFORMA + ") REFERENCES " + TABLE_PLATAFORMAS + "(" + KEY_ID + ")" +
            ")";
    
    // Imágenes table create statement
    private static final String CREATE_TABLE_IMAGENES = "CREATE TABLE " + TABLE_IMAGENES + " (" +
            KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            KEY_ID_ITEM + " INTEGER NOT NULL, " +
            KEY_TIPO_ITEM + " TEXT NOT NULL, " + // 'videojuego' o 'consola'
            KEY_RUTA_IMAGEN + " TEXT NOT NULL, " +
            KEY_FECHA_CREACION + " DATETIME DEFAULT CURRENT_TIMESTAMP" +
            ")";
    private static final String CREATE_TABLE_MONEDAS = "CREATE TABLE IF NOT EXISTS " + TABLE_MONEDAS + " (" +
                    KEY_ID                + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    KEY_TITULO            + " TEXT NOT NULL, " +
                    KEY_PAIS_ORIGEN       + " TEXT NOT NULL, " +
                    KEY_ANIO_ACUNACION    + " INTEGER, " +
                    KEY_DENOMINACION      + " TEXT NOT NULL, " +
                    KEY_MATERIAL          + " TEXT NOT NULL, " +
                    KEY_CECA              + " TEXT, " + // opcional
                    KEY_ESTADO_CONSERVACION + " TEXT NOT NULL, " +
                    KEY_VALOR_ESTIMADO    + " REAL, " +
                    KEY_NOTA              + " TEXT, " + // ya existe KEY_NOTA en tu helper
                    KEY_FECHA_CREACION    + " DATETIME DEFAULT CURRENT_TIMESTAMP" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Crear las tablas necesarias
        db.execSQL(CREATE_TABLE_USUARIOS);
        db.execSQL(CREATE_TABLE_PLATAFORMAS);
        db.execSQL(CREATE_TABLE_VIDEOJUEGOS);
        db.execSQL(CREATE_TABLE_CONSOLAS);
        db.execSQL(CREATE_TABLE_IMAGENES);
        db.execSQL(CREATE_TABLE_MONEDAS);
        
        // Insertar plataformas por defecto
        insertarPlataformasIniciales(db);
    }
    
    private void insertarPlataformasIniciales(SQLiteDatabase db) {
        // Insertar plataformas de Nintendo
        String[] nintendoPlataformas = {"Nintendo Entertainment System (NES)", "Super Nintendo (SNES)", 
            "Nintendo 64", "Nintendo GameCube", "Wii", "Wii U", "Nintendo Switch", 
            "Game Boy", "Game Boy Color", "Game Boy Advance", "Nintendo DS", "Nintendo 3DS", "Nintendo Switch Lite"};
        
        // Insertar plataformas de Sony
        String[] sonyPlataformas = {"PlayStation", "PlayStation 2", "PlayStation 3", 
            "PlayStation 4", "PlayStation 5", "PSP", "PS Vita", "PlayStation VR"};
            
        // Insertar plataformas de Microsoft
        String[] microsoftPlataformas = {"Xbox", "Xbox 360", "Xbox One", "Xbox Series X", "Xbox Series S"};
        
        // Insertar plataformas de Nintendo
        for (String plataforma : nintendoPlataformas) {
            db.execSQL("INSERT INTO " + TABLE_PLATAFORMAS + " (" + KEY_NOMBRE + ", " + KEY_FABRICANTE + ") VALUES ('" + 
                plataforma + "', 'Nintendo')");
        }
        
        // Insertar plataformas de Sony
        for (String plataforma : sonyPlataformas) {
            db.execSQL("INSERT INTO " + TABLE_PLATAFORMAS + " (" + KEY_NOMBRE + ", " + KEY_FABRICANTE + ") VALUES ('" + 
                plataforma + "', 'Sony')");
        }
        
        // Insertar plataformas de Microsoft
        for (String plataforma : microsoftPlataformas) {
            db.execSQL("INSERT INTO " + TABLE_PLATAFORMAS + " (" + KEY_NOMBRE + ", " + KEY_FABRICANTE + ") VALUES ('" + 
                plataforma + "', 'Microsoft')");
        }
    }

    /**
     * Add a new user to the database
     * @param name User's name
     * @param email User's email (must be unique)
     * @param password User's password (should be hashed in production)
     * @return row ID of the newly inserted user, or -1 if an error occurred
     */
    public long addUser(String name, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        ContentValues values = new ContentValues();
        values.put(KEY_NOMBRE, name);
        values.put(KEY_EMAIL, email);
        values.put(KEY_PASSWORD, PasswordUtils.isHashed(password) ? password : PasswordUtils.hash(password));
        
        // Insert row
        long id = db.insert(TABLE_USUARIOS, null, values);
        db.close();
        return id;
    }
    
    /**
     * Get user by email
     * @param email User's email
     * @return Cursor with user data, or null if not found
     */
    public Cursor getUserByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        String[] columns = {
            KEY_ID,
            KEY_NOMBRE,
            KEY_EMAIL,
            KEY_PASSWORD,
            KEY_FOTO_PERFIL
        };
        
        String selection = KEY_EMAIL + " = ?";
        String[] selectionArgs = {email};
        
        return db.query(
            TABLE_USUARIOS,
            columns,
            selection,
            selectionArgs,
            null, null, null
        );
    }
    
    /**
     * Check if user exists with given email and password
     * @param email User's email
     * @param password User's password
     * @return true if credentials are valid, false otherwise
     */
    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();

        String[] columns = {KEY_ID, KEY_PASSWORD};
        String selection = KEY_EMAIL + " = ?";
        String[] selectionArgs = {email};

        Cursor cursor = db.query(
            TABLE_USUARIOS,
            columns,
            selection,
            selectionArgs,
            null, null, null
        );

        boolean valido = false;
        if (cursor != null && cursor.moveToFirst()) {
            String stored = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PASSWORD));
            if (PasswordUtils.verify(password, stored)) {
                valido = true;
                if (!PasswordUtils.isHashed(stored)) {
                    ContentValues values = new ContentValues();
                    values.put(KEY_PASSWORD, PasswordUtils.hash(password));
                    db.update(
                            TABLE_USUARIOS,
                            values,
                            KEY_ID + " = ?",
                            new String[]{String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)))}
                    );
                }
            }
        }
        if (cursor != null) cursor.close();
        db.close();

        return valido;
    }
    
    /**
     * For testing purposes: Create a test user if no users exist
     */
    public void createTestUserIfNeeded() {
        SQLiteDatabase db = this.getReadableDatabase();
        int total = 0;
        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USUARIOS, null)) {
            if (cursor.moveToFirst()) {
                total = cursor.getInt(0);
            }
        }
        if (total == 0) {
            addUser("Usuario de Prueba", "test@example.com", "password123");
        }
    }
    
    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        // Asegura la tabla de monedas en bases de datos creadas antes de que existiera.
        db.execSQL(CREATE_TABLE_MONEDAS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Eliminar tablas antiguas si existen
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_IMAGENES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_VIDEOJUEGOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONSOLAS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MONEDAS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PLATAFORMAS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USUARIOS);
        
        // Volver a crear tablas
        onCreate(db);
    }

    /**
     * Add a new video game to the collection
     * @param nombre Name of the video game
     * @param idPlataforma Platform ID
     * @param estadoFisico Physical condition (Nuevo, Usado, etc.)
     * @param funcionalidad Functionality status
     * @param danosVisibles Visible damages
     * @param completo Whether it's complete (1) or not (0)
     * @param faltantes Missing items
     * @param tipoEdicion Type of edition
     * @param precioCompra Purchase price
     * @param valorActual Current value
     * @param anioLanzamiento Release year
     * @param genero Genre
     * @param nota Additional notes
     * @return The ID of the inserted video game, or -1 if failed
     */
    public long agregarVideojuego(String nombre, long idPlataforma, String estadoFisico, 
                                 String funcionalidad, String danosVisibles, int completo, 
                                 String faltantes, String tipoEdicion, double precioCompra, 
                                 double valorActual, int anioLanzamiento, String genero, String nota) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        ContentValues values = new ContentValues();
        values.put(KEY_NOMBRE, nombre);
        values.put(KEY_ID_PLATAFORMA, idPlataforma);
        values.put(KEY_ESTADO_FISICO, estadoFisico);
        values.put(KEY_FUNCIONALIDAD, funcionalidad);
        values.put(KEY_DANOS_VISIBLES, danosVisibles);
        values.put(KEY_COMPLETO, completo);
        values.put(KEY_FALTANTES, faltantes);
        values.put(KEY_TIPO_EDICION, tipoEdicion);
        values.put(KEY_PRECIO_COMPRA, precioCompra);
        values.put(KEY_VALOR_ACTUAL, valorActual);
        values.put(KEY_ANIO_LANZAMIENTO, anioLanzamiento);
        values.put(KEY_GENERO, genero);
        values.put(KEY_NOTA, nota);
        
        long id = db.insert(TABLE_VIDEOJUEGOS, null, values);
        db.close();
        return id;
    }
    
    /**
     * Add a new console/controller to the collection
     * @param nombre Name of the console/controller
     * @param tipo Type (consola/control)
     * @param modelo Model information
     * @param idPlataforma Platform ID (can be null for controllers)
     * @param estadoFisico Physical condition
     * @param funcionalidad Functionality status
     * @param danosVisibles Visible damages
     * @param completo Whether it's complete (1) or not (0)
     * @param faltantes Missing items
     * @param tipoEdicion Type of edition
     * @param precioCompra Purchase price
     * @param valorActual Current value
     * @param nota Additional notes
     * @return The ID of the inserted console/controller, or -1 if failed
     */
    public long agregarConsola(String nombre, String tipo, String modelo, Long idPlataforma,
                               String estadoFisico, String funcionalidad, String danosVisibles,
                               int completo, String faltantes, String tipoEdicion,
                               double precioCompra, double valorActual, int anioLanzamiento, String nota) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        ContentValues values = new ContentValues();
        values.put(KEY_NOMBRE, nombre);
        values.put(KEY_TIPO, tipo);
        values.put(KEY_MODELO, modelo);
        if (idPlataforma != null) {
            values.put(KEY_ID_PLATAFORMA, idPlataforma);
        }
        values.put(KEY_ESTADO_FISICO, estadoFisico);
        values.put(KEY_FUNCIONALIDAD, funcionalidad);
        values.put(KEY_DANOS_VISIBLES, danosVisibles);
        values.put(KEY_COMPLETO, completo);
        values.put(KEY_FALTANTES, faltantes);
        values.put(KEY_TIPO_EDICION, tipoEdicion);
        values.put(KEY_PRECIO_COMPRA, precioCompra);
        values.put(KEY_VALOR_ACTUAL, valorActual);
        values.put(KEY_ANIO_LANZAMIENTO, anioLanzamiento);
        values.put(KEY_NOTA, nota);
        
        long id = db.insert(TABLE_CONSOLAS, null, values);
        db.close();
        return id;
    }
    
    /**
     * Add an image for an item (video game or console)
     * @param idItem ID of the item
     * @param tipoItem Type of item ('videojuego' or 'consola')
     * @param rutaImagen Path or URI of the image
     * @return The ID of the inserted image, or -1 if failed
     */
    public long agregarImagen(long idItem, String tipoItem, String rutaImagen) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        ContentValues values = new ContentValues();
        values.put(KEY_ID_ITEM, idItem);
        values.put(KEY_TIPO_ITEM, tipoItem);
        values.put(KEY_RUTA_IMAGEN, rutaImagen);
        
        long id = db.insert(TABLE_IMAGENES, null, values);
        db.close();
        return id;
    }
    
    /**
     * Get all platforms from the database
     * @return Cursor with all platforms
     */
    public Cursor obtenerTodasLasPlataformas() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_PLATAFORMAS, 
                new String[]{KEY_ID, KEY_NOMBRE, KEY_FABRICANTE}, 
                null, null, null, null, 
                KEY_FABRICANTE + ", " + KEY_NOMBRE);
    }
    
    /**
     * Get all video games from the database
     * @return Cursor with all video games
     */
    public Cursor obtenerTodosLosVideojuegos() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT v.*, p." + KEY_NOMBRE + " as nombre_plataforma " +
                      "FROM " + TABLE_VIDEOJUEGOS + " v " +
                      "LEFT JOIN " + TABLE_PLATAFORMAS + " p ON v." + KEY_ID_PLATAFORMA + " = p." + KEY_ID;
        return db.rawQuery(query, null);
    }
    
    /**
     * Get all consoles/controllers from the database
     * @return Cursor with all consoles/controllers
     */
    public Cursor obtenerTodasLasConsolas() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT c.*, p." + KEY_NOMBRE + " as nombre_plataforma " +
                      "FROM " + TABLE_CONSOLAS + " c " +
                      "LEFT JOIN " + TABLE_PLATAFORMAS + " p ON c." + KEY_ID_PLATAFORMA + " = p." + KEY_ID;
        return db.rawQuery(query, null);
    }
    
    /**
     * Get images for a specific item
     * @param idItem ID of the item
     * @param tipoItem Type of item ('videojuego' or 'consola')
     * @return Cursor with all images for the item
     */
    public Cursor obtenerImagenesDeItem(long idItem, String tipoItem) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_IMAGENES, 
                new String[]{KEY_ID, KEY_RUTA_IMAGEN}, 
                KEY_ID_ITEM + "=? AND " + KEY_TIPO_ITEM + "=?", 
                new String[]{String.valueOf(idItem), tipoItem}, 
                null, null, KEY_FECHA_CREACION + " ASC");
    }
    
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // Habilitar claves foráneas
        db.setForeignKeyConstraintsEnabled(true);
    }
}
