package com.empresa.sistema.modelo;

import java.math.BigDecimal;

public class Descuento {

    private Integer desId;
    private Integer desIdAsi;
    private BigDecimal desMonto;
    private String desConcepto;

    public Integer getDesId() {
        return desId;
    }

    public void setDesId(Integer desId) {
        this.desId = desId;
    }

    public Integer getDesIdAsi() {
        return desIdAsi;
    }

    public void setDesIdAsi(Integer desIdAsi) {
        this.desIdAsi = desIdAsi;
    }

    public BigDecimal getDesMonto() {
        return desMonto;
    }

    public void setDesMonto(BigDecimal desMonto) {
        this.desMonto = desMonto;
    }

    public String getDesConcepto() {
        return desConcepto;
    }

    public void setDesConcepto(String desConcepto) {
        this.desConcepto = desConcepto;
    }
}