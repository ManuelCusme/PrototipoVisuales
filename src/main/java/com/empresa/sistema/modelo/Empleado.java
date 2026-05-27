package com.empresa.sistema.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Empleado {

    private Integer empId;
    private String empCedula;
    private String empNombre;
    private String empApellido;
    private String empTipo;
    private LocalDate empFecha;
    private boolean empActivo;
    private BigDecimal sueldoCompleto;
    private BigDecimal valorHora;

    public Integer getEmpId() {
        return empId;
    }

    public void setEmpId(Integer empId) {
        this.empId = empId;
    }

    public String getEmpCedula() {
        return empCedula;
    }

    public void setEmpCedula(String empCedula) {
        this.empCedula = empCedula;
    }

    public String getEmpNombre() {
        return empNombre;
    }

    public void setEmpNombre(String empNombre) {
        this.empNombre = empNombre;
    }

    public String getEmpApellido() {
        return empApellido;
    }

    public void setEmpApellido(String empApellido) {
        this.empApellido = empApellido;
    }

    public String getEmpTipo() {
        return empTipo;
    }

    public void setEmpTipo(String empTipo) {
        this.empTipo = empTipo;
    }

    public LocalDate getEmpFecha() {
        return empFecha;
    }

    public void setEmpFecha(LocalDate empFecha) {
        this.empFecha = empFecha;
    }

    public boolean isEmpActivo() {
        return empActivo;
    }

    public void setEmpActivo(boolean empActivo) {
        this.empActivo = empActivo;
    }

    public BigDecimal getSueldoCompleto() {
        return sueldoCompleto;
    }

    public void setSueldoCompleto(BigDecimal sueldoCompleto) {
        this.sueldoCompleto = sueldoCompleto;
    }

    public BigDecimal getValorHora() {
        return valorHora;
    }

    public void setValorHora(BigDecimal valorHora) {
        this.valorHora = valorHora;
    }
}