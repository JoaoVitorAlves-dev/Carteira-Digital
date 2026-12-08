package com.alves.picpay.domain;

import com.alves.picpay.domain.enums.CarteiraStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "tb_carteira")
public class Carteira {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "saldo", nullable = false)
    private BigDecimal saldo = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "carteira_status", nullable = false)
    private CarteiraStatus status;

    @Version
    @Column(name = "version", nullable = false)
    private Integer version;

    public Carteira() {
    }

    public Carteira(String id, Usuario usuario, BigDecimal saldo, CarteiraStatus status, Integer version) {
        this.id = id;
        this.usuario = usuario;
        this.saldo = saldo;
        this.status = status;
        this.version = version;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public CarteiraStatus getStatus() {
        return status;
    }

    public void setStatus(CarteiraStatus status) {
        this.status = status;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}
