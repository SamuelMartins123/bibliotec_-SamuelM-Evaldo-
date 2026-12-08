
package br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.service;

import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.exception.RegraNegocioException;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.exception.RecursoNaoEncontradoException;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.Emprestimo;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.Leitor;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.Livro;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.StatusEmprestimo;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.repository.EmprestimoRepository;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.repository.LeitorRepository;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.repository.LivroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmprestimoService {

    private static final int LIMITE_ATIVOS = 3;
    private static final int PRAZO_EM_DIAS = 7;

    private final EmprestimoRepository emprestimoRepository;
    private final LivroRepository livroRepository;
    private final LeitorRepository leitorRepository;

    public EmprestimoService(
            EmprestimoRepository emprestimoRepository,
            LivroRepository livroRepository,
            LeitorRepository leitorRepository) {
        this.emprestimoRepository = emprestimoRepository;
        this.livroRepository = livroRepository;
        this.leitorRepository = leitorRepository;
    }

    public List<Emprestimo> listarTodos() {
        return emprestimoRepository.findAllByOrderByDataEmprestimoDescIdDesc();
    }

    public boolean existe(Long id) {
        return emprestimoRepository.existsById(id);
    }

    @Transactional
    public Emprestimo emprestar(Long livroId, Long leitorId) {

        if (livroId == null || leitorId == null) {
            throw new RegraNegocioException(
                    "Selecione um livro e um leitor."
            );
        }

        Livro livro = livroRepository.findById(livroId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Livro não encontrado: " + livroId
                ));

        Leitor leitor = leitorRepository.findById(leitorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Leitor não encontrado: " + leitorId
                ));

        // RN01: verificar disponibilidade do livro
        if (livro.getQuantidadeDisponivel() == null
                || livro.getQuantidadeDisponivel() <= 0) {
            throw new RegraNegocioException(
                    "Não há exemplares disponíveis deste livro."
            );
        }

        // RN02: limitar a 3 empréstimos ativos por leitor
        long ativos = emprestimoRepository.countByLeitorIdAndStatus(
                leitorId,
                StatusEmprestimo.ATIVO
        );

        if (ativos >= LIMITE_ATIVOS) {
            throw new RegraNegocioException(
                    "O leitor já possui 3 empréstimos ativos."
            );
        }

        // Diminuir a quantidade disponível
        livro.setQuantidadeDisponivel(
                livro.getQuantidadeDisponivel() - 1
        );

        livroRepository.save(livro);

        // RN03: definir o prazo de 7 dias
        LocalDate hoje = LocalDate.now();

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setLivro(livro);
        emprestimo.setLeitor(leitor);
        emprestimo.setDataEmprestimo(hoje);
        emprestimo.setDataPrevistaDevolucao(
                hoje.plusDays(PRAZO_EM_DIAS)
        );
        emprestimo.setStatus(StatusEmprestimo.ATIVO);

        return emprestimoRepository.save(emprestimo);
    }

    // RN04: realizar a devolução do livro
    @Transactional
    public Emprestimo devolver(Long emprestimoId) {

        Emprestimo emprestimo = emprestimoRepository.findById(emprestimoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Empréstimo não encontrado: " + emprestimoId
                ));

        // Impedir devolução duplicada
        if (emprestimo.getStatus() == StatusEmprestimo.DEVOLVIDO) {
            throw new RegraNegocioException(
                    "Este empréstimo já foi devolvido."
            );
        }

        // Registrar a devolução
        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);
        emprestimo.setDataDevolucao(LocalDate.now());

        // RN04: devolver uma unidade ao estoque
        Livro livro = emprestimo.getLivro();

        livro.setQuantidadeDisponivel(
                livro.getQuantidadeDisponivel() + 1
        );

        livroRepository.save(livro);

        return emprestimoRepository.save(emprestimo);
    }

    // Listar empréstimos atrasados
    public List<Emprestimo> listarAtrasados() {
        return emprestimoRepository.buscarAtrasados(
                StatusEmprestimo.ATIVO,
                LocalDate.now()
        );
    }

    // Listar empréstimos ativos
    public List<Emprestimo> listarAtivos() {
        return emprestimoRepository.findByStatusOrderByDataEmprestimoDescIdDesc(
                StatusEmprestimo.ATIVO
        );
    }

    // Listar empréstimos devolvidos
    public List<Emprestimo> listarDevolvidos() {
        return emprestimoRepository.findByStatusOrderByDataEmprestimoDescIdDesc(
                StatusEmprestimo.DEVOLVIDO
        );
    }
}
