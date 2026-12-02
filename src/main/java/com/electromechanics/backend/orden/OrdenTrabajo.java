package com.electromechanics.backend.orden;

import com.electromechanics.backend.common.EntidadBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "ORDENES_TRABAJO")
public class OrdenTrabajo extends EntidadBase {

    @Column(nullable = false, length = 100)
    private String titulo;

    @Column(nullable = false, length = 500)
    private String descripcion;

    @Column(nullable = false, length = 100)
    private String sucursal;

    @Column(nullable = false, length = 150)
    private String direccion;

    @Column(nullable = false)
    private LocalDateTime fechaProgramada;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Prioridad prioridad;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private EstadoOrden estado = EstadoOrden.PENDIENTE;

    /** Tecnico asignado (id del microservicio de usuarios). */
    @Column(nullable = false)
    private Long tecnicoId;

    /** Supervisor que creo la orden. */
    private Long supervisorId;

    public OrdenTrabajo() {
    }

    public OrdenTrabajo(String titulo, String descripcion, String sucursal, String direccion,
                        LocalDateTime fechaProgramada, Prioridad prioridad, Long tecnicoId, Long supervisorId) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.sucursal = sucursal;
        this.direccion = direccion;
        this.fechaProgramada = fechaProgramada;
        this.prioridad = prioridad;
        this.tecnicoId = tecnicoId;
        this.supervisorId = supervisorId;
        this.estado = EstadoOrden.PENDIENTE;
    }

    /** Cambia el estado solo si la transicion es valida. */
    public void cambiarEstado(EstadoOrden nuevo) {
        if (!estado.puedeCambiarA(nuevo)) {
            throw new IllegalStateException("No se puede pasar de " + estado + " a " + nuevo);
        }
        this.estado = nuevo;
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getSucursal() { return sucursal; }
    public void setSucursal(String sucursal) { this.sucursal = sucursal; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public LocalDateTime getFechaProgramada() { return fechaProgramada; }
    public void setFechaProgramada(LocalDateTime fechaProgramada) { this.fechaProgramada = fechaProgramada; }
    public Prioridad getPrioridad() { return prioridad; }
    public void setPrioridad(Prioridad prioridad) { this.prioridad = prioridad; }
    public EstadoOrden getEstado() { return estado; }
    public void setEstado(EstadoOrden estado) { this.estado = estado; }
    public Long getTecnicoId() { return tecnicoId; }
    public void setTecnicoId(Long tecnicoId) { this.tecnicoId = tecnicoId; }
    public Long getSupervisorId() { return supervisorId; }
    public void setSupervisorId(Long supervisorId) { this.supervisorId = supervisorId; }
}
