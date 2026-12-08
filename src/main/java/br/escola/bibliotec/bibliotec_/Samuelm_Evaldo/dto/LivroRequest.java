
package br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LivroRequest(

        @NotBlank(message = "é obrigatório")
        String titulo,

        @NotBlank(message = "é obrigatório")
        String autor,

        @NotBlank(message = "é obrigatório")
        @Size(min = 13, max = 13, message = "deve ter 13 caracteres")
        String isbn,

        Integer anoPublicacao,

        @NotNull(message = "é obrigatório")
        @Min(value = 1, message = "deve ser pelo menos 1")
        Integer quantidadeTotal,

        @NotNull(message = "é obrigatório")
        Long categoriaId
) {
}
