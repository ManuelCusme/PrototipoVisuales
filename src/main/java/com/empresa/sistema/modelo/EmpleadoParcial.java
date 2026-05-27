package com.empresa.sistema.modelo;

import java.math.BigDecimal;

public class EmpleadoParcial {

    private Integer empId;
    private BigDecimal epValorHora;

    public Integer getEmpId() {
        return empId;
    }

    public void setEmpId(Integer empId) {
        this.empId = empId;
    }

    public BigDecimal getEpValorHora() {
        return epValorHora;
    }

    public void setEpValorHora(BigDecimal epValorHora) {
        this.epValorHora = epValorHora;
    }
}