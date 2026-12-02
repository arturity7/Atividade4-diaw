package br.com.pokedex.exception;

/** Lançada quando os dados enviados são inválidos para a regra de negócio (vira HTTP 400). */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
