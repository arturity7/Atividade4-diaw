package br.com.pokedex.exception;

/** Lançada quando o recurso pedido não existe (vira HTTP 404). */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
