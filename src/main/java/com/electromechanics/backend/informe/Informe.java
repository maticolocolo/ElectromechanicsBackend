package com.electromechanics.backend.informe;

import com.electromechanics.backend.common.EntidadBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

/** Informe tecnico que el tecnico envia al terminar una orden. */
@Entity
@Table(name = "INFORMES")
public class Informe extends EntidadBase {

    @Column(nullable = false)
    private Long ordenId;

    @Column(nullable = false)
    private Long tecnicoId;

    @Column(nullable = false, length = 1000)
    private String trabajoRealizado;

    @Column(length = 300)
    private String repuestos;

    @Column(length = 500)
    private String observaciones;

    /** Fotografia de evidencia en Base64 (JPEG comprimido). */
    @Lob
    private String fotoBase64;

    private Double latitud;

    private Double longitud;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private EstadoRevision estadoRevision = EstadoRevision.PENDIENTE;

    @Column(length = 300)
    private String comentarioSupervisor;

    public Informe() {
    }

    public Informe(Long ordenId, Long tecnicoId, String trabajoRealizado, String repuestos,
                   String observaciones, String fotoBase64, Double latitud, Double longitud) {
        this.ordenId = ordenId;
        this.tecnicoId = tecnicoId;
        this.trabajoRealizado = trabajoRealizado;
        this.repuestos = repuestos;
        this.observaciones = observaciones;
        this.fotoBase64 = fotoBase64;
        this.latitud = latitud;
        this.longitud = longitud;
        this.estadoRevision = EstadoRevision.PENDIENTE;
    }

    public Long getOrdenId() { return ordenId; }
    public void setOrdenId(Long ordenId) { this.ordenId = ordenId; }
    public Long getTecnicoId() { return tecnicoId; }
    public void setTecnicoId(Long tecnicoId) { this.tecnicoId = tecnicoId; }
    public String getTrabajoRealizado() { return trabajoRealizado; }
    public void setTrabajoRealizado(String trabajoRealizado) { this.trabajoRealizado = trabajoRealizado; }
    public String getRepuestos() { return repuestos; }
    public void setRepuestos(String repuestos) { this.repuestos = repuestos; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public String getFotoBase64() { return fotoBase64; }
    public void setFotoBase64(String fotoBase64) { this.fotoBase64 = fotoBase64; }
    public Double getLatitud() { return latitud; }
    public void setLatitud(Double latitud) { this.latitud = latitud; }
    public Double getLongitud() { return longitud; }
    public void setLongitud(Double longitud) { this.longitud = longitud; }
    public EstadoRevision getEstadoRevision() { return estadoRevision; }
    public void setEstadoRevision(EstadoRevision estadoRevision) { this.estadoRevision = estadoRevision; }
    public String getComentarioSupervisor() { return comentarioSupervisor; }
    public void setComentarioSupervisor(String comentarioSupervisor) { this.comentarioSupervisor = comentarioSupervisor; }
}
