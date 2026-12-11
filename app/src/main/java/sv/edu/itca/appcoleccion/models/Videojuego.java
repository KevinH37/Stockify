package sv.edu.itca.appcoleccion.models;

import android.os.Parcel;
import android.os.Parcelable;

public class Videojuego implements Parcelable {
    private long id;
    private String nombre;
    private long idPlataforma;
    private String estadoFisico;
    private String funcionalidad;
    private String danosVisibles;
    private int completo; // Mantenemos el campo original como int
    private String faltantes;
    private String tipoEdicion;
    private double precioCompra;
    private double valorActual;
    private int anioLanzamiento;
    private String genero;
    private String notas;

    // --- CONSTRUCTOR VACÍO (Buena práctica tenerlo) ---
    public Videojuego() {
    }

    // Getters and Setters (los que ya tenías)
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public long getIdPlataforma() { return idPlataforma; }
    public void setIdPlataforma(long idPlataforma) { this.idPlataforma = idPlataforma; }
    public String getEstadoFisico() { return estadoFisico; }
    public void setEstadoFisico(String estadoFisico) { this.estadoFisico = estadoFisico; }
    public String getFuncionalidad() { return funcionalidad; }
    public void setFuncionalidad(String funcionalidad) { this.funcionalidad = funcionalidad; }
    public String getDanosVisibles() { return danosVisibles; }
    public void setDanosVisibles(String danosVisibles) { this.danosVisibles = danosVisibles; }
    public int getCompleto() { return completo; }
    public void setCompleto(int completo) { this.completo = completo; }
    public String getFaltantes() { return faltantes; }
    public void setFaltantes(String faltantes) { this.faltantes = faltantes; }
    public String getTipoEdicion() { return tipoEdicion; }
    public void setTipoEdicion(String tipoEdicion) { this.tipoEdicion = tipoEdicion; }
    public double getPrecioCompra() { return precioCompra; }
    public void setPrecioCompra(double precioCompra) { this.precioCompra = precioCompra; }
    public double getValorActual() { return valorActual; }
    public void setValorActual(double valorActual) { this.valorActual = valorActual; }
    public int getAnioLanzamiento() { return anioLanzamiento; }
    public void setAnioLanzamiento(int anioLanzamiento) { this.anioLanzamiento = anioLanzamiento; }
    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }

    // --- MÉTODO ADICIONAL REQUERIDO POR EL DAO ---
    // Este es el método que soluciona el error "cannot find symbol"
    public boolean isCompleto() {
        // Convierte el valor int a boolean.
        // Si this.completo es 1, devuelve true. Si es 0 (u otro valor), devuelve false.
        return this.completo == 1;
    }

    // --- Implementación de Parcelable (la que ya tenías, sin cambios) ---
    protected Videojuego(Parcel in) {
        id = in.readLong();
        nombre = in.readString();
        idPlataforma = in.readLong();
        estadoFisico = in.readString();
        funcionalidad = in.readString();
        danosVisibles = in.readString();
        completo = in.readInt();
        faltantes = in.readString();
        tipoEdicion = in.readString();
        precioCompra = in.readDouble();
        valorActual = in.readDouble();
        anioLanzamiento = in.readInt();
        genero = in.readString();
        notas = in.readString();
    }

    public static final Creator<Videojuego> CREATOR = new Creator<Videojuego>() {
        @Override
        public Videojuego createFromParcel(Parcel in) {
            return new Videojuego(in);
        }

        @Override
        public Videojuego[] newArray(int size) {
            return new Videojuego[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeString(nombre);
        dest.writeLong(idPlataforma);
        dest.writeString(estadoFisico);
        dest.writeString(funcionalidad);
        dest.writeString(danosVisibles);
        dest.writeInt(completo); // Aquí se sigue usando el campo int, lo cual es correcto
        dest.writeString(faltantes);
        dest.writeString(tipoEdicion);
        dest.writeDouble(precioCompra);
        dest.writeDouble(valorActual);
        dest.writeInt(anioLanzamiento);
        dest.writeString(genero);
        dest.writeString(notas);
    }
}