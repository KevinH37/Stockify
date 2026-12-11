package sv.edu.itca.appcoleccion.models;

import android.os.Parcel;
import android.os.Parcelable;

public class Consola implements Parcelable {
    private long id;
    private String nombre;
    private String tipo; // consola o control
    private String modelo;
    private Long idPlataforma;
    private String estadoFisico;
    private String funcionalidad;
    private String danosVisibles;
    private int completo; // Mantenemos el campo como int (0 o 1)
    private String faltantes;
    private String tipoEdicion;
    private double precioCompra;
    private double valorActual;
    private String notas;
    private int anioLanzamiento;

    // --- CONSTRUCTOR VACÍO (Buena práctica tenerlo) ---
    public Consola() {
    }

    // Getters and Setters (los que ya tenías)
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public Long getIdPlataforma() { return idPlataforma; }
    public void setIdPlataforma(Long idPlataforma) { this.idPlataforma = idPlataforma; }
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
    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
    public int getAnioLanzamiento() {
        return anioLanzamiento;
    }
    public void setAnioLanzamiento(int anioLanzamiento) {
        this.anioLanzamiento = anioLanzamiento;
    }

    // --- MÉTODO ADICIONAL REQUERIDO POR EL DAO ---
    // Este es el método que soluciona el error "cannot find symbol"
    public boolean isCompleto() {
        // Convierte el valor int a boolean.
        // Si completo es 1, devuelve true. Si es 0, devuelve false.
        return this.completo == 1;
    }

    // --- Implementación de Parcelable (la que ya tenías) ---
    protected Consola(Parcel in) {
        id = in.readLong();
        nombre = in.readString();
        tipo = in.readString();
        modelo = in.readString();
        if (in.readByte() == 0) {
            idPlataforma = null;
        } else {
            idPlataforma = in.readLong();
        }
        estadoFisico = in.readString();
        funcionalidad = in.readString();
        danosVisibles = in.readString();
        completo = in.readInt();
        faltantes = in.readString();
        tipoEdicion = in.readString();
        precioCompra = in.readDouble();
        valorActual = in.readDouble();
        notas = in.readString();
    }

    public static final Creator<Consola> CREATOR = new Creator<Consola>() {
        @Override
        public Consola createFromParcel(Parcel in) {
            return new Consola(in);
        }

        @Override
        public Consola[] newArray(int size) {
            return new Consola[size];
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
        dest.writeString(tipo);
        dest.writeString(modelo);
        if (idPlataforma == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeLong(idPlataforma);
        }
        dest.writeString(estadoFisico);
        dest.writeString(funcionalidad);
        dest.writeString(danosVisibles);
        dest.writeInt(completo);
        dest.writeString(faltantes);
        dest.writeString(tipoEdicion);
        dest.writeDouble(precioCompra);
        dest.writeDouble(valorActual);
        dest.writeString(notas);
    }
}