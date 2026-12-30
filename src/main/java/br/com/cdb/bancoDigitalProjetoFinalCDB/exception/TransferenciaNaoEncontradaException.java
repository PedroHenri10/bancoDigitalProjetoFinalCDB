package br.com.cdb.bancoDigitalProjetoFinalCDB.exception;

public class TransferenciaNaoEncontradaException extends RuntimeException {
    public TransferenciaNaoEncontradaException(String message) {
        super(message);
    }
}
