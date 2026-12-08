
package br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.controller.api;

import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.dto.EmprestimoRequest;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.dto.EmprestimoResponse;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.Emprestimo;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.service.EmprestimoService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/emprestimos")
public class EmprestimoApiController {

    private final EmprestimoService emprestimoService;

    public EmprestimoApiController(EmprestimoService emprestimoService) {
        this.emprestimoService = emprestimoService;
    }

    // GET - Listar todos os empréstimos
    @GetMapping
    public List<EmprestimoResponse> listarTodos() {
        return emprestimoService.listarTodos()
                .stream()
                .map(EmprestimoResponse::de)
                .toList();
    }

    // POST - Registrar empréstimo
    @PostMapping
    public ResponseEntity<EmprestimoResponse> emprestar(
            @Valid @RequestBody EmprestimoRequest request) {

        Emprestimo emprestimo = emprestimoService.emprestar(
                request.livroId(),
                request.leitorId()
        );

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(emprestimo.getId())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(EmprestimoResponse.de(emprestimo));
    }

    // PATCH - Registrar devolução
    @PatchMapping("/{id}/devolucao")
    public ResponseEntity<EmprestimoResponse> devolver(
            @PathVariable Long id) {

        Emprestimo emprestimo = emprestimoService.devolver(id);

        return ResponseEntity.ok(EmprestimoResponse.de(emprestimo));
    }

    // GET - Listar empréstimos atrasados
    @GetMapping("/atrasados")
    public List<EmprestimoResponse> listarAtrasados() {
        return emprestimoService.listarAtrasados()
                .stream()
                .map(EmprestimoResponse::de)
                .toList();
    }
}
