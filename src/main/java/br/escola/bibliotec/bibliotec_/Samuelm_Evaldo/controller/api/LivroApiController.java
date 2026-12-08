
package br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.controller.api;

import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.dto.ErroResponse;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.dto.LivroRequest;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.dto.LivroResponse;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.exception.RegraNegocioException;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.Categoria;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.Livro;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.service.CategoriaService;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.service.LivroService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/livros")
public class LivroApiController {

    private final LivroService livroService;
    private final CategoriaService categoriaService;

    public LivroApiController(
            LivroService livroService,
            CategoriaService categoriaService) {
        this.livroService = livroService;
        this.categoriaService = categoriaService;
    }

    // GET - Listar todos os livros
    @GetMapping
    public List<LivroResponse> listarTodos() {
        return livroService.listarTodos()
                .stream()
                .map(LivroResponse::de)
                .toList();
    }

    // GET - Buscar livro por ID
    @GetMapping("/{id}")
    public ResponseEntity<LivroResponse> buscarPorId(@PathVariable Long id) {
        try {
            Livro livro = livroService.buscarPorId(id);
            return ResponseEntity.ok(LivroResponse.de(livro));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // POST - Cadastrar livro
    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody LivroRequest request) {
        try {
            Livro livro = montarLivro(request);
            Livro salvo = livroService.salvar(livro);

            URI location = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(salvo.getId())
                    .toUri();

            return ResponseEntity
                    .created(location)
                    .body(LivroResponse.de(salvo));

        } catch (RegraNegocioException e) {
            return erro(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
        }
    }

    // PUT - Atualizar livro
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(
            @PathVariable Long id,
            @RequestBody LivroRequest request) {
        try {
            Livro livro = livroService.buscarPorId(id);
            preencherLivro(livro, request);

            Livro atualizado = livroService.salvar(livro);

            return ResponseEntity.ok(LivroResponse.de(atualizado));

        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();

        } catch (RegraNegocioException e) {
            return erro(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
        }
    }

    // DELETE - Excluir livro
    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        try {
            livroService.excluir(id);
            return ResponseEntity.noContent().build();

        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();

        } catch (RegraNegocioException e) {
            return erro(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
        }
    }

    // Montar um novo livro
    private Livro montarLivro(LivroRequest request) {
        Livro livro = new Livro();
        preencherLivro(livro, request);
        return livro;
    }

    // Preencher os dados do livro
    private void preencherLivro(Livro livro, LivroRequest request) {

        Categoria categoria = categoriaService
                .buscarPorId(request.categoriaId())
                .orElseThrow(() ->
                        new RegraNegocioException("Categoria não encontrada.")
                );

        livro.setTitulo(request.titulo());
        livro.setAutor(request.autor());
        livro.setIsbn(request.isbn());
        livro.setAnoPublicacao(request.anoPublicacao());
        livro.setQuantidadeTotal(request.quantidadeTotal());
        livro.setCategoria(categoria);
    }

    // Criar resposta padronizada de erro
    private ResponseEntity<ErroResponse> erro(
            HttpStatus status,
            String mensagem) {

        return ResponseEntity
                .status(status)
                .body(ErroResponse.de(status, mensagem));
    }
}
