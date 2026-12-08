package com.alves.picpay.repository;

import com.alves.picpay.domain.Carteira;
import com.alves.picpay.domain.Transacao;
import com.alves.picpay.domain.Usuario;
import com.alves.picpay.domain.enums.CarteiraStatus;
import com.alves.picpay.domain.enums.Role;
import com.alves.picpay.domain.enums.TipoTransacao;
import com.alves.picpay.domain.enums.TransacaoStatus;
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
public class TransacaoRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:17")
            .withDatabaseName("picpay")
            .withUsername("joao")
            .withPassword("12345");

    @Autowired
    UsuarioRepository usuarioRepository;

    @Autowired
    TransacaoRepository transacaoRepository;

    @Autowired
    CarteiraRepository carteiraRepository;

    @Test
    void findByIdAndOrigemId() {
        Usuario uo = new Usuario();
        uo.setNome("Joaquim Calebe Danilo da Mata");
        uo.setCpf("722.205.361-14");
        uo.setEmail("joaquim_calebe_damata@uniara.com.br");
        uo.setPassword("dBoJBjOpX4");
        uo.setRole(Role.CLIENTE);

        Usuario uoSave = usuarioRepository.save(uo);

        assertNotNull(uoSave);

        Usuario ud = new Usuario();
        ud.setNome("Samuel Nicolas Rezende");
        ud.setCpf("868.153.045-31");
        ud.setEmail("samuelnicolasrezende@agreonoma.eng.br");
        ud.setPassword("O5b1kLflGO");
        ud.setRole(Role.CLIENTE);

        Usuario udSave = usuarioRepository.save(ud);

        assertNotNull(udSave);

        Carteira origem = new Carteira();
        origem.setUsuario(uo);
        origem.setStatus(CarteiraStatus.ATIVA);
        origem.setSaldo(new BigDecimal("2000.00"));
        origem.setVersion(1);

        Carteira origemSave = carteiraRepository.save(origem);

        assertNotNull(origemSave);

        Carteira destino = new Carteira();
        destino.setUsuario(ud);
        destino.setStatus(CarteiraStatus.ATIVA);
        destino.setSaldo(new BigDecimal("100.00"));
        destino.setVersion(1);

        Carteira destinoSave = carteiraRepository.save(destino);

        assertNotNull(destinoSave);

        String idempotenykey = UUID.randomUUID().toString();
        LocalDateTime createdAt = LocalDateTime.now();

        Transacao transacao = new Transacao();
        transacao.setOrigem(origemSave);
        transacao.setIdempotencyKey(idempotenykey);
        transacao.setDestino(destinoSave);
        transacao.setTipo(TipoTransacao.PIX);
        transacao.setCriadaEm(createdAt);
        transacao.setChaveDestino("6b51bbf2-ec63-49be-85c8-68c60e71a458");
        transacao.setStatus(TransacaoStatus.PENDENTE);

        Transacao transacaoSave = transacaoRepository.save(transacao);

        assertNotNull(transacaoSave);

        assertFalse(transacaoRepository.findByIdAndOrigemId(transacaoSave.getId(), origemSave.getId()).isEmpty());
    }

    @Test
    void findByIdAndOrigemIdFalse() {
        String idTransacao = UUID.randomUUID().toString();
        String idOrigem = UUID.randomUUID().toString();

        assertTrue(transacaoRepository.findByIdAndOrigemId(idTransacao, idOrigem).isEmpty());
    }

}
