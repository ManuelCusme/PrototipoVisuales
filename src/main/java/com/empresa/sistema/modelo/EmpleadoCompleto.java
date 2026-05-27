package com.empresa.sistema.modelo;

import java.math.BigDecimal;

public class EmpleadoCompleto {

    private Integer empId;
    private BigDecimal ecSueldo;

    public Integer getEmpId() {
        return empId;
    }

    public void setEmpId(Integer empId) {
        this.empId = empId;
    }

    public BigDecimal getEcSueldo() {
        return ecSueldo;
    }

    public void setEcSueldo(BigDecimal ecSueldo) {
        this.ecSueldo = ecSueldo;
    }
}