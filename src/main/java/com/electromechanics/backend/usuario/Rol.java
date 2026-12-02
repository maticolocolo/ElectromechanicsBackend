package com.electromechanics.backend.usuario;

/** Roles con privilegios diferenciados dentro del sistema. */
public enum Rol {
    /** Ejecuta las ordenes de trabajo en terreno, marca jornada y envia informes. */
    TECNICO,
    /** Crea y asigna ordenes, revisa informes y controla la asistencia de los tecnicos. */
    SUPERVISOR
}
