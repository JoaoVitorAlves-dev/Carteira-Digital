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
import org.springframework.data.domain.*;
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
    class listar {

        @Test
        void listar() {
            Pageable paginas = PageRequest.of(0, 2, Sort.by("id"));

            String ido1 = UUID.randomUUID().toString();
            String ido2 = UUID.randomUUID().toString();
            String ido3 = UUID.randomUUID().toString();
            String idd1 = UUID.randomUUID().toString();
            String idd2 = UUID.randomUUID().toString();
            String idd3 = UUID.randomUUID().toString();
            String idt1 = UUID.randomUUID().toString();
            String idt2 = UUID.randomUUID().toString();
            String idt3 = UUID.randomUUID().toString();
            String ide1 = UUID.randomUUID().toString();
            String ide2 = UUID.randomUUID().toString();
            String ide3 = UUID.randomUUID().toString();
            String idpotencykey1 = UUID.randomUUID().toString();
            String idpotencykey2 = UUID.randomUUID().toString();
            String idpotencykey3 = UUID.randomUUID().toString();
            LocalDateTime createdAt = LocalDateTime.now();

            Usuario uo1 = new Usuario(1L, "João Victor Alves", "123.456.789-01", "joao@email.com", "Joao@123", Role.CLIENTE);
            Usuario uo2 = new Usuario(2L, "Maria Oliveira", "234.567.890-12", "maria@email.com", "Maria@123", Role.CLIENTE);
            Usuario uo3 = new Usuario(3L, "Pedro Henrique", "345.678.901-23", "pedro@email.com", "Pedro@123", Role.CLIENTE);

            Usuario ud1 = new Usuario(4L, "Ana Carolina", "456.789.012-34", "ana@email.com", "Ana@123", Role.CLIENTE);
            Usuario ud2 = new Usuario(5L, "Lucas Ferreira", "567.890.123-45", "lucas@email.com", "Lucas@123", Role.CLIENTE);
            Usuario ud3 = new Usuario(6L, "Beatriz Santos", "678.901.234-56", "bia@email.com", "Bia@123", Role.CLIENTE);

            Carteira o1 = new Carteira(ido1, uo1, new BigDecimal("5000.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira o2 = new Carteira(ido2, uo2, new BigDecimal("2500.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira o3 = new Carteira(ido3, uo3, new BigDecimal("8750.00"), CarteiraStatus.ATIVA, "1.0");

            Carteira d1 = new Carteira(idd1, ud1, new BigDecimal("1200.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira d2 = new Carteira(idd2, ud2, new BigDecimal("12000.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira d3 = new Carteira(idd3, ud3, new BigDecimal("950.00"), CarteiraStatus.ATIVA, "1.0");

            Transacao t1 = new Transacao(idt1, o1, d1, TipoTransacao.PIX, TransacaoStatus.PENDENTE, "550e8400-e29b-41d4-a716-446655440000", idpotencykey1, createdAt);
            Transacao t2 = new Transacao(idt2, o2, d2, TipoTransacao.PIX, TransacaoStatus.PENDENTE, "bia@email.com", idpotencykey2, createdAt);
            Transacao t3 = new Transacao(idt3, o3, d3, TipoTransacao.PIX, TransacaoStatus.PENDENTE, "+5511998765432", idpotencykey3, createdAt);

            Estorno e1 = new Estorno(ide1, t1, "Transferência realizada por engano", EstornoStatus.PENDENTE, createdAt);
            Estorno e2 = new Estorno(ide2, t2, "Valor enviado incorretamente", EstornoStatus.CONCLUIDO, createdAt);
            Estorno e3 = new Estorno(ide3, t3, "Serviço não realizado", EstornoStatus.RECUSADO, createdAt);

            Page<Estorno> listar = new PageImpl<>(List.of(e1, e2, e3), paginas, 3);

            when(estornoRepository.findAll(paginas)).thenReturn(listar);

            Page<EstornoResponse> list = estornoService.list(paginas);

            assertEquals(EstornoMapper.toDTO(e1), list.getContent().get(0));
            assertEquals(EstornoMapper.toDTO(e2), list.getContent().get(1));
            assertEquals(EstornoMapper.toDTO(e3), list.getContent().get(2));

            assertEquals(2, list.getTotalPages());
            assertEquals(3, list.getTotalElements());
            assertEquals(2, list.getSize());
            assertEquals(0, list.getNumber());
        }
    }

    @Nested
    class criar {

        @Test
        @DisplayName("save")
        void create() {
            String origemId = UUID.randomUUID().toString();
            String destinoId = UUID.randomUUID().toString();
            String estornoId = UUID.randomUUID().toString();
            String transacaoId = UUID.randomUUID().toString();
            String idpotencykey = UUID.randomUUID().toString();

            LocalDateTime createdAt = LocalDateTime.now();
            EstornoRequest req = new EstornoRequest(transacaoId, "Transferência duplicada", EstornoStatus.PENDENTE, createdAt);
            Authentication auth = new UsernamePasswordAuthenticationToken("marcos_dacunha@pmi.com", null, List.of());
            Usuario uo = new Usuario(1L, "Marcos Vinicius Julio da Cunha", "402.351.019-07", "marcos_dacunha@pmi.com", "3e46Ok9nWw", Role.CLIENTE);
            Usuario ud = new Usuario(2L, "Marli Cláudia Almeida", "103.961.849-95", "marli.claudia.almeida@reval.net", "BNqZWw4M29", Role.CLIENTE);
            Carteira origem = new Carteira(origemId, uo, new BigDecimal("1000.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira destino = new Carteira(destinoId, ud, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.0");
            Transacao transacao = new Transacao(transacaoId, origem, destino, TipoTransacao.PIX, TransacaoStatus.PENDENTE, "815a8119-d033-4f9a-94ed-761192a1b210", idpotencykey, createdAt);
            Estorno estorno = new Estorno(estornoId, transacao, "Transferência duplicada", EstornoStatus.PENDENTE, createdAt);
            EstornoResponse resposta = new EstornoResponse(estornoId, transacao, estorno.getMotivo(), estorno.getStatus(), createdAt);

            when(carteiraRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(origem));
            when(transacaoRepository.findByIdAndOrigemId(transacaoId, origem.getId())).thenReturn(Optional.of(transacao));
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
                verify(transacaoRepository).findByIdAndOrigemId(req.transacaoId(), origem.getId());
                verify(estornoRepository).existsByTransacaoId(transacaoId);
                verify(estornoRepository).save(estorno);
            }
        }

        @Test
        @DisplayName("findByUsuarioEmail")
        void create_carteira_nao_encontrada() {
            String id = UUID.randomUUID().toString();
            LocalDateTime createdAt = LocalDateTime.now();
            EstornoRequest req = new EstornoRequest(id, "Destinatário incorreto", EstornoStatus.PENDENTE, createdAt);
            Authentication auth = new UsernamePasswordAuthenticationToken("simone-oliveira84@bool.com.br", null, List.of());
            Usuario usuario = new Usuario(1L, "Simone Liz Oliveira", "817.495.909-21", "simone-oliveira84@bool.com.br", "LYk6W9AAMU", Role.CLIENTE);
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
            Usuario usuario = new Usuario(1L, "Rafael Bryan Fernando Aparício", "072.355.479-01", "rafael.bryan.aparicio@inbox.com", "3212", Role.CLIENTE);
            Carteira carteira = new Carteira(id, usuario, new BigDecimal("500.00"), CarteiraStatus.ATIVA, "1.0");
            Authentication auth = new UsernamePasswordAuthenticationToken("rafael.bryan.aparicio@inbox.com", null, List.of());
            EstornoRequest req = new EstornoRequest(id, "Destinatário incorreto", EstornoStatus.PENDENTE, createdAt);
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
        @DisplayName("existsByTransacaoId")
        void create_estorno_existente() {
            Authentication auth = new UsernamePasswordAuthenticationToken("levi_kevin_brito@superativacoop.com.br", null, List.of());
            String id = UUID.randomUUID().toString();
            LocalDateTime createdAt = LocalDateTime.now();
            Usuario usuario = new Usuario(1L, "Levi Kevin Matheus Brito", "438.061.019-57", "levi_kevin_brito@superativacoop.com.br", "3212", Role.CLIENTE);
            Carteira carteira = new Carteira(id, usuario, new BigDecimal("500.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira origem = new Carteira(id, usuario, new BigDecimal("1000.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira destino = new Carteira(id, usuario, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.0");
            Transacao transacao = new Transacao(id, origem, destino, TipoTransacao.PIX, TransacaoStatus.PENDENTE, "550e8400-e29b-41d4-a716-446655440000", id, createdAt);
            EstornoRequest req = new EstornoRequest(id, "Destinatário incorreto", EstornoStatus.PENDENTE, createdAt);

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

    @Nested
    class update {

        @Test
        @DisplayName("update a new Estorno")
        void update() {
            String id = UUID.randomUUID().toString();
            LocalDateTime createdAt = LocalDateTime.now();
            EstornoRequest req = new EstornoRequest(id, "Transferência realizada por engano", EstornoStatus.PENDENTE, createdAt);
            Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
            Usuario uo = new Usuario(1L, "joao", "021.211.212-22", "joao@gmail.com", "3456", Role.CLIENTE);
            Usuario ud = new Usuario(1L, "joao", "021.211.212-22", "joao@gmail.com", "3456", Role.CLIENTE);
            Carteira origem = new Carteira(id, uo, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira destino = new Carteira(id, ud, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira carteira = new Carteira(id, uo, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.0");
            Transacao transacao = new Transacao(id, origem, destino, TipoTransacao.PIX, TransacaoStatus.PENDENTE, "+5511987654321", id, createdAt);
            Estorno estorno = new Estorno(id, transacao, "Transferência realizada por engano", EstornoStatus.PENDENTE, createdAt);

            when(carteiraRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(carteira));
            when(transacaoRepository.findByIdAndOrigemId(id, origem.getId())).thenReturn(Optional.of(transacao));
            when(estornoRepository.findById(id)).thenReturn(Optional.of(estorno));
            when(estornoRepository.save(estorno)).thenReturn(estorno);

            EstornoResponse resposta = new EstornoResponse(id, transacao, "Transferência realizada por engano", EstornoStatus.PENDENTE, createdAt);

            try (MockedStatic<EstornoMapper> mocked = mockStatic(EstornoMapper.class)) {
                mocked.when(() -> EstornoMapper.toDTO(estorno)).thenReturn(resposta);

                EstornoResponse response = estornoService.update(id, req, auth);

                assertEquals(resposta, response);
                mocked.verify(() -> EstornoMapper.toDTO(estorno));

                verify(carteiraRepository).findByUsuarioEmail(auth.getName());
                verify(transacaoRepository).findByIdAndOrigemId(id, origem.getId());
                verify(estornoRepository).findById(id);
                verify(estornoRepository).save(estorno);
            }
        }

        @Test
        void update_carteira_nao_encontrada() {
            String id = UUID.randomUUID().toString();
            LocalDateTime createdAt = LocalDateTime.now();
            Usuario usuario = new Usuario(1L, "joao", "345.678.901-23", "joaovitor@gmail.com", "Joao@123", Role.CLIENTE);
            Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
            EstornoRequest req = new EstornoRequest(id, "Transferência realizada por engano", EstornoStatus.PENDENTE, createdAt);
            Carteira origem = new Carteira(id, usuario, new BigDecimal("500.00"), CarteiraStatus.ATIVA, "1.0");

            when(carteiraRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> estornoService.update(id, req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(carteiraRepository).findByUsuarioEmail(auth.getName());
            verify(transacaoRepository, never()).findByIdAndOrigemId(id, origem.getId());
            verify(estornoRepository, never()).findById(id);
            verify(estornoRepository, never()).save(any(Estorno.class));
        }

        @Test
        @DisplayName("findByIdAndOrigemId")
        void update_transacao_nao_encontrada() {
            String id = UUID.randomUUID().toString();
            LocalDateTime createdAt = LocalDateTime.now();
            Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
            EstornoRequest req = new EstornoRequest(id, "Valor enviado incorretamente", EstornoStatus.PENDENTE, createdAt);
            Usuario uo = new Usuario(1L, "joao", "212.212.212-21", "joao@gmail.com", "2121", Role.CLIENTE);
            Usuario ud = new Usuario(2L, "joao_vitor", "212.212.212-21", "joaovitor@gmail.com", "2121", Role.CLIENTE);

            Carteira carteira = new Carteira(id, uo, new BigDecimal("500.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira destino = new Carteira(id, ud, new BigDecimal("500.00"), CarteiraStatus.ATIVA, "1.0");

            Transacao origem = new Transacao(id, carteira, destino, TipoTransacao.PIX, TransacaoStatus.PENDENTE, "a6ddab84-64af-4467-93f1-244b50b89f07", id, createdAt);

            when(carteiraRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(carteira));
            when(transacaoRepository.findByIdAndOrigemId(id, origem.getId())).thenReturn(Optional.of(origem));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> estornoService.update(id, req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(carteiraRepository).findByUsuarioEmail(auth.getName());
        }

        @Test
        void update_estorno_nao_encontrado() {
            String id = UUID.randomUUID().toString();
            LocalDateTime createdAt = LocalDateTime.now();
            Usuario uo = new Usuario(1L, "joao", "212.212.212-21", "joao@gmail.com", "2121", Role.CLIENTE);
            Usuario ud = new Usuario(2L, "joao_vitor", "212.212.212-21", "joao_vitor@gmail.com", "2121", Role.CLIENTE);
            Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
            Carteira carteira = new Carteira(id, uo, new BigDecimal("300.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira destino = new Carteira(id, ud, new BigDecimal("300.00"), CarteiraStatus.ATIVA, "1.0");
            Transacao transacao = new Transacao(id, carteira, destino, TipoTransacao.PIX, TransacaoStatus.PENDENTE, "cef5d1fe-9993-4a31-82fd-0a875e7f4a08", id, createdAt);
            EstornoRequest req = new EstornoRequest(id, "Valor enviado incorretamente", EstornoStatus.PENDENTE, createdAt);

            when(carteiraRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(carteira));
            when(transacaoRepository.findByIdAndOrigemId(id, carteira.getId())).thenReturn(Optional.of(transacao));
            when(estornoRepository.findById(id)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> estornoService.update(id, req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(carteiraRepository).findByUsuarioEmail(auth.getName());
            verify(transacaoRepository).findByIdAndOrigemId(id, carteira.getId());
            verify(estornoRepository).findById(id);
            verify(estornoRepository, never()).save(any(Estorno.class));
        }

        @Nested
        class deletar {

            @Test
            void deletar() {
                String id = UUID.randomUUID().toString();
                LocalDateTime createdAt = LocalDateTime.now();
                Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
                Usuario uo = new Usuario(1L, "joao", "716.604.960-04", "joao@gmail.com", "1111", Role.CLIENTE);
                Usuario ud = new Usuario(2L, "joao_vitor", "434.058.290-54", "joao_vitor@gmail.com", "2222", Role.CLIENTE);
                Carteira origem = new Carteira(id, uo, new BigDecimal("5000.00"), CarteiraStatus.ATIVA, "1.0");
                Carteira destino = new Carteira(id, ud, new BigDecimal("5221.00"), CarteiraStatus.ATIVA, "2.0");
                Transacao transacao = new Transacao(id, origem, destino, TipoTransacao.TRANSFERENCIA, TransacaoStatus.PENDENTE, "fdf11bb6-3001-4581-98d2-ec5480203288", id, createdAt);
                Estorno estorno = new Estorno(id, transacao, "Valor enviado incorretamente", EstornoStatus.PENDENTE, createdAt);

                when(estornoRepository.findById(id)).thenReturn(Optional.of(estorno));
                when(carteiraRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(origem));

                estornoService.delete(id, auth);

                verify(estornoRepository).findById(id);
                verify(carteiraRepository).findByUsuarioEmail(auth.getName());
                verify(estornoRepository).delete(estorno);
            }

            @Test
            void deletar_estorno_nao_encontrado() {
                String id = UUID.randomUUID().toString();
                Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
                when(estornoRepository.findById(id)).thenReturn(Optional.empty());

                ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> estornoService.delete(id, auth));

                assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
                verify(estornoRepository).findById(id);
                verify(carteiraRepository, never()).findByUsuarioEmail(auth.getName());
                verify(estornoRepository, never()).delete(any(Estorno.class));
            }

            @Test
            void deletar_carteira_nao_encontrada() {
                String id = UUID.randomUUID().toString();
                LocalDateTime createdAt = LocalDateTime.now();
                Authentication auth = new UsernamePasswordAuthenticationToken("renatoramos@pp33.com.br", null, List.of());
                Usuario uo = new Usuario(1L, "Ruan Renato Cauã Ramos", "112.548.379-22", "renatoramos@pp33.com.br", "b7eFkwitez", Role.CLIENTE);
                Usuario ud = new Usuario(2L, "Tânia Isabela Adriana Moura", "550.528.419-14", "tania_isabela_moura@nokia.com", "RSuufl1DrX", Role.CLIENTE);
                Carteira origem = new Carteira(id, uo, new BigDecimal("4000.00"), CarteiraStatus.ATIVA, "1.0");
                Carteira destino = new Carteira(id, ud, new BigDecimal("2000.00"), CarteiraStatus.ATIVA, "1.0");
                Transacao transacao = new Transacao(id, origem, destino, TipoTransacao.PAGAMENTO, TransacaoStatus.CONCLUIDA, "25be454d-5c71-4ab4-8a32-a1b4fc9d1e3f", id, createdAt);
                Estorno estorno = new Estorno(id, transacao, "Valor enviado incorretamente", EstornoStatus.CONCLUIDO, createdAt);

                when(estornoRepository.findById(id)).thenReturn(Optional.of(estorno));
                when(carteiraRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.empty());

                ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> estornoService.delete(id, auth));

                assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
                verify(estornoRepository).findById(id);
                verify(carteiraRepository).findByUsuarioEmail(auth.getName());
                verify(estornoRepository, never()).delete(estorno);
            }

            @Test
            void deletar_estorno_nao_autenticado() {
                String id = UUID.randomUUID().toString();
                LocalDateTime createdAt = LocalDateTime.now();
                Authentication auth = new UsernamePasswordAuthenticationToken("jorgeigordacosta@afujita.com.br", null, List.of());
                Usuario uo = new Usuario(1L, "Oliver Lucca Alves", "613.184.409-71", "oliver.lucca.alves@castromobile.com.br", "oThiQRxb32", Role.CLIENTE);
                Usuario ud = new Usuario(2L, "Jorge Igor Pietro da Costa", "755.268.559-02", "jorgeigordacosta@afujita.com.br", "dgquqceFhU", Role.CLIENTE);
                Carteira origem = new Carteira(id, uo, new BigDecimal("2034.32"), CarteiraStatus.ATIVA, "1.0");
                Carteira destino = new Carteira(id, ud, new BigDecimal("5032.32"), CarteiraStatus.ATIVA, "1.0");
                Transacao transacao = new Transacao(id, origem, destino, TipoTransacao.DEPOSITO, TransacaoStatus.PENDENTE, "", id, createdAt);
                Estorno estorno = new Estorno(id, transacao, "Valor enviado incorretamente", EstornoStatus.PENDENTE, createdAt);

                when(estornoRepository.findById(id)).thenReturn(Optional.of(estorno));
                when(carteiraRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(destino));

                ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> estornoService.delete(id, auth));

                assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
                verify(estornoRepository).findById(id);
                verify(carteiraRepository).findByUsuarioEmail(auth.getName());
                verify(estornoRepository, never()).delete(estorno);
            }

        }

    }

}
