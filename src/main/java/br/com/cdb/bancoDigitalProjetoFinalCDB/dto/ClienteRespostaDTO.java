package br.com.cdb.bancoDigitalProjetoFinalCDB.dto;

import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Cliente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.TipoCliente;

public record ClienteRespostaDTO(Long id, String nome, TipoCliente tipoCliente) {
    public static ClienteRespostaDTO de(Cliente cliente) {
        return new ClienteRespostaDTO(cliente.getId(), cliente.getNome(), cliente.getTipoCliente());
    }
}
