
package br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.repository;

import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.Emprestimo;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.StatusEmprestimo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.exception.RegraNegocioException;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.repository.EmprestimoRepository;
import java.time.LocalDate;
import java.util.List;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    // Listar todos os empréstimos
    List<Emprestimo> findAllByOrderByDataEmprestimoDescIdDesc();

    // Listar empréstimos por status
    List<Emprestimo> findByStatusOrderByDataEmprestimoDescIdDesc(
            StatusEmprestimo status);

    // Contar empréstimos ativos de um leitor
    long countByLeitorIdAndStatus(Long leitorId, StatusEmprestimo status);

    // Contar todos os empréstimos de um leitor
    long countByLeitorId(Long leitorId);

    // Contar empréstimos ativos de um livro
    long countByLivroIdAndStatus(Long livroId, StatusEmprestimo status);

    // Contar todos os empréstimos de um livro
    long countByLivroId(Long livroId);

    // Buscar empréstimos atrasados
    @Query("""
            select e from Emprestimo e
            where e.status = :status
              and e.dataPrevistaDevolucao < :hoje
            order by e.dataPrevistaDevolucao asc, e.id asc
            """)
    List<Emprestimo> buscarAtrasados(
            @Param("status") StatusEmprestimo status,
            @Param("hoje") LocalDate hoje);
}
