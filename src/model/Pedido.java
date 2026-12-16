package model;

import java.math.BigDecimal;

public class Pedido {
    private int id;
    private int clienteId;
    private String nomeCliente;
    private String nomePeca;
    private String tipoFilamento;
    private double pesoGramas;
    private double tempoHoras;
    private BigDecimal valorTotal;
    private String statusProducao;
    private String tagFinanceira;

    public Pedido() {
        this.valorTotal = BigDecimal.ZERO;
        this.statusProducao = "Confirmado";
        this.tagFinanceira = "Aguardando Pagamento";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getClienteId() { return clienteId; }
    public void setClienteId(int clienteId) { this.clienteId = clienteId; }

    public String getNomeCliente() { return nomeCliente; }
    public void setNomeCliente(String nomeCliente) { this.nomeCliente = nomeCliente; }

    public String getNomePeca() { return nomePeca; }
    public void setNomePeca(String nomePeca) { this.nomePeca = nomePeca; }

    public String getTipoFilamento() { return tipoFilamento; }
    public void setTipoFilamento(String tipoFilamento) { this.tipoFilamento = tipoFilamento; }

    public double getPesoGramas() { return pesoGramas; }
    public void setPesoGramas(double pesoGramas) { this.pesoGramas = pesoGramas; }

    public double getTempoHoras() { return tempoHoras; }
    public void setTempoHoras(double tempoHoras) { this.tempoHoras = tempoHoras; }

    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }

    public String getStatusProducao() { return statusProducao; }
    public void setStatusProducao(String statusProducao) { this.statusProducao = statusProducao; }

    public String getTagFinanceira() { return tagFinanceira; }
    public void setTagFinanceira(String tagFinanceira) { this.tagFinanceira = tagFinanceira; }
}