package br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.dto;

import br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model.Livro;

public record LivroResponse(
        Long id,
        String titulo,
        String autor,
        String isbn,
        Integer anoPublicacao,
        Integer quantidadeTotal,
        Integer quantidadeDisponivel,
        String categoria
) {

    public static LivroResponse de(Livro livro) {
        return new LivroResponse(
                livro.getId(),
                livro.getTitulo(),
                livro.getAutor(),
                livro.getIsbn(),
                livro.getAnoPublicacao(),
                livro.getQuantidadeTotal(),
                livro.getQuantidadeDisponivel(),
                livro.getCategoria() != null
                        ? livro.getCategoria().getNome()
                        : null
        );
    }
}
