package com.alves.picpay.repository;

import com.alves.picpay.domain.Carteira;
import com.alves.picpay.domain.ChavePix;
import com.alves.picpay.domain.Usuario;
import com.alves.picpay.domain.enums.CarteiraStatus;
import com.alves.picpay.domain.enums.Role;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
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
public class ChavePixRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:17")
            .withDatabaseName("picpay")
            .withUsername("joao")
            .withPassword("12345");

    @Autowired
    ChavePixRepository chavePixRepository;

    @Autowired
    CarteiraRepository carteiraRepository;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Test
    void buscarPorIdEIdDaCarteira() {
        Usuario usuario = new Usuario();
        usuario.setNome("Marcos Marcos dos Santos");
        usuario.setEmail("marcos_dossantos@homail.com");
        usuario.setCpf("285.137.205-00");
        usuario.setPassword("gGneq3wrlK");
        usuario.setRole(Role.CLIENTE);

        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        assertNotNull(usuarioSalvo);

        Carteira carteira = new Carteira();
        carteira.setUsuario(usuarioSalvo);
        carteira.setStatus(CarteiraStatus.ATIVA);
        carteira.setSaldo(new BigDecimal("2000.00"));
        carteira.setVersion(1);

        Carteira carteiraSalva = carteiraRepository.save(carteira);

        assertNotNull(carteiraSalva);

        ChavePix chavePix = new ChavePix();
        chavePix.setTipo("pix");
        chavePix.setAtiva(true);
        chavePix.setCarteira(carteiraSalva);
        chavePix.setValor(new BigDecimal("1000.00"));

        ChavePix chavePixSalva = chavePixRepository.save(chavePix);

        assertNotNull(chavePixSalva);

        Optional<ChavePix> optionalChavePix = chavePixRepository.findByIdAndCarteiraId(chavePixSalva.getId(), carteiraSalva.getId());

        assertNotNull(optionalChavePix);
    }

    @Test
    void buscarPorIdEIdDaCarteiraFalso() {
        String chavePixId = UUID.randomUUID().toString();
        String carteiraId = UUID.randomUUID().toString();

        Optional<ChavePix> byIdAndCarteiraId = chavePixRepository.findByIdAndCarteiraId(chavePixId, carteiraId);

        assertNotNull(byIdAndCarteiraId);
    }

}
