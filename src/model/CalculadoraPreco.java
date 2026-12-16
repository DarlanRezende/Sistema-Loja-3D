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
            double margemLucroPercentual) {

        double custoFilamento = (pesoGramas / 1000.0) * precoKgFilamento;
        double custoEnergia = tempoHoras * CONSUMO_IMPRESSORA_KW * tarifaEnergiaKwh;
        double custoTotal = custoFilamento + custoEnergia;
        double precoFinal = custoTotal * (1 + (margemLucroPercentual / 100.0));

        return BigDecimal.valueOf(precoFinal).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal calcularCustoProducao(
            double pesoGramas,
            double tempoHoras,
            double precoKgFilamento,
            double tarifaEnergiaKwh) {

        double custoFilamento = (pesoGramas / 1000.0) * precoKgFilamento;
        double custoEnergia = tempoHoras * CONSUMO_IMPRESSORA_KW * tarifaEnergiaKwh;
        double custoTotal = custoFilamento + custoEnergia;

        return BigDecimal.valueOf(custoTotal).setScale(2, RoundingMode.HALF_UP);
    }
}