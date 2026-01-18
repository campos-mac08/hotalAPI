package br.ifs.edu.cads.api.hotel.controller;

import br.ifs.edu.cads.api.hotel.dto.HospedeDTO;
import br.ifs.edu.cads.api.hotel.service.HospedeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/hospedes")
public class HospedeController {

    private final HospedeService hospedeService;

    public HospedeController(HospedeService hospedeService) {
        this.hospedeService = hospedeService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<HospedeDTO> buscarPorId(@PathVariable Long id){
        HospedeDTO hospedeDTO = hospedeService.buscarPorId(id);
        return ResponseEntity.ok(hospedeDTO);
    }

    @GetMapping("/cpf/{cpf}")
    public ResponseEntity<HospedeDTO> buscarPorCpf(@PathVariable String cpf){
        HospedeDTO hospedeDTO = hospedeService.buscarPorCpf(cpf);
        return ResponseEntity.ok(hospedeDTO);
    }

    @GetMapping("/usuario-id/{usuarioId}")
    public ResponseEntity<HospedeDTO> buscarPorUsuarioId(@PathVariable Long usuarioId){
        HospedeDTO hospedeDTO = hospedeService.buscarPorUsuarioId(usuarioId);
        return ResponseEntity.ok(hospedeDTO);
    }

    @PostMapping
    public ResponseEntity<HospedeDTO> cadastrar(@Valid @RequestBody HospedeDTO hospedeDTO){
        HospedeDTO hospedeCriado = hospedeService.cadastrar(hospedeDTO);
        URI location = URI.create("/hospedes/" + hospedeCriado.hospedeId());
        return ResponseEntity.created(location).body(hospedeCriado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<HospedeDTO> atualizar(@PathVariable Long id, @RequestBody HospedeDTO hospedeDTO){
        HospedeDTO hAtualizado = hospedeService.atualizar(id, hospedeDTO);
        return ResponseEntity.ok(hAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<HospedeDTO> deletar(@PathVariable Long id){
        hospedeService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
