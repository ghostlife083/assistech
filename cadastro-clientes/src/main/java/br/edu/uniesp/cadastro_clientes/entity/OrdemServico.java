package br.edu.uniesp.cadastro_clientes.entity;

import jakarta.persistence.*;

@Entity
@Table(name="ordens_servico")
public class OrdemServico {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "equipamento_id", nullable = false)
    private Equipamento equipamento;
    @Column(nullable = false)
    private String defeito;
    @Column(nullable = false, precision = 12, scale = 2)
    private java.math.BigDecimal valor;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusOrdem status;
    @Column(nullable = false)
    private java.time.LocalDate dataEntrada;
    private java.time.LocalDate dataConclusao;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Equipamento getEquipamento() { return equipamento; }
    public void setEquipamento(Equipamento equipamento) { this.equipamento = equipamento; }
    public String getDefeito() { return defeito; }
    public void setDefeito(String defeito) { this.defeito = defeito; }
    public java.math.BigDecimal getValor() { return valor; }
    public void setValor(java.math.BigDecimal valor) { this.valor = valor; }
    public StatusOrdem getStatus() { return status; }
    public void setStatus(StatusOrdem status) { this.status = status; }
    public java.time.LocalDate getDataEntrada() { return dataEntrada; }
    public void setDataEntrada(java.time.LocalDate dataEntrada) { this.dataEntrada = dataEntrada; }
    public java.time.LocalDate getDataConclusao() { return dataConclusao; }
    public void setDataConclusao(java.time.LocalDate dataConclusao) { this.dataConclusao = dataConclusao; }
}
