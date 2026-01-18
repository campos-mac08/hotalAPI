package br.ifs.edu.cads.api.hotel.dto;

import java.time.LocalDate;

public record CancelamentoDTO (

        Long id,

        String motivo,

        LocalDate dataCancelamento,

        Long reservaId

) {}
