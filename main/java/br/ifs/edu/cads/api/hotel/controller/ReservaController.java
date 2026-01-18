package br.ifs.edu.cads.api.hotel.controller;

import br.ifs.edu.cads.api.hotel.dto.ReservaDTO;
import br.ifs.edu.cads.api.hotel.service.ReservaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping("/{hospedeId}")
    public ResponseEntity<ReservaDTO> buscarPorId(@PathVariable Long id){
        ReservaDTO reservaDTO = reservaService.buscarPorId(id);

        return ResponseEntity.ok(reservaDTO);
    }

    @GetMapping("/{hospedeId}")
    public ResponseEntity<List<ReservaDTO>> buscarPorHospede(@PathVariable Long hospedeId){
        List<ReservaDTO> reservasHospede = reservaService.buscarPorHospede(hospedeId);

        return ResponseEntity.ok(reservasHospede);
    }

    @GetMapping("/{dataInicio}")
    public ResponseEntity<List<ReservaDTO>> buscarPorDataInicio(@PathVariable LocalDate dataInicio){
        List<ReservaDTO> reservasPorDataInicio = reservaService.buscarPorDataInicio(dataInicio);

        return ResponseEntity.ok(reservasPorDataInicio);
    }

    @GetMapping("/{quartoId}")
    public ResponseEntity<List<ReservaDTO>> buscarPorQuarto(@PathVariable Long quartoId){
        List<ReservaDTO> reservasPorQuarto = reservaService.buscarPorQuarto(quartoId);

        return ResponseEntity.ok(reservasPorQuarto);
    }

    @Operation(summary = "Criar uma nova cidade", description = "Cria uma nova cidade com os dados fornecidos no corpo da requisição.")
    @ApiResponse(responseCode = "201", description = "Cidade criada com sucesso")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "400", description = "Requisição inválida. Verifique os dados fornecidos."),
            @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    @PostMapping
    public ResponseEntity<ReservaDTO> cadastrar(@Valid @RequestBody ReservaDTO reservaDTO){
        ReservaDTO reservaCriada = reservaService.cadastrarReserva(reservaDTO);
        URI location = URI.create("/reserva/" + reservaDTO.id());
        return ResponseEntity.created(location).body(reservaCriada);
    }



}
