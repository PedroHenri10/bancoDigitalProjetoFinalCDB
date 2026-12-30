package br.com.cdb.bancoDigitalProjetoFinalCDB.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class TransferenciaInvalidaException extends RuntimeException {
    public TransferenciaInvalidaException(String message)
    {
        super(message);
    }
}
