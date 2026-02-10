package br.ifs.edu.cads.api.hotel.dto;

import br.ifs.edu.cads.api.hotel.enumeration.StatusQuarto;

public record QuartoDTO (

        Long id,

        int bloco,

        int andar,

        Long categoriaId,

        StatusQuarto status
) {
}
