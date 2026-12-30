package br.com.cdb.bancoDigitalProjetoFinalCDB.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientePasswordEncoderTest {
    private final ClientePasswordEncoder passwordEncoder = new ClientePasswordEncoder();

    @Test
    void hashesNewPasswordsAndMatchesLegacyPasswordsForUpgrade() {
        String hashed = passwordEncoder.encode("senha-ficticia");

        assertTrue(hashed.startsWith("{bcrypt}"));
        assertTrue(passwordEncoder.matches("senha-ficticia", hashed));
        assertFalse(passwordEncoder.matches("senha-errada", hashed));
        assertTrue(passwordEncoder.upgradeEncoding("senha-legada"));
        assertTrue(passwordEncoder.matches("senha-legada", "senha-legada"));
        assertFalse(passwordEncoder.upgradeEncoding(hashed));
    }
}
