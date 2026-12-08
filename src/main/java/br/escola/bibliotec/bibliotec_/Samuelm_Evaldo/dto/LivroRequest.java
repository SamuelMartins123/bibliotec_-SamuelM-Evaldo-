
package br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.dto;

public record LivroRequest(
        String titulo,
        String autor,
        String isbn,
        Integer anoPublicacao,
        Integer quantidadeTotal,
        Long categoriaId
) {
}
