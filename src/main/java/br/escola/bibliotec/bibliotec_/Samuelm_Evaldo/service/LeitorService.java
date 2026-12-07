
package br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.service;

import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.exception.RegraNegocioException;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.Leitor;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.repository.EmprestimoRepository;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.repository.LeitorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LeitorService {

    private final LeitorRepository leitorRepository;
    private final EmprestimoRepository emprestimoRepository;

    public LeitorService(
            LeitorRepository leitorRepository,
            EmprestimoRepository emprestimoRepository) {

        this.leitorRepository = leitorRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    // Listar todos os leitores
    public List<Leitor> listarTodos() {
        return leitorRepository.findAll();
    }

    // Buscar leitor pelo ID
    public Leitor buscarPorId(Long id) {
        return leitorRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Leitor não encontrado."));
    }

    // Salvar ou atualizar leitor
    public Leitor salvar(Leitor leitor) {

        leitor.setNome(leitor.getNome().trim());
        leitor.setMatricula(leitor.getMatricula().trim());

        if (leitor.getEmail() != null) {
            leitor.setEmail(leitor.getEmail().trim());

            if (leitor.getEmail().isEmpty()) {
                leitor.setEmail(null);
            }
        }

        boolean matriculaDuplicada = leitorRepository
                .findByMatricula(leitor.getMatricula())
                .filter(existente ->
                        !existente.getId().equals(leitor.getId()))
                .isPresent();

        if (matriculaDuplicada) {
            throw new IllegalArgumentException(
                    "Esta matrícula já está cadastrada.");
        }

        return leitorRepository.save(leitor);
    }

    // Excluir leitor somente se não possuir histórico de empréstimos
    public void excluir(Long id) {

        Leitor leitor = buscarPorId(id);

        long emprestimos = emprestimoRepository.countByLeitorId(id);

        if (emprestimos > 0) {
            throw new RegraNegocioException(
                    "Não é possível excluir este leitor, pois ele possui histórico de empréstimos."
            );
        }

        leitorRepository.delete(leitor);
    }
}
