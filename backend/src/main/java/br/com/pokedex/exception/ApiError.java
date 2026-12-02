package br.com.pokedex.exception;

import java.time.Instant;
import java.util.List;

/** Formato padrão das respostas de erro da API. */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<String> details
) {
}
