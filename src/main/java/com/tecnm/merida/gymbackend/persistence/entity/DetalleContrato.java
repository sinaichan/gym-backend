package com.tecnm.merida.gymbackend.persistence.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "detalles_contrato")
public class DetalleContrato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "contrato_id", nullable = false)
    @JsonBackReference
    private ContratoMembresia contrato;

    @ManyToOne(optional = false)
    @JoinColumn(name = "plan_membresia_id", nullable = false)
    private PlanMembresia planMembresia;

    @Column(nullable = false)
    private Integer cantidad = 1;

    @Column(name = "precio_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario = BigDecimal.ZERO;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;

    public DetalleContrato() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ContratoMembresia getContrato() {
        return contrato;
    }

    public void setContrato(ContratoMembresia contrato) {
        this.contrato = contrato;
    }

    public PlanMembresia getPlanMembresia() {
        return planMembresia;
    }

    public void setPlanMembresia(PlanMembresia planMembresia) {
        this.planMembresia = planMembresia;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}