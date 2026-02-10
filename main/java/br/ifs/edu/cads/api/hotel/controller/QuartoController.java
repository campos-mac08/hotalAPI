package br.ifs.edu.cads.api.hotel.controller;

import br.ifs.edu.cads.api.hotel.dto.QuartoDTO;
import br.ifs.edu.cads.api.hotel.report.RelatorioOcupacaoDTO;
import br.ifs.edu.cads.api.hotel.service.QuartoService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/quartos")
public class QuartoController {

    private final QuartoService quartoService;

    public QuartoController(QuartoService quartoService) {
        this.quartoService = quartoService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuartoDTO> buscarPorId(@PathVariable Long id){
        QuartoDTO quartoDTO = quartoService.buscarPorId(id);
        return ResponseEntity.ok(quartoDTO);
    }

    @GetMapping
    public ResponseEntity<List<QuartoDTO>> listarTodos(){
        List<QuartoDTO> quartosDTO = quartoService.listarTodos();
        return ResponseEntity.ok(quartosDTO);
    }

    @GetMapping("/andar/{numAndar}")
    public ResponseEntity<List<QuartoDTO>> listarPorAndar(@PathVariable Integer numAndar){
        List<QuartoDTO> quartosDTO = quartoService.listarPorAndar(numAndar);
        return ResponseEntity.ok(quartosDTO);
    }

   @GetMapping("/bloco/{numBloco}")
   public ResponseEntity<List<QuartoDTO>> listarPorBloco(@PathVariable Integer numBloco){
        List<QuartoDTO> quartosDTO = quartoService.listarPorBloco(numBloco);
        return ResponseEntity.ok(quartosDTO);
   }

   @GetMapping("/relatorio/ocupacao")
   public Page<RelatorioOcupacaoDTO> gerarRelatorioOcupacao(
           @RequestParam String email,
           @RequestParam String senha,
           @RequestParam(required = false) String categoria,
           @RequestParam String status,
           @RequestParam int page,
           @RequestParam int size
   ) {
        return quartoService.gerarRelatorioOcupacao(email, senha, categoria, status, page, size);
   }

   @PostMapping
    public ResponseEntity<QuartoDTO> cadastrar(@RequestBody QuartoDTO quartoDTO){
        QuartoDTO quartoCriado = quartoService.cadastrar(quartoDTO);
        URI location = URI.create("/quarto/" + quartoCriado.id());
        return ResponseEntity.created(location).body(quartoCriado);
   }

   @PutMapping("/{id}")
    public ResponseEntity<QuartoDTO> atualizar(@PathVariable Long id, @RequestBody QuartoDTO quartoDTO){
        QuartoDTO quartoAtualizado = quartoService.atualizar(id, quartoDTO);
        return ResponseEntity.ok(quartoAtualizado);
   }

   @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id){
        quartoService.deletar(id);
        return ResponseEntity.noContent().build();
   }
}
