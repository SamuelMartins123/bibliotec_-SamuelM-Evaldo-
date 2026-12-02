
package br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.repository;

import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.Leitor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LeitorRepository extends JpaRepository<Leitor, Long> {

    Optional<Leitor> findByMatricula(String matricula);

    boolean existsByMatricula(String matricula);
}
