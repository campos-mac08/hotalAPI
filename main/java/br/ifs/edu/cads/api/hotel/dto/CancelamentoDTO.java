package br.ifs.edu.cads.api.hotel.dto;

import java.time.LocalDateTime;

public record CancelamentoDTO (

        Long id,

        String motivo,

        LocalDateTime dataCancelamento,

        Long reservaId,

        Long usuarioId

) {}
