
package br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.service;

import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.Livro;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.StatusEmprestimo;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.repository.EmprestimoRepository;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.repository.LivroRepository;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.exception.RegraNegocioException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LivroService {

    private final LivroRepository livroRepository;
    private final EmprestimoRepository emprestimoRepository;

    public LivroService(
            LivroRepository livroRepository,
            EmprestimoRepository emprestimoRepository) {
        this.livroRepository = livroRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    // Listar livros em ordem alfabética
    public List<Livro> listarTodos() {
        return livroRepository.findAllByOrderByTituloAsc();
    }

    // Buscar livros pelo título
    public List<Livro> buscarPorTitulo(String titulo) {
        return livroRepository.findByTituloContainingIgnoreCaseOrderByTituloAsc(titulo);
    }

    // Buscar livro pelo ID
    public Livro buscarPorId(Long id) {
        return livroRepository.findById(id)
                .orElseThrow();
    }

    // Verificar se o ISBN já pertence a outro livro
    public boolean isbnDuplicado(Livro livro) {
        return livroRepository.findByIsbn(livro.getIsbn())
                .map(livroEncontrado ->
                        !livroEncontrado.getId().equals(livro.getId()))
                .orElse(false);
    }

    // Salvar ou atualizar livro
    public Livro salvar(Livro livro) {

        livro.setTitulo(livro.getTitulo().trim());
        livro.setAutor(livro.getAutor().trim());
        livro.setIsbn(livro.getIsbn().trim());

        if (livro.getId() == null) {

            livro.setQuantidadeDisponivel(livro.getQuantidadeTotal());

        } else {

            long ativos = emprestimoRepository
                    .countByLivroIdAndStatus(
                            livro.getId(),
                            StatusEmprestimo.ATIVO
                    );

            if (livro.getQuantidadeTotal() < ativos) {
                throw new RegraNegocioException(
                        "O total não pode ser menor que os " + ativos
                                + " exemplares emprestados"
                );
            }

            livro.setQuantidadeDisponivel(
                    (int) (livro.getQuantidadeTotal() - ativos)
            );
        }

        return livroRepository.save(livro);
    }



    // Excluir livro somente se não possuir histórico de empréstimos
    public void excluir(Long id) {

        Livro livro = buscarPorId(id);

        long emprestimos = emprestimoRepository.countByLivroId(id);

        if (emprestimos > 0) {
            throw new RegraNegocioException(
                    "Não é possível excluir este livro, pois ele possui histórico de empréstimos."
            );
        }

        livroRepository.delete(livro);
    }
}
