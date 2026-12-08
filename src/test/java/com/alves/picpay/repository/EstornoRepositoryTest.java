package com.alves.picpay.repository;

import com.alves.picpay.domain.Carteira;
import com.alves.picpay.domain.Estorno;
import com.alves.picpay.domain.Transacao;
import com.alves.picpay.domain.Usuario;
import com.alves.picpay.domain.enums.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@DataJpaTest
public class EstornoRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:17")
            .withDatabaseName("picpay")
            .withUsername("joao")
            .withPassword("12345");

    @Autowired
    EstornoRepository estornoRepository;

    @Autowired
    CarteiraRepository carteiraRepository;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Autowired
    TransacaoRepository transacaoRepository;

    @Test
    void existsByTransacaoId() {
        Usuario uo = new Usuario();
        uo.setNome("Maria Alves Almeida");
        uo.setCpf("581.650.339-13");
        uo.setEmail("marialves@hotmail.com");
        uo.setPassword("AjkdOWAksa");
        uo.setRole(Role.CLIENTE);

        Usuario uoSalvo = usuarioRepository.save(uo);

        assertNotNull(uoSalvo);

        Usuario ud = new Usuario();
        ud.setNome("Julia Rodrigues Alves");
        ud.setCpf("243.715.375-61");
        ud.setEmail("julia_alves23@email.com");
        ud.setPassword("JOaAwaszS");
        ud.setRole(Role.CLIENTE);

        Usuario udSalvo = usuarioRepository.save(ud);

        assertNotNull(udSalvo);

        LocalDateTime createdAt = LocalDateTime.now();
        String idempotencykey = UUID.randomUUID().toString();

        Carteira origem = new Carteira();
        origem.setVersion(1);
        origem.setSaldo(new BigDecimal("2000.00"));
        origem.setStatus(CarteiraStatus.ATIVA);
        origem.setUsuario(uoSalvo);

        Carteira carteiraOrigemSalva = carteiraRepository.save(origem);

        assertNotNull(carteiraOrigemSalva);

        Carteira destino = new Carteira();
        destino.setVersion(1);
        destino.setSaldo(new BigDecimal("500.00"));
        destino.setStatus(CarteiraStatus.ATIVA);
        destino.setUsuario(udSalvo);

        Carteira carteiraDestinoSalva = carteiraRepository.save(destino);

        assertNotNull(carteiraDestinoSalva);

        Transacao transacao = new Transacao();
        transacao.setStatus(TransacaoStatus.PENDENTE);
        transacao.setChaveDestino("3af9de4d-0ebc-4916-98c3-3a28e66a305b");
        transacao.setCriadaEm(createdAt);
        transacao.setTipo(TipoTransacao.TRANSFERENCIA);
        transacao.setDestino(carteiraDestinoSalva);
        transacao.setIdempotencyKey(idempotencykey);
        transacao.setOrigem(carteiraOrigemSalva);
        Transacao transacaoSalva = transacaoRepository.save(transacao);

        assertNotNull(transacaoSalva);

        Estorno estorno = new Estorno();
        estorno.setTransacao(transacaoSalva);
        estorno.setStatus(EstornoStatus.PENDENTE);
        estorno.setMotivo("Pagamento enviado para uma conta errada.");
        estorno.setCriadoEm(createdAt);

        Estorno estornoSalvo = estornoRepository.save(estorno);

        assertNotNull(estornoSalvo);

        assertTrue(estornoRepository.existsByTransacaoId(transacaoSalva.getId()));
    }

    @Test
    void existsByTransacaoIdFalsa() {
        String id = UUID.randomUUID().toString();
        assertFalse(estornoRepository.existsByTransacaoId(id));
    }

}
