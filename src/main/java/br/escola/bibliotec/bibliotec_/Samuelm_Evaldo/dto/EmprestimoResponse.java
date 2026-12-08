package br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.dto;

import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.Emprestimo;
import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.StatusEmprestimo;

import java.time.LocalDate;

public record EmprestimoResponse(
        Long id,
        String livroTitulo,
        String leitorNome,
        LocalDate dataEmprestimo,
        LocalDate dataPrevistaDevolucao,
        LocalDate dataDevolucao,
        StatusEmprestimo status,
        boolean atrasado
) {
    public static EmprestimoResponse de(Emprestimo emprestimo) {
        return new EmprestimoResponse(
                emprestimo.getId(),
                emprestimo.getLivro().getTitulo(),
                emprestimo.getLeitor().getNome(),
                emprestimo.getDataEmprestimo(),
                emprestimo.getDataPrevistaDevolucao(),
                emprestimo.getDataDevolucao(),
                emprestimo.getStatus(),
                emprestimo.isAtrasado()
        );
    }
}