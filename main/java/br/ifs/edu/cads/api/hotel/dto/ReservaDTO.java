package br.ifs.edu.cads.api.hotel.dto;

import br.ifs.edu.cads.api.hotel.enumeration.FormaPagamento;
import br.ifs.edu.cads.api.hotel.enumeration.StatusReserva;

import java.time.LocalDate;
import java.util.List;

public record ReservaDTO (

        Long id,

        List<Long> quartosIds,

        Long hospedeId,

        Long funcionarioId,

        List<Long> convidadosIds,

        LocalDate dataInicio,

        LocalDate dataFim,

        FormaPagamento pagamento
) {
}
