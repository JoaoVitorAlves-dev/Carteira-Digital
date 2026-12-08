package com.alves.picpay.repository;

import com.alves.picpay.domain.Endereco;
import com.alves.picpay.domain.Usuario;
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

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@DataJpaTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class EnderecoRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:17")
            .withDatabaseName("picpay")
            .withUsername("joao")
            .withPassword("12345");

    @Autowired
    EnderecoRepository enderecoRepository;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Test
    @Order(1)
    @Commit
    void criarUsuario() {
        Usuario usuario = new Usuario();
        usuario.setNome("Miguel Edson Jesus");
        usuario.setCpf("415.207.105-26");
        usuario.setEmail("miguel_jesus@mpeventos.com.br");
        usuario.setPassword("6w0ZqWsUeN");
        usuario.setRole(Role.CLIENTE);

        Usuario save = usuarioRepository.save(usuario);

        assertNotNull(save);
        assertEquals("Miguel Edson Jesus", save.getNome());
        assertEquals("415.207.105-26", save.getCpf());
        assertEquals("miguel_jesus@mpeventos.com.br", save.getEmail());
        assertEquals("6w0ZqWsUeN", save.getPassword());
        assertEquals(Role.CLIENTE, save.getRole());
    }

    @Test
    void buscarPorIdEIdDeUsuario() {
        Usuario usuario = usuarioRepository.findById(1L)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        Endereco e = new Endereco();
        e.setCep("49080-010");
        e.setCidade("América, Aracaju - SE");
        e.setEstado("Nordeste");
        e.setRua("Rua Acre, 2092");
        e.setUsuario(usuario);

        Endereco save = enderecoRepository.save(e);

        Endereco endereco = enderecoRepository.findByIdAndUsuarioId(save.getId(), save.getUsuario().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        assertNotNull(endereco);
        assertEquals("49080-010", endereco.getCep());
        assertEquals("América, Aracaju - SE", endereco.getCidade());
        assertEquals("Nordeste", endereco.getEstado());
        assertEquals("Rua Acre, 2092", endereco.getRua());
    }

    @Test
    void buscarPorIdEIdDeUsuarioFalso() {
        String id = UUID.randomUUID().toString();
        Optional<Endereco> enderecos = enderecoRepository.findByIdAndUsuarioId(id, 99L);

        assertTrue(enderecos.isEmpty());
    }


}
