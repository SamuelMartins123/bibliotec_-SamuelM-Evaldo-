
package br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.repository;

import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.Emprestimo;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.StatusEmprestimo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    List<Emprestimo> findAllByOrderByDataEmprestimoDescIdDesc();

    long countByLeitorIdAndStatus(Long leitorId, StatusEmprestimo status);
}
