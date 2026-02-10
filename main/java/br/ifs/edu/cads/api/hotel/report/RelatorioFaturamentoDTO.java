package br.ifs.edu.cads.api.hotel.report;

import java.math.BigDecimal;

public record RelatorioFaturamentoDTO(

        BigDecimal totalBruto,

        BigDecimal totalDescontos,

        BigDecimal totalLiquido
) {
}
