package br.ifs.edu.cads.api.hotel.controller;

import br.ifs.edu.cads.api.hotel.dto.CancelamentoDTO;
import br.ifs.edu.cads.api.hotel.dto.ReservaDTO;
import br.ifs.edu.cads.api.hotel.service.CancelamentoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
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

    @PostMapping
    public ResponseEntity<CancelamentoDTO> cancelarRerserva(@RequestBody CancelamentoDTO cancelamentoDTO) {
        CancelamentoDTO reservaCancelada = new CancelamentoDTO(cancelamentoDTO.id(), cancelamentoDTO.motivo(), LocalDate.now(), cancelamentoDTO.reservaId());
        return ResponseEntity.status(201).body(reservaCancelada);
    }
}
