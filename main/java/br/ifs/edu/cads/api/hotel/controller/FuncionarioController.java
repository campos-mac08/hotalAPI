package br.ifs.edu.cads.api.hotel.controller;

import br.ifs.edu.cads.api.hotel.dto.FuncionarioDTO;
import br.ifs.edu.cads.api.hotel.enumeration.PapelUsuario;
import br.ifs.edu.cads.api.hotel.service.FuncionarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/funcionarios")
public class FuncionarioController {

    private final FuncionarioService funcionarioService;

    public FuncionarioController(FuncionarioService funcionarioService) {
        this.funcionarioService = funcionarioService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<FuncionarioDTO> buscarPorId(@PathVariable Long id){
        FuncionarioDTO funcionarioDTO = funcionarioService.buscarPorId(id);
        return ResponseEntity.ok(funcionarioDTO);
    }

    @GetMapping("/cpf/{cpf}")
    public ResponseEntity<FuncionarioDTO> buscarPorCpf(@PathVariable String cpf){
        FuncionarioDTO funcionarioDTO = funcionarioService.buscarPorCPF(cpf);
        return ResponseEntity.ok(funcionarioDTO);
    }

    @GetMapping("/telefone/{telefone}")
    public ResponseEntity<FuncionarioDTO> buscarPorTelefone(@PathVariable String telefone){
        FuncionarioDTO funcionarioDTO = funcionarioService.buscarPorTelefone(telefone);
        return ResponseEntity.ok(funcionarioDTO);
    }

    @GetMapping("/data-admissao/{dataAdmissao}")
    public ResponseEntity<List<FuncionarioDTO>> buscarPorDataAdmissao(@PathVariable LocalDate dataAdmissao) {
        List<FuncionarioDTO> funcionariosDTO = funcionarioService.ListarPorDataAdmissao(dataAdmissao);
        return ResponseEntity.ok(funcionariosDTO);
    }

    @GetMapping("/data-demissao/{dataDemissao}")
    public ResponseEntity<List<FuncionarioDTO>> buscarPorDataDemissao(@PathVariable LocalDate dataDemissao){
        List<FuncionarioDTO> funcionariosDTO = funcionarioService.ListarPorDataDemissao(dataDemissao);
        return ResponseEntity.ok(funcionariosDTO);
    }

    @GetMapping("/data-promocao/{dataPromocao}")
    public ResponseEntity<List<FuncionarioDTO>> buscarPorDataPromocao(@PathVariable LocalDate dataPromocao){
        List<FuncionarioDTO> funcionariosDTO = funcionarioService.ListarPorDataPromocao(dataPromocao);
        return ResponseEntity.ok(funcionariosDTO);
    }

   @GetMapping
   public ResponseEntity<List<FuncionarioDTO>> listarTodos(){
        List<FuncionarioDTO> funcionariosDTO = funcionarioService.listartodos();
        return ResponseEntity.ok(funcionariosDTO);
   }

   @PostMapping
    public ResponseEntity<FuncionarioDTO> cadastrar(@Valid @RequestBody FuncionarioDTO fDTO, PapelUsuario papel){
        FuncionarioDTO funcionarioCriado = funcionarioService.cadastrar(fDTO, papel);
        URI location = URI.create("/funcionarios/" + funcionarioCriado.id());
        return ResponseEntity.created(location).body(funcionarioCriado);
   }

   @PutMapping("/{id}/promover")
    public ResponseEntity<FuncionarioDTO> promover(@PathVariable Long id){
        FuncionarioDTO fPromovido = funcionarioService.promover(id);
        return ResponseEntity.ok(fPromovido);
   }

   @PutMapping("/{id}")
    public ResponseEntity<FuncionarioDTO> atualizar(@PathVariable Long id, @RequestBody FuncionarioDTO funcionarioDTO){
        FuncionarioDTO fAtualizado = funcionarioService.atualizar(id, funcionarioDTO);
        return ResponseEntity.ok(fAtualizado);
   }

   @PutMapping("/{id}/demitir")
    public ResponseEntity<FuncionarioDTO> demitir(@PathVariable Long id){
        FuncionarioDTO fDemitido = funcionarioService.demitir(id);
        return ResponseEntity.ok(fDemitido);
   }

   @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id){
        funcionarioService.deletar(id);
        return ResponseEntity.noContent().build();
   }
}

