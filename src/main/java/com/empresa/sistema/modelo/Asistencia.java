package com.empresa.sistema.modelo;

import java.time.LocalDate;
import java.time.LocalTime;

public class Asistencia {

    private Integer asiId;
    private Integer asiIdEmp;
    private LocalDate asiFecha;
    private LocalTime asiHoraEntrada;
    private LocalTime asiHoraSalida;
    private Integer asiMinAtraso;
    private Integer asiMinSalida;

    public Integer getAsiId() {
        return asiId;
    }

    public void setAsiId(Integer asiId) {
        this.asiId = asiId;
    }

    public Integer getAsiIdEmp() {
        return asiIdEmp;
    }

    public void setAsiIdEmp(Integer asiIdEmp) {
        this.asiIdEmp = asiIdEmp;
    }

    public LocalDate getAsiFecha() {
        return asiFecha;
    }

    public void setAsiFecha(LocalDate asiFecha) {
        this.asiFecha = asiFecha;
    }

    public LocalTime getAsiHoraEntrada() {
        return asiHoraEntrada;
    }

    public void setAsiHoraEntrada(LocalTime asiHoraEntrada) {
        this.asiHoraEntrada = asiHoraEntrada;
    }

    public LocalTime getAsiHoraSalida() {
        return asiHoraSalida;
    }

    public void setAsiHoraSalida(LocalTime asiHoraSalida) {
        this.asiHoraSalida = asiHoraSalida;
    }

    public Integer getAsiMinAtraso() {
        return asiMinAtraso;
    }

    public void setAsiMinAtraso(Integer asiMinAtraso) {
        this.asiMinAtraso = asiMinAtraso;
    }

    public Integer getAsiMinSalida() {
        return asiMinSalida;
    }

    public void setAsiMinSalida(Integer asiMinSalida) {
        this.asiMinSalida = asiMinSalida;
    }
}