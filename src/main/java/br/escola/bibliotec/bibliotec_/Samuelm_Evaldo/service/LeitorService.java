
package br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.service;

import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.Leitor;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.repository.LeitorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LeitorService {

    private final LeitorRepository leitorRepository;

    public LeitorService(LeitorRepository leitorRepository) {
        this.leitorRepository = leitorRepository;
    }

    public List<Leitor> listarTodos() {
        return leitorRepository.findAll();
    }

    public Leitor buscarPorId(Long id) {
        return leitorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leitor não encontrado."));
    }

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
                .filter(existente -> !existente.getId().equals(leitor.getId()))
                .isPresent();

        if (matriculaDuplicada) {
            throw new IllegalArgumentException("Esta matrícula já está cadastrada.");
        }

        return leitorRepository.save(leitor);
    }

    public void excluir(Long id) {
        leitorRepository.deleteById(id);
    }
}
