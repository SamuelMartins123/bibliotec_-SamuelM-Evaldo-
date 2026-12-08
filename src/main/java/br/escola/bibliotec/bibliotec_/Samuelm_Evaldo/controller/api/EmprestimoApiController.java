package br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.controller.api;

import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.dto.EmprestimoRequest;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.dto.EmprestimoResponse;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.dto.ErroResponse;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.exception.RegraNegocioException;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.Emprestimo;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.service.EmprestimoService;

import org.springframework.http.HttpStatus;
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

    // POST - Registrar empréstimo
    @PostMapping
    public ResponseEntity<?> emprestar(@RequestBody EmprestimoRequest request) {
        try {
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

        } catch (RegraNegocioException e) {
            return erro(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
        }
    }

    // PATCH - Registrar devolução
    @PatchMapping("/{id}/devolucao")
    public ResponseEntity<?> devolver(@PathVariable Long id) {

        if (!emprestimoService.existe(id)) {
            return ResponseEntity.notFound().build();
        }

        try {
            Emprestimo emprestimo = emprestimoService.devolver(id);

            return ResponseEntity.ok(EmprestimoResponse.de(emprestimo));

        } catch (RegraNegocioException e) {
            return erro(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
        }
    }

    // GET - Listar empréstimos atrasados
    @GetMapping("/atrasados")
    public List<EmprestimoResponse> listarAtrasados() {
        return emprestimoService.listarAtrasados()
                .stream()
                .map(EmprestimoResponse::de)
                .toList();
    }

    private ResponseEntity<ErroResponse> erro(
            HttpStatus status,
            String mensagem
    ) {
        return ResponseEntity
                .status(status)
                .body(ErroResponse.de(status, mensagem));
    }
}