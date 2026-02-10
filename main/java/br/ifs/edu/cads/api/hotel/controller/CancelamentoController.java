package br.ifs.edu.cads.api.hotel.controller;

import br.ifs.edu.cads.api.hotel.dto.CancelamentoDTO;
import br.ifs.edu.cads.api.hotel.report.RelatorioCancelamentoDTO;
import br.ifs.edu.cads.api.hotel.service.CancelamentoService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/cancelamentos")
public class CancelamentoController {

    private final CancelamentoService cancelamentoService;

    public CancelamentoController(CancelamentoService cancelamentoService){
        this.cancelamentoService = cancelamentoService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<CancelamentoDTO> buscarPorId(@PathVariable Long id){
        CancelamentoDTO cancelamentoDTO = cancelamentoService.buscarPorId(id);
        return ResponseEntity.ok(cancelamentoDTO);
    }

    @GetMapping
    public ResponseEntity<List<CancelamentoDTO>> listarTodos(){
        List<CancelamentoDTO> cancelamentosDTO = cancelamentoService.listarTodos();
        return ResponseEntity.ok(cancelamentosDTO);
    }

    @GetMapping("/relatorio")
    public Page<RelatorioCancelamentoDTO> gerarRelatorioCancelamento(
            @RequestParam String email,
            @RequestParam String senha,
            @RequestParam String dataInicioStr,
            @RequestParam String dataFimStr,
            @RequestParam int page,
            @RequestParam int size
            ){
        LocalDateTime dataInicio = LocalDateTime.parse(dataInicioStr+"T00:00:00");
        LocalDateTime dataFim = LocalDateTime.parse(dataFimStr+"T00:00:00");



        return cancelamentoService.gerarRelatorioCancelamento(email, senha, dataInicio, dataFim, page, size);
    }

    @PostMapping
    public ResponseEntity<CancelamentoDTO> cancelarRerserva(@RequestBody CancelamentoDTO cancelamentoDTO) {
        CancelamentoDTO reservaCancelada = cancelamentoService.cancelarReserva(cancelamentoDTO);
        URI location = URI.create("/cancelamentos/" + reservaCancelada.id());
        return ResponseEntity.created(location).body(reservaCancelada);
    }
}
