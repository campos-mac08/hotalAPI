package br.ifs.edu.cads.api.hotel.report;

import br.ifs.edu.cads.api.hotel.enumeration.StatusReserva;

import java.math.BigDecimal;
import java.time.LocalDate;


public record RelatorioHistoricoHospedeDTO(

        LocalDate dataInicio,

        LocalDate dataFim,

        String categoria,

        StatusReserva status,

        BigDecimal valorPago
) {
}
