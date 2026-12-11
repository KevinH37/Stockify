package sv.edu.itca.appcoleccion.models;

import java.util.Date;

public class Imagen {
    private int id;
    private int idItem;
    private String tipoItem; // 'videojuego' o 'consola'
    private String rutaImagen;
    private Date fechaCreacion;
    private long idArticulo;
    private String tipoArticulo;
    private String ruta;

    // Constructor vacío
    public Imagen() {
    }

    // Constructor con parámetros
    public Imagen(int idItem, String tipoItem, String rutaImagen) {
        this.idItem = idItem;
        this.tipoItem = tipoItem;
        this.rutaImagen = rutaImagen;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdItem() {
        return idItem;
    }

    public void setIdItem(int idItem) {
        this.idItem = idItem;
    }

    public String getTipoItem() {
        return tipoItem;
    }

    public void setTipoItem(String tipoItem) {
        this.tipoItem = tipoItem;
    }

    public String getRutaImagen() {
        return rutaImagen;
    }

    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen;
    }

    public Date getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Date fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public void setIdArticulo(long idArticulo) {
        this.idArticulo = idArticulo;
    }
    public void setTipoArticulo(String tipoArticulo) {
        this.tipoArticulo = tipoArticulo;
    }
    public void setRuta(String ruta) {
        this.ruta = ruta;
    }
    public String getRuta() {
        return ruta;
    }
}
