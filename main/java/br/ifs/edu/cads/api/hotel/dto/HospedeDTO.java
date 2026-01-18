package br.ifs.edu.cads.api.hotel.dto;

import java.time.LocalDate;

public record HospedeDTO (

        Long hospedeId,

        String nome,

        String cpf,

        LocalDate dataNascimento,

        String telefone,

        Long cidadeId,

        String sigla,

        Long usuarioId

) {
}
