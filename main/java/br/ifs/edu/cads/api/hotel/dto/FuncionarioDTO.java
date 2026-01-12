package br.ifs.edu.cads.api.hotel.dto;

import java.time.LocalDate;

public record FuncionarioDTO (

        Long id,

        String nome,

        String cpf,

        LocalDate dataNascimento,

        String telefone,

        LocalDate dataAdmissao,

        LocalDate dataDemissao,

        LocalDate dataPromocao,

        Long usuarioId
) {
}
