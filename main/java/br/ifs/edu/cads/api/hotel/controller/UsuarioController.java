package br.ifs.edu.cads.api.hotel.controller;

import br.ifs.edu.cads.api.hotel.dto.UsuarioDTO;
import br.ifs.edu.cads.api.hotel.enumeration.PapelUsuario;
import br.ifs.edu.cads.api.hotel.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/{hospedeId}")
    public ResponseEntity<UsuarioDTO> buscarPorId(@PathVariable Long id){
        UsuarioDTO uDTO = usuarioService.buscarPorId(id);
        return ResponseEntity.ok(uDTO);
    }

    @GetMapping("/e-mail/{email}")
    public ResponseEntity<UsuarioDTO> buscarPorEmail(@PathVariable String email){
        UsuarioDTO uDTO = usuarioService.buscarPorEmail(email);
        return ResponseEntity.ok(uDTO);
    }

    @GetMapping("/papel/{papel}")
    public ResponseEntity<List<UsuarioDTO>> listarPorPapel(@PathVariable PapelUsuario papel){
        List<UsuarioDTO> uDTOs = usuarioService.buscarPorPapel(papel);
        return ResponseEntity.ok(uDTOs);
    }

    @GetMapping
    public ResponseEntity<List<UsuarioDTO>> listarTodos(){
        List<UsuarioDTO> uDTOs = usuarioService.listarTodos();
        return ResponseEntity.ok(uDTOs);
    }

    @Operation(summary = "Cadastrar novo usuário", description = "Cria um novo usuário com os dados fornecidos no corpo da requisição.")
    @ApiResponse(responseCode = "201", description = "Usuário criado com sucesso")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "400", description = "Requisição inválida. Verifique os dados fornecidos."),
            @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    @PostMapping
    public ResponseEntity<UsuarioDTO> criar(@Valid @RequestBody UsuarioDTO uDTO){
        UsuarioDTO usuarioCriado = usuarioService.criar(uDTO);
        URI location = URI.create("/usuarios/" + usuarioCriado.id());
        return ResponseEntity.created(location).body(usuarioCriado);
    }

    @PutMapping("/{hospedeId}")
    public ResponseEntity<UsuarioDTO> atualizar(@PathVariable Long id, @Valid @RequestBody UsuarioDTO uDTO){
        uDTO = usuarioService.atualizar(id, uDTO);
        return ResponseEntity.ok(uDTO);
    }

    @DeleteMapping("/{hospedeId}")
    public ResponseEntity<Void> deletar(@PathVariable Long id){
        usuarioService.deletar(id);
        return ResponseEntity.noContent().build();
    }

}
