package br.com.pokedex.exception;

/** Lançada quando o cadastro conflita com um dado existente (vira HTTP 409). */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
