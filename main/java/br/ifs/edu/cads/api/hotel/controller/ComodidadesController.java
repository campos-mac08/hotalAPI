package br.ifs.edu.cads.api.hotel.controller;

import br.ifs.edu.cads.api.hotel.dto.ComodidadesDTO;
import br.ifs.edu.cads.api.hotel.service.ComodidadesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/comodidades")
public class ComodidadesController {

    private final ComodidadesService comodidadesService;

    public ComodidadesController(ComodidadesService comodidadesService) {
        this.comodidadesService = comodidadesService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComodidadesDTO> buscarPorId(@PathVariable Long id){
        ComodidadesDTO comodidadesDTO = comodidadesService.buscarPorId(id);
        return ResponseEntity.ok(comodidadesDTO);
    }

    @GetMapping("/{nome}")
    public ResponseEntity<ComodidadesDTO> buscarPorNome(@PathVariable String nome){
        ComodidadesDTO comodidadesDTO = comodidadesService.buscarPorNome(nome);
        return ResponseEntity.ok(comodidadesDTO);
    }

    @GetMapping
    public ResponseEntity<List<ComodidadesDTO>> listarTodas(){
        List<ComodidadesDTO> comodidadesDTO = comodidadesService.listarTodas();
        return ResponseEntity.ok(comodidadesDTO);
    }

    @Operation(summary = "Cadastrar uma nova comodidade", description = "Cadastra uma nova ccomodidade com os dados fornecidos no corpo da requisição.")
    @ApiResponse(responseCode = "201", description = "Comodidade cadastrada com sucesso")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "400", description = "Requisição inválida. Verifique os dados fornecidos."),
            @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    @PostMapping
    public ResponseEntity<ComodidadesDTO> criar(@Valid @RequestBody ComodidadesDTO comodidadesDTO){
        ComodidadesDTO comodidadeCriada = comodidadesService.criar(comodidadesDTO);
        URI location = URI.create("/comodidades/" + comodidadeCriada.id());
        return ResponseEntity.created(location).body(comodidadeCriada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ComodidadesDTO> atualizar(@PathVariable Long id, @RequestBody ComodidadesDTO comodidadesDTO){
        comodidadesDTO = comodidadesService.atualizar(id, comodidadesDTO);
        return ResponseEntity.ok(comodidadesDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ComodidadesDTO> deletar(@PathVariable Long id){
        comodidadesService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
