
package br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.dto;

import jakarta.validation.constraints.NotNull;

public record EmprestimoRequest(

        @NotNull(message = "é obrigatório")
        Long livroId,

        @NotNull(message = "é obrigatório")
        Long leitorId

) {}
