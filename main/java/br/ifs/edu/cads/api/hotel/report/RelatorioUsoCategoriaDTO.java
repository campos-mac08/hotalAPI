package br.ifs.edu.cads.api.hotel.report;

import java.math.BigDecimal;

public record RelatorioUsoCategoriaDTO(

        String categoria,

        Long totalReservas,

        BigDecimal taxaOcupacao

) {
}
