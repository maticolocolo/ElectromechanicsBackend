package com.electromechanics.backend.asistencia;

import com.electromechanics.backend.common.EntidadBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

/**
 * Marcacion de jornada con GPS. La hora la pone el SERVIDOR (fechaCreacion),
 * asi el tecnico no puede adulterarla cambiando la hora del telefono.
 */
@Entity
@Table(name = "MARCACIONES")
public class Marcacion extends EntidadBase {

    @Column(nullable = false)
    private Long tecnicoId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoMarcacion tipo;

    @Column(nullable = false)
    private Double latitud;

    @Column(nullable = false)
    private Double longitud;

    public Marcacion() {
    }

    public Marcacion(Long tecnicoId, TipoMarcacion tipo, Double latitud, Double longitud) {
        this.tecnicoId = tecnicoId;
        this.tipo = tipo;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public Long getTecnicoId() { return tecnicoId; }
    public void setTecnicoId(Long tecnicoId) { this.tecnicoId = tecnicoId; }
    public TipoMarcacion getTipo() { return tipo; }
    public void setTipo(TipoMarcacion tipo) { this.tipo = tipo; }
    public Double getLatitud() { return latitud; }
    public void setLatitud(Double latitud) { this.latitud = latitud; }
    public Double getLongitud() { return longitud; }
    public void setLongitud(Double longitud) { this.longitud = longitud; }
}
