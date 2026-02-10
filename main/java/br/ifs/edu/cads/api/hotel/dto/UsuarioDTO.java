package br.ifs.edu.cads.api.hotel.dto;

import br.ifs.edu.cads.api.hotel.enumeration.PapelUsuario;
import jakarta.validation.constraints.NotNull;

public record UsuarioDTO (

        Long id,

        String email,

        String senha,

        PapelUsuario papel,

        @NotNull(message = "O usuário so pode ser atívo ou inatívo!")
        boolean ativo
) {
}
