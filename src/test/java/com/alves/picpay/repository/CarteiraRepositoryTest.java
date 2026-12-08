package com.alves.picpay.repository;

import com.alves.picpay.domain.Carteira;
import com.alves.picpay.domain.Usuario;
import com.alves.picpay.domain.enums.CarteiraStatus;
import com.alves.picpay.domain.enums.Role;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.springframework.test.annotation.Commit;
import org.springframework.web.server.ResponseStatusException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@DataJpaTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CarteiraRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:17")
            .withDatabaseName("picpay")
            .withUsername("joao")
            .withPassword("1234");

    @Autowired
    CarteiraRepository carteiraRepository;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Test
    @Order(1)
    @Commit
    void criarCarteiraEUsuario() {
        Usuario usuario = new Usuario();
        usuario.setNome("Arthur Bruno Felipe Farias");
        usuario.setCpf("318.454.283-15");
        usuario.setEmail("arthurbrunofarias@isometro.com.br");
        usuario.setPassword("4Lnc1JHkGj");
        usuario.setRole(Role.CLIENTE);
        Usuario save1 = usuarioRepository.save(usuario);

        assertNotNull(save1);
    }

    @Test
    @Order(2)
    @Commit
    void buscarPorIdEIdDeUsuario() {
        Usuario usuario = usuarioRepository.findById(1L)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        Carteira c = new Carteira();
        c.setVersion(1);
        c.setSaldo(new BigDecimal("5000.00"));
        c.setStatus(CarteiraStatus.ATIVA);
        c.setUsuario(usuario);

        Carteira save = carteiraRepository.save(c);

        assertNotNull(save);

        Optional<Carteira> carteira = carteiraRepository.findByIdAndUsuarioId(save.getId(), 1L);

        assertNotNull(carteira);
        assertFalse(carteira.isEmpty());
        assertEquals(save.getUsuario(), carteira.get().getUsuario());
        assertEquals("Arthur Bruno Felipe Farias", carteira.get().getUsuario().getNome());
        assertEquals("318.454.283-15", carteira.get().getUsuario().getCpf());
        assertEquals("arthurbrunofarias@isometro.com.br", carteira.get().getUsuario().getEmail());
        assertEquals("4Lnc1JHkGj", carteira.get().getUsuario().getPassword());
        assertEquals(Role.CLIENTE, carteira.get().getUsuario().getRole());
    }

    @Test
    void buscarPorIdEIdDeUsuarioVazio() {
        String id = UUID.randomUUID().toString();

        Optional<Carteira> carteira = carteiraRepository.findByIdAndUsuarioId(id, 99L);

        assertTrue(carteira.isEmpty());
    }

    @Test
    void buscarPorUsuarioEmail() {
        Carteira carteira = carteiraRepository.findByUsuarioEmail("arthurbrunofarias@isometro.com.br")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        assertEquals(0, new BigDecimal("5000.00").compareTo(carteira.getSaldo()));
        assertEquals(1, carteira.getVersion());
    }


}
