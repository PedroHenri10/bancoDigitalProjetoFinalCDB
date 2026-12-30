package br.com.cdb.bancoDigitalProjetoFinalCDB.security;

import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Cliente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ClienteRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class ClienteUserDetailsService implements UserDetailsService, UserDetailsPasswordService {
    private final ClienteRepository clienteRepository;

    public ClienteUserDetailsService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String cpf) {
        Cliente cliente = clienteRepository.findByCpf(cpf);
        if (cliente == null) {
            throw new UsernameNotFoundException("Cliente não encontrado.");
        }
        return User.withUsername(cliente.getCpf())
                .password(cliente.getSenha())
                .roles("CLIENTE")
                .build();
    }

    @Override
    public UserDetails updatePassword(UserDetails user, String newPassword) {
        Cliente cliente = clienteRepository.findByCpf(user.getUsername());
        if (cliente == null) {
            throw new UsernameNotFoundException("Cliente não encontrado.");
        }
        cliente.setSenha(newPassword);
        clienteRepository.save(cliente);
        return User.withUserDetails(user).password(newPassword).build();
    }
}
