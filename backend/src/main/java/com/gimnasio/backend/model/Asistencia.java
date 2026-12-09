package com.gimnasio.backend.model;

import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "asistencias")
public class Asistencia {
    @Id private String id;
    private String socioId;
    private String nombreSocio;
    private LocalDateTime fechaHora;
    private String observacion;

    public Asistencia() {}
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSocioId() { return socioId; }
    public void setSocioId(String socioId) { this.socioId = socioId; }
    public String getNombreSocio() { return nombreSocio; }
    public void setNombreSocio(String nombreSocio) { this.nombreSocio = nombreSocio; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}
