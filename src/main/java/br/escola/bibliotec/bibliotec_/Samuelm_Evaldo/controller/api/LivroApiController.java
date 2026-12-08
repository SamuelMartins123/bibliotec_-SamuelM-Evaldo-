
package br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.controller.api;

import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.dto.LivroResponse;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.Livro;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.service.LivroService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/livros")
public class LivroApiController {

    private final LivroService livroService;

    public LivroApiController(LivroService livroService) {
        this.livroService = livroService;
    }

    // Listar todos os livros
    @GetMapping
    public List<LivroResponse> listarTodos() {
        return livroService.listarTodos()
                .stream()
                .map(LivroResponse::de)
                .toList();
    }

    // Buscar livro pelo ID
    @GetMapping("/{id}")
    public ResponseEntity<LivroResponse> buscarPorId(@PathVariable Long id) {

        try {
            Livro livro = livroService.buscarPorId(id);

            return ResponseEntity.ok(LivroResponse.de(livro));

        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
