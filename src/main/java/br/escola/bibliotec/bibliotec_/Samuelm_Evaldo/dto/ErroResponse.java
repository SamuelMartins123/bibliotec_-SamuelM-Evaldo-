
package br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.dto;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

public record ErroResponse(
        int status,
        String erro,
        LocalDateTime timestamp
) {

    public static ErroResponse de(HttpStatus status, String mensagem) {
        return new ErroResponse(
                status.value(),
                mensagem,
                LocalDateTime.now()
        );
    }
}
