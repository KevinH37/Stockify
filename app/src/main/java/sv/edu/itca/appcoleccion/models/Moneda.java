package sv.edu.itca.appcoleccion.models;

public class Moneda {
    private int id;
    private String titulo;
    private String paisOrigen;
    private Integer anioAcunacion;     // puede venir null
    private String denominacion;
    private String material;
    private String ceca;               // opcional
    private String estadoConservacion; // p.ej. “SC”, “EBC”, “MBC”, etc.
    private Double valorEstimado;      // puede ser null/0
    private String notas;

    // Getters/Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getPaisOrigen() { return paisOrigen; }
    public void setPaisOrigen(String paisOrigen) { this.paisOrigen = paisOrigen; }

    public Integer getAnioAcunacion() { return anioAcunacion; }
    public void setAnioAcunacion(Integer anioAcunacion) { this.anioAcunacion = anioAcunacion; }

    public String getDenominacion() { return denominacion; }
    public void setDenominacion(String denominacion) { this.denominacion = denominacion; }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    public String getCeca() { return ceca; }
    public void setCeca(String ceca) { this.ceca = ceca; }

    public String getEstadoConservacion() { return estadoConservacion; }
    public void setEstadoConservacion(String estadoConservacion) { this.estadoConservacion = estadoConservacion; }

    public Double getValorEstimado() { return valorEstimado; }
    public void setValorEstimado(Double valorEstimado) { this.valorEstimado = valorEstimado; }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
}
