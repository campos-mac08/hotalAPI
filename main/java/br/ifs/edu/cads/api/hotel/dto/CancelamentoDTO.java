package br.ifs.edu.cads.api.hotel.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record CancelamentoDTO (

        Long id,

        String motivo,

        LocalDate dataCancelamento,

        Long reservaId

) {}
