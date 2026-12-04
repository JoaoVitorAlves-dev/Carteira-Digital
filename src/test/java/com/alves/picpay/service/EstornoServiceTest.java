package com.alves.picpay.service;

import com.alves.picpay.domain.Carteira;
import com.alves.picpay.domain.Estorno;
import com.alves.picpay.domain.Transacao;
import com.alves.picpay.domain.Usuario;
import com.alves.picpay.domain.enums.*;
import com.alves.picpay.dto.request.EstornoRequest;
import com.alves.picpay.dto.response.EstornoResponse;
import com.alves.picpay.mapper.EstornoMapper;
import com.alves.picpay.repository.CarteiraRepository;
import com.alves.picpay.repository.EstornoRepository;
import com.alves.picpay.repository.TransacaoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EstornoServiceTest {

    @Mock
    private EstornoRepository estornoRepository;

    @Mock
    private CarteiraRepository carteiraRepository;

    @Mock
    private TransacaoRepository transacaoRepository;

    @InjectMocks
    private EstornoService estornoService;

    @Nested
    class criar {

        @Test
        @DisplayName("save")
        void create() {
            String id = UUID.randomUUID().toString();
            LocalDateTime createdAt = LocalDateTime.now();
            EstornoRequest req = new EstornoRequest(id, "pagamento errado", EstornoStatus.PENDENTE, createdAt);
            Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
            Usuario usuario = new Usuario(1L, "joao", "022.456.533-43", "joao@gmail.com", "2121", Role.CLIENTE);
            Carteira origem = new Carteira(id, usuario, new BigDecimal("1000.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira destino = new Carteira(id, usuario, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira carteira = new Carteira(id, usuario, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.0");
            Transacao transacao = new Transacao(id, origem, destino, TipoTransacao.PIX, TransacaoStatus.PENDENTE, "p219SDSAHjdbaskjbdsknd", id, createdAt);
            Estorno estorno = new Estorno(id, transacao, "pagamento errado", EstornoStatus.PENDENTE, createdAt);
            EstornoResponse resposta = new EstornoResponse(id, transacao, estorno.getMotivo(), estorno.getStatus(), createdAt);

            when(carteiraRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(carteira));
            when(transacaoRepository.findByIdAndOrigemId(id, origem.getId())).thenReturn(Optional.of(transacao));
            when(estornoRepository.existsByTransacaoId(transacao.getId())).thenReturn(false);
            when(estornoRepository.save(estorno)).thenReturn(estorno);

            try (MockedStatic<EstornoMapper> mocked = mockStatic(EstornoMapper.class)) {
                mocked.when(() -> EstornoMapper.toEntity(req, transacao)).thenReturn(estorno);
                mocked.when(() -> EstornoMapper.toDTO(estorno)).thenReturn(resposta);

                EstornoResponse response = estornoService.create(req, auth);

                assertEquals(resposta, response);
                mocked.verify(() -> EstornoMapper.toEntity(req, transacao));
                mocked.verify(() -> EstornoMapper.toDTO(estorno));
                verify(carteiraRepository).findByUsuarioEmail(auth.getName());
                verify(transacaoRepository).findByIdAndOrigemId(id, origem.getId());
                verify(estornoRepository).existsByTransacaoId(anyString());
                verify(estornoRepository).save(estorno);
            }
        }

        @Test
        @DisplayName("findByUsuarioEmail")
        void create_carteira_nao_encontrada() {
            String id = UUID.randomUUID().toString();
            LocalDateTime createdAt = LocalDateTime.now();
            EstornoRequest req = new EstornoRequest(id, "pagamento errado", EstornoStatus.PENDENTE, createdAt);
            Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
            Usuario usuario = new Usuario(1L, "joao", "022.456.533-43", "joao@gmail.com", "2121", Role.CLIENTE);
            Carteira origem = new Carteira(UUID.randomUUID().toString(), usuario, new BigDecimal("1000.00"), CarteiraStatus.ATIVA, "1.0");

            when(carteiraRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> estornoService.create(req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(carteiraRepository).findByUsuarioEmail(auth.getName());
            verify(transacaoRepository, never()).findByIdAndOrigemId(id, origem.getId());
            verify(estornoRepository, never()).existsByTransacaoId(anyString());
            verify(estornoRepository, never()).save(any(Estorno.class));
        }

        @Test
        @DisplayName("findByIdAndOrigemId")
        void create_transacao_nao_encontrada() {
            String id = UUID.randomUUID().toString();
            LocalDateTime createdAt = LocalDateTime.now();
            Usuario usuario = new Usuario(1L, "joao", "033.534.323-32", "joao@gmail.com", "3212", Role.CLIENTE);
            Carteira carteira = new Carteira(id, usuario, new BigDecimal("500.00"), CarteiraStatus.ATIVA, "1.0");
            Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
            EstornoRequest req = new EstornoRequest(id, "pagamento errado", EstornoStatus.PENDENTE, createdAt);
            Carteira origem = new Carteira(id, usuario, new BigDecimal("1000.00"), CarteiraStatus.ATIVA, "1.0");

            when(carteiraRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(carteira));
            when(transacaoRepository.findByIdAndOrigemId(id, origem.getId())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> estornoService.create(req, auth));

            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            verify(carteiraRepository).findByUsuarioEmail(auth.getName());
            verify(transacaoRepository).findByIdAndOrigemId(id, origem.getId());
            verify(estornoRepository, never()).existsByTransacaoId(anyString());
            verify(estornoRepository, never()).save(any(Estorno.class));
        }

        @Test
        void create_estorno_existente() {
            Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
            String id = UUID.randomUUID().toString();
            LocalDateTime createdAt = LocalDateTime.now();
            Usuario usuario = new Usuario(1L, "joao", "033.534.323-32", "joao@gmail.com", "3212", Role.CLIENTE);
            Carteira carteira = new Carteira(id, usuario, new BigDecimal("500.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira origem = new Carteira(id, usuario, new BigDecimal("1000.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira destino = new Carteira(id, usuario, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.0");
            Transacao transacao = new Transacao(id, origem, destino, TipoTransacao.PIX, TransacaoStatus.PENDENTE, "p219SDSAHjdbaskjbdsknd", id, createdAt);
            EstornoRequest req = new EstornoRequest(id, "pagamento errado", EstornoStatus.PENDENTE, createdAt);

            when(carteiraRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(carteira));
            when(transacaoRepository.findByIdAndOrigemId(id, origem.getId())).thenReturn(Optional.of(transacao));
            when(estornoRepository.existsByTransacaoId(transacao.getId())).thenReturn(true);

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> estornoService.create(req, auth));

            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            verify(carteiraRepository).findByUsuarioEmail(auth.getName());
            verify(transacaoRepository).findByIdAndOrigemId(id, origem.getId());
            verify(estornoRepository).existsByTransacaoId(transacao.getId());
            verify(estornoRepository, never()).save(any(Estorno.class));
        }



    }

}
