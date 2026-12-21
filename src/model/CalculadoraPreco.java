package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculadoraPreco {

    private static final double CONSUMO_IMPRESSORA_KW = 0.15;

    public static BigDecimal calcularPrecoFinal(
            double pesoGramas,
            double tempoHoras,
            double precoKgFilamento,
            double tarifaEnergiaKwh,
            double custoHoraMaquina,
            double margemLucroPercentual) {

        double custoTotal = calcularCustoTotalBruto(
                pesoGramas, tempoHoras, precoKgFilamento, tarifaEnergiaKwh, custoHoraMaquina);
        validarNaoNegativo(margemLucroPercentual, "Margem de lucro (%)");
        double precoFinal = custoTotal * (1 + (margemLucroPercentual / 100.0));

        return BigDecimal.valueOf(precoFinal).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal calcularCustoProducao(
            double pesoGramas,
            double tempoHoras,
            double precoKgFilamento,
            double tarifaEnergiaKwh,
            double custoHoraMaquina) {

        double custoTotal = calcularCustoTotalBruto(
                pesoGramas, tempoHoras, precoKgFilamento, tarifaEnergiaKwh, custoHoraMaquina);
        return BigDecimal.valueOf(custoTotal).setScale(2, RoundingMode.HALF_UP);
    }

    private static double calcularCustoTotalBruto(
            double pesoGramas,
            double tempoHoras,
            double precoKgFilamento,
            double tarifaEnergiaKwh,
            double custoHoraMaquina) {

        validarPositivo(pesoGramas, "Peso (g)");
        validarPositivo(tempoHoras, "Tempo (horas)");
        validarNaoNegativo(precoKgFilamento, "Preço Kg do filamento");
        validarNaoNegativo(tarifaEnergiaKwh, "Tarifa de energia");
        validarNaoNegativo(custoHoraMaquina, "Custo/hora da máquina");

        double custoFilamento = (pesoGramas / 1000.0) * precoKgFilamento;
        double custoEnergia = tempoHoras * CONSUMO_IMPRESSORA_KW * tarifaEnergiaKwh;
        double custoMaquina = tempoHoras * custoHoraMaquina;
        return custoFilamento + custoEnergia + custoMaquina;
    }

    private static void validarPositivo(double valor, String campo) {
        if (Double.isNaN(valor) || Double.isInfinite(valor) || valor <= 0) {
            throw new IllegalArgumentException(campo + " deve ser um número maior que zero.");
        }
    }

    private static void validarNaoNegativo(double valor, String campo) {
        if (Double.isNaN(valor) || Double.isInfinite(valor) || valor < 0) {
            throw new IllegalArgumentException(campo + " não pode ser negativo ou inválido.");
        }
    }
}