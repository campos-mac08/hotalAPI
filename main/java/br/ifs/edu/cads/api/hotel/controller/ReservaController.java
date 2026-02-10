package br.ifs.edu.cads.api.hotel.controller;

import br.ifs.edu.cads.api.hotel.dto.*;
import br.ifs.edu.cads.api.hotel.enumeration.FormaPagamento;
import br.ifs.edu.cads.api.hotel.report.*;
import br.ifs.edu.cads.api.hotel.service.ReservaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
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

    @GetMapping("/{id}")
    public ResponseEntity<ReservaDTO> buscarPorId(@PathVariable Long id){
        ReservaDTO reservaDTO = reservaService.buscarPorId(id);

        return ResponseEntity.ok(reservaDTO);
    }

    @GetMapping("/hospede/{hospedeId}")
    public ResponseEntity<List<ReservaDTO>> buscarPorHospede(@PathVariable Long hospedeId){
        List<ReservaDTO> reservasHospede = reservaService.buscarPorHospede(hospedeId);

        return ResponseEntity.ok(reservasHospede);
    }

    @GetMapping("/{dataInicio}")
    public ResponseEntity<List<ReservaDTO>> buscarPorDataInicio(@PathVariable LocalDate dataInicio){
        List<ReservaDTO> reservasPorDataInicio = reservaService.buscarPorDataInicio(dataInicio);

        return ResponseEntity.ok(reservasPorDataInicio);
    }

    @GetMapping("/quartos/{quartoId}")
    public ResponseEntity<List<ReservaDTO>> buscarPorQuarto(@PathVariable Long quartoId){
        List<ReservaDTO> reservasPorQuarto = reservaService.buscarPorQuarto(quartoId);

        return ResponseEntity.ok(reservasPorQuarto);
    }

    @GetMapping
    public ResponseEntity<List<ReservaDTO>> listarTodas(){
        List<ReservaDTO> reservas = reservaService.listarTodas();
        return ResponseEntity.ok(reservas);
    }

    @GetMapping("/relatorio")
    public List<RelatorioReservaDTO> gerarRelatorioReservas(
            @RequestParam String email,
            @RequestParam String senha,
            @RequestParam String dataInicioStr,
            @RequestParam String dataFimStr
    ){
        LocalDate dataInicio = LocalDate.parse(dataInicioStr);
        LocalDate dataFim = LocalDate.parse(dataFimStr);
        return reservaService.gerarRelatorioReserva(email, senha, dataInicio, dataFim);
    }

    @GetMapping("/relatorio/forma-de-pagamento")
    public Page<RelatorioFormaPagamentoDTO> gerarRelatorioFormaPagamento(
            @RequestParam String email,
            @RequestParam String senha,
            @RequestParam FormaPagamento pagamento,
            @RequestParam LocalDate dataInicio,
            @RequestParam LocalDate dataFim,
            @RequestParam int page,
            @RequestParam int size
    ){
        return reservaService.gerarRelatorioFormaPagamento(email, senha, pagamento, dataInicio, dataFim, page, size);
    }

    @GetMapping("/relatorio/faturamento")
    public RelatorioFaturamentoDTO gerarRelatorioFaturamento(
            @RequestParam String email,
            @RequestParam String senha,
            @RequestParam LocalDate dataInicio,
            @RequestParam LocalDate dataFim
    ){

        return reservaService.gerarRelatorioFaturamento(email, senha, dataInicio, dataFim);
    }

    @GetMapping("/historico/hospede")
    public Page<RelatorioHistoricoHospedeDTO> gerarRelatorioReservasPorHospede(
            @RequestParam String email,
            @RequestParam String senha,
            @RequestParam Long hospedeId,
            @RequestParam LocalDate dataInicio,
            @RequestParam LocalDate dataFim,
            @RequestParam int page,
            @RequestParam int size
    ) {

        return reservaService.gerarRelatorioReservasPorHospede(email, senha, hospedeId, page, size);
    }

    @GetMapping("/relatorio/uso-categoria")
    public List<RelatorioUsoCategoriaDTO> gerarRelatorioUsoCateogriae(
            @RequestParam String email,
            @RequestParam String senha,
            @RequestParam LocalDate dataInicio,
            @RequestParam LocalDate dataFim
    ){

        return reservaService.gerarRelatorioUsoCategoria(email, senha, dataInicio, dataFim);
    }




        @Operation(summary = "Cadastrar uma nova reserva", description = "Cadastra uma nova reserva com os dados fornecidos no corpo da requisição.")
    @ApiResponse(responseCode = "201", description = "Reservas cadastrada com sucesso")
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

    @PutMapping("/{id}/check-in")
    public ResponseEntity<ReservaDTO> realizarCheckin(@PathVariable Long id, @RequestParam Long funcionarioId, @RequestBody List<HospedeDTO> hospedesDTO){
        ReservaDTO checkin = reservaService.realizarCheckin(id, funcionarioId, hospedesDTO);
        return ResponseEntity.ok(checkin);
    }

    @PutMapping("/{id}/check-out")
    public ResponseEntity<ReservaDTO> realizarCheckout(@PathVariable Long id, @RequestParam Long funcionarioId){
        ReservaDTO checkout = reservaService.realizarCheckout(id, funcionarioId);
        return ResponseEntity.ok(checkout);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id){
        reservaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
