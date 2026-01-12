package br.ifs.edu.cads.api.hotel.dto;

import br.ifs.edu.cads.api.hotel.enumeration.PapelUsuario;

public record UsuarioDTO (

        Long id,

        String email,

        String senha,

        PapelUsuario papel,

        boolean ativo
) {
}
