package br.ifs.edu.cads.api.hotel.controller;

import br.ifs.edu.cads.api.hotel.dto.CategoriaQuartoDTO;
import br.ifs.edu.cads.api.hotel.service.CategoriaQuartoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/categoria-quarto")
public class CategoriaQuartoController {

    private final CategoriaQuartoService categoriaQuartoService;

    public CategoriaQuartoController(CategoriaQuartoService categoriaQuartoService) {
        this.categoriaQuartoService = categoriaQuartoService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaQuartoDTO> buscarPorId(@PathVariable Long id){
        CategoriaQuartoDTO cQDTO = categoriaQuartoService.buscarPorId(id);
        return ResponseEntity.ok(cQDTO);
    }

    @GetMapping("/nome/{nome}")
    public ResponseEntity<CategoriaQuartoDTO> buscarPorNome(@PathVariable String nome){
        CategoriaQuartoDTO cQDTO = categoriaQuartoService.buscarPorNome(nome);
        return ResponseEntity.ok(cQDTO);
    }

    @GetMapping
    public ResponseEntity<List<CategoriaQuartoDTO>> listarTodos(){
        List<CategoriaQuartoDTO> cQDTOs = categoriaQuartoService.listarTodos();
        return ResponseEntity.ok(cQDTOs);
    }

    @PostMapping
    public ResponseEntity<CategoriaQuartoDTO> cadastrar(@RequestBody CategoriaQuartoDTO categoriaQuartoDTO){
        CategoriaQuartoDTO categoriaCriada = categoriaQuartoService.cadastrar(categoriaQuartoDTO);
        URI location = URI.create("/categoria-quarto/" + categoriaCriada.id());
        return ResponseEntity.created(location).body(categoriaCriada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoriaQuartoDTO> atualizar(@PathVariable Long id, @RequestBody CategoriaQuartoDTO categoriaQuartoDTO){
        CategoriaQuartoDTO categoriaAtualizada = categoriaQuartoService.atualizar(id, categoriaQuartoDTO);
        return ResponseEntity.ok(categoriaAtualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id){
        categoriaQuartoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
