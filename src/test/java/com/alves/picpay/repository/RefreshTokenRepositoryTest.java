package com.alves.picpay.repository;

import com.alves.picpay.domain.RefreshToken;
import com.alves.picpay.domain.Usuario;
import com.alves.picpay.domain.enums.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@DataJpaTest
public class RefreshTokenRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:17")
            .withDatabaseName("picpay")
            .withUsername("joao")
            .withPassword("12345");

    @Autowired
    RefreshTokenRepository refreshTokenTokenRepository;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Test
    void deleteByUsuario() {
        Usuario usuario = new Usuario();
        usuario.setNome("Elisa Rosângela Duarte");
        usuario.setEmail("elisarosangeladuarte@construtorastaizabel.com.br");
        usuario.setCpf("120.924.709-73");
        usuario.setPassword("4BRGzTdOAa");
        usuario.setRole(Role.CLIENTE);

        Usuario save = usuarioRepository.save(usuario);

        assertNotNull(save);

        RefreshToken rt = new RefreshToken();
        rt.setUsuario(save);
        rt.setExpiraEm(Instant.now().plus(84000, ChronoUnit.MINUTES));
        rt.setToken(UUID.randomUUID().toString());

        RefreshToken save1 = refreshTokenTokenRepository.save(rt);

        assertNotNull(save1);

        refreshTokenTokenRepository.deleteByUsuario(usuario);

        assertTrue(refreshTokenTokenRepository.findById(rt.getId()).isEmpty());
    }

    @Test
    void findByToken() {
        Usuario usuario = new Usuario();
        usuario.setNome("Kaique Thomas Rocha");
        usuario.setEmail("態煩敵.thomas.rocha@idesc.com.br");
        usuario.setCpf("768.863.366-49");
        usuario.setPassword("7zgYte8LGN");
        usuario.setRole(Role.CLIENTE);

        Usuario save = usuarioRepository.save(usuario);

        String token = UUID.randomUUID().toString();

        assertNotNull(save);

        RefreshToken rt = new RefreshToken();
        rt.setUsuario(usuario);
        rt.setExpiraEm(Instant.now().plus(84000, ChronoUnit.MINUTES));
        rt.setToken(token);

        RefreshToken save1 = refreshTokenTokenRepository.save(rt);

        assertNotNull(save1);

        Optional<RefreshToken> byToken = refreshTokenTokenRepository.findByToken(token);

        assertNotNull(byToken);
    }

    @Test
    void findByTokenFalso() {
        String token = UUID.randomUUID().toString();
        assertTrue(refreshTokenTokenRepository.findByToken(token).isEmpty());
    }

}
