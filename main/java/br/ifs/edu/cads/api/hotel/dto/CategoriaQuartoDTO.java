package br.ifs.edu.cads.api.hotel.dto;

import br.ifs.edu.cads.api.hotel.enumeration.Posicao;

import java.math.BigDecimal;
import java.util.List;


public record CategoriaQuartoDTO (

        Long id,

        String nome,

        String descricao,

        int max_hospedes,

        BigDecimal valorDiaria,

        Posicao posicao,

        List<Long> comodidadesIds
) {}
