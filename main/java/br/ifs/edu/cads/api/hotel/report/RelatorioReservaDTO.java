package br.ifs.edu.cads.api.hotel.report;


import br.ifs.edu.cads.api.hotel.enumeration.StatusReserva;

import java.time.LocalDate;

public record RelatorioReservaDTO(

    Long reservaId,

    String hospedeNome,

    String categoriaQuarto,

    LocalDate dataInicio,

    LocalDate dataFim,

    StatusReserva status
) {}
