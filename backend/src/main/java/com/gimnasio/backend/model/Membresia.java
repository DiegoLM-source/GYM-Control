package com.gimnasio.backend.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "membresias")
public class Membresia {

    @Id
    private String id;

    private String socioId;
    private String nombreSocio;
    private String documentoSocio;

    private String planId;
    private String nombrePlan;
    private String renovacionDeMembresiaId;

    private int duracionDiasContratada;

    private LocalDate fechaInicio;
    private LocalDate fechaVencimiento;

    private BigDecimal precioContratado;

    private String estado = "PENDIENTE_PAGO";

    public Membresia() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSocioId() {
        return socioId;
    }

    public void setSocioId(String socioId) {
        this.socioId = socioId;
    }

    public String getNombreSocio() {
        return nombreSocio;
    }

    public void setNombreSocio(String nombreSocio) {
        this.nombreSocio = nombreSocio;
    }

    public String getDocumentoSocio() {
        return documentoSocio;
    }

    public void setDocumentoSocio(String documentoSocio) {
        this.documentoSocio = documentoSocio;
    }

    public String getPlanId() {
        return planId;
    }

    public void setPlanId(String planId) {
        this.planId = planId;
    }

    public String getNombrePlan() {
        return nombrePlan;
    }

    public void setNombrePlan(String nombrePlan) {
        this.nombrePlan = nombrePlan;
    }

    public String getRenovacionDeMembresiaId() {
        return renovacionDeMembresiaId;
    }

    public void setRenovacionDeMembresiaId(String renovacionDeMembresiaId) {
        this.renovacionDeMembresiaId = renovacionDeMembresiaId;
    }

    public int getDuracionDiasContratada() {
        return duracionDiasContratada;
    }

    public void setDuracionDiasContratada(int duracionDiasContratada) {
        this.duracionDiasContratada = duracionDiasContratada;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public BigDecimal getPrecioContratado() {
        return precioContratado;
    }

    public void setPrecioContratado(BigDecimal precioContratado) {
        this.precioContratado = precioContratado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
