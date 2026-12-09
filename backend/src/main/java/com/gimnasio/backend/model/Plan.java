package com.gimnasio.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "planes")
public class Plan {

    @Id
    private String id;

    @NotBlank(message = "El nombre del plan es obligatorio")
    @Size(max = 80, message = "El nombre del plan no puede superar 80 caracteres")
    private String nombre;

    @Min(value = 1, message = "La duración debe ser mayor a cero")
    private int duracionDias;

    @Positive(message = "El precio debe ser mayor a cero")
    private double precio;

    private boolean activo = true;

    private List<CambioPrecio> historialPrecios = new ArrayList<>();

    public Plan() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getDuracionDias() {
        return duracionDias;
    }

    public void setDuracionDias(int duracionDias) {
        this.duracionDias = duracionDias;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public List<CambioPrecio> getHistorialPrecios() {
        return historialPrecios;
    }

    public void setHistorialPrecios(List<CambioPrecio> historialPrecios) {
        this.historialPrecios = historialPrecios;
    }

    public static class CambioPrecio {

        private double precioAnterior;
        private double precioNuevo;
        private LocalDateTime fechaCambio;

        public CambioPrecio() {
        }

        public CambioPrecio(double precioAnterior, double precioNuevo) {
            this.precioAnterior = precioAnterior;
            this.precioNuevo = precioNuevo;
            this.fechaCambio = LocalDateTime.now();
        }

        public double getPrecioAnterior() {
            return precioAnterior;
        }

        public void setPrecioAnterior(double precioAnterior) {
            this.precioAnterior = precioAnterior;
        }

        public double getPrecioNuevo() {
            return precioNuevo;
        }

        public void setPrecioNuevo(double precioNuevo) {
            this.precioNuevo = precioNuevo;
        }

        public LocalDateTime getFechaCambio() {
            return fechaCambio;
        }

        public void setFechaCambio(LocalDateTime fechaCambio) {
            this.fechaCambio = fechaCambio;
        }
    }
}
