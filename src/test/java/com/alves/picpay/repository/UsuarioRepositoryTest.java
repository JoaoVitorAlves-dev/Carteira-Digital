package com.alves.picpay.repository;

import com.alves.picpay.domain.Usuario;
import com.alves.picpay.domain.enums.Role;
import com.alves.picpay.dto.response.UsuarioResponse;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.test.annotation.Commit;
import org.springframework.web.server.ResponseStatusException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@DataJpaTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UsuarioRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:17")
            .withDatabaseName("picpay")
            .withUsername("joao")
            .withPassword("12345");

    @Autowired
    UsuarioRepository usuarioRepository;

    @Test
    @Commit
    @Order(1)
    void salvarUsuarioParaTests() {
        Usuario usuario = new Usuario();
        usuario.setNome("Benedito Bento da Paz");
        usuario.setEmail("benedito_bento_dapaz@agnet.com.br");
        usuario.setCpf("437.237.920-06");
        usuario.setPassword("koBGecHSZH");
        usuario.setRole(Role.CLIENTE);
        Usuario save = usuarioRepository.save(usuario);

        assertNotNull(save);
        assertEquals("Benedito Bento da Paz", save.getNome());
        assertEquals("benedito_bento_dapaz@agnet.com.br", save.getEmail());
        assertEquals("437.237.920-06", save.getCpf());
        assertEquals("koBGecHSZH", save.getPassword());
        assertEquals(Role.CLIENTE, save.getRole());
    }

    @Test
    void existePorNomeDeUsuario() {
        assertTrue(usuarioRepository.existsByEmail("benedito_bento_dapaz@agnet.com.br"));
    }

    @Test
    void existePorNomeDeUsuarioFalso() {
        assertFalse(usuarioRepository.existsByEmail("joao@gmail.com"));
    }

    @Test
    void buscarPorEmail() {
        Usuario usuario = usuarioRepository.findByEmail("benedito_bento_dapaz@agnet.com.br")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        assertEquals("Benedito Bento da Paz", usuario.getNome());
        assertEquals("benedito_bento_dapaz@agnet.com.br", usuario.getEmail());
        assertEquals("437.237.920-06", usuario.getCpf());
        assertEquals("koBGecHSZH", usuario.getPassword());
        assertEquals(Role.CLIENTE, usuario.getRole());
    }

    @Test
    void buscarPorEmailFalso() {
        Optional<Usuario> usuario = usuarioRepository.findByEmail("benedito_bento@agnet.com.br");
        assertTrue(usuario.isEmpty());
    }

    @Test
    void encontrarTodosPor() {
        Pageable pageable = PageRequest.of(0, 2);
        Page<UsuarioResponse> allBy = usuarioRepository.findAllBy(pageable);

        assertNotNull(allBy);
        assertEquals(1, allBy.getTotalElements());
        assertEquals(2, allBy.getSize());
    }

}
