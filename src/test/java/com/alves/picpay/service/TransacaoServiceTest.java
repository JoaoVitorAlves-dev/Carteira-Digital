package com.alves.picpay.service;

import com.alves.picpay.domain.Carteira;
import com.alves.picpay.domain.Transacao;
import com.alves.picpay.domain.Usuario;
import com.alves.picpay.domain.enums.CarteiraStatus;
import com.alves.picpay.domain.enums.Role;
import com.alves.picpay.domain.enums.TipoTransacao;
import com.alves.picpay.domain.enums.TransacaoStatus;
import com.alves.picpay.dto.request.TransacaoRequest;
import com.alves.picpay.dto.response.TransacaoResponse;
import com.alves.picpay.mapper.TransacaoMapper;
import com.alves.picpay.repository.CarteiraRepository;
import com.alves.picpay.repository.TransacaoRepository;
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
public class TransacaoServiceTest {

    @Mock
    private TransacaoRepository transacaoRepository;

    @Mock
    private CarteiraRepository carteiraRepository;

    @InjectMocks
    private TransacaoService transacaoService;

    @Nested
    class listar {

        @Test
        void list() {
            Pageable paginas = PageRequest.of(0, 2, Sort.by("id"));
            String co1id = UUID.randomUUID().toString();
            String co2id = UUID.randomUUID().toString();
            String co3id = UUID.randomUUID().toString();
            String co4id = UUID.randomUUID().toString();
            String co5id = UUID.randomUUID().toString();
            String co6id = UUID.randomUUID().toString();
            String co7id = UUID.randomUUID().toString();
            String co8id = UUID.randomUUID().toString();
            String co9id = UUID.randomUUID().toString();
            String idpotencykey1 = UUID.randomUUID().toString();
            String idpotencykey2 = UUID.randomUUID().toString();
            String idpotencykey3 = UUID.randomUUID().toString();
            LocalDateTime createdAt = LocalDateTime.now();

            Usuario uo1 = new Usuario(1L, "Geraldo Gael Geraldo Porto", "319.820.259-05", "geraldogaelporto@leonardopereira.com", "hssmSLr0OY", Role.CLIENTE);
            Usuario ud1 = new Usuario(2L, "Louise Jaqueline Freitas", "134.987.549-04", "louisejaquelinefreitas@humanfit.com.br", "AlIfo4oeMB", Role.CLIENTE);

            Usuario uo2 = new Usuario(3L, "Evelyn Mariah Rocha", "501.393.039-10", "evelyn.mariah.rocha@rizan.com.br", "I05suDGEjj", Role.CLIENTE);
            Usuario ud2 = new Usuario(4L, "Benício Marcos Vinicius Henry Souza", "150.565.639-78", "benicio.marcos.souza@emerson.com", "TzBmWUt7zL", Role.CLIENTE);

            Usuario uo3 = new Usuario(5L, "Maitê Lavínia Maya dos Santos", "657.905.599-56", "maite-dossantos99@sheilabenavente.com.br", "6SxCTjRmli", Role.CLIENTE);
            Usuario ud3 = new Usuario(6L, "Flávia Esther Aparício", "861.831.049-22", "flavia_aparicio@dominiozeladoria.com.br", "FpD7rsuC3a", Role.CLIENTE);

            Carteira co1 = new Carteira(co1id, uo1, new BigDecimal("532.03"), CarteiraStatus.ATIVA, "1.0");
            Carteira cd1 = new Carteira(co2id, ud1, new BigDecimal("732.23"), CarteiraStatus.ATIVA, "1.0");

            Carteira co2 = new Carteira(co3id, uo2, new BigDecimal("7500.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira cd2 = new Carteira(co4id, ud2, new BigDecimal("9000.72"), CarteiraStatus.ATIVA, "1.0");

            Carteira co3 = new Carteira(co5id, uo3, new BigDecimal("1000.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira cd3 = new Carteira(co6id, ud3, new BigDecimal("5200.81"), CarteiraStatus.ATIVA, "1.0");

            Transacao t1 = new Transacao(co7id, co1, cd1, TipoTransacao.DEPOSITO, TransacaoStatus.PENDENTE, "5f31419a-d57d-40c9-b102-452348105383", idpotencykey1, createdAt);
            Transacao t2 = new Transacao(co8id, co2, cd2, TipoTransacao.PIX, TransacaoStatus.CONCLUIDA, "535431db-ccc8-4529-82c0-0d70ba6092b7", idpotencykey2, createdAt);
            Transacao t3 = new Transacao(co9id, co3, cd3, TipoTransacao.PAGAMENTO, TransacaoStatus.ESTORNADA, "d0664f9e-3b63-42f4-9292-d7e9a9b6661f", idpotencykey3, createdAt);

            Page<Transacao> listar = new PageImpl<>(List.of(t1, t2, t3), paginas, 3);

            when(transacaoRepository.findAll(paginas)).thenReturn(listar);

            Page<TransacaoResponse> result = transacaoService.list(paginas);

            assertEquals(TransacaoMapper.toDTO(t1), result.getContent().get(0));
            assertEquals(TransacaoMapper.toDTO(t2), result.getContent().get(1));
            assertEquals(TransacaoMapper.toDTO(t3), result.getContent().get(2));

            assertEquals(3, result.getTotalElements());
            assertEquals(2, result.getSize());
            assertEquals(2, result.getTotalPages());
            assertEquals(0, result.getNumber());
        }
    }

    @Nested
    class create {

        @Test
        void create() {
            Authentication auth = new UsernamePasswordAuthenticationToken("pietro.isaac.castro@ortovip.com.br", null, List.of());
            String origemId = UUID.randomUUID().toString();
            String destinoId = UUID.randomUUID().toString();
            String transacaoId = UUID.randomUUID().toString();
            String idpotency = UUID.randomUUID().toString();
            LocalDateTime createdAt = LocalDateTime.now();

            Usuario uo = new Usuario(1L, "Pietro Isaac Castro", "063.575.259-01", "pietro.isaac.castro@ortovip.com.br", "ZxFScDIgTw", Role.CLIENTE);
            Usuario ud = new Usuario(2L, "Matheus Daniel da Cruz", "416.233.289-42", "matheusdanieldacruz@dkcarmo.com", "f1XwsNaI5o", Role.CLIENTE);

            Carteira origem = new Carteira(origemId, uo, new BigDecimal("600.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira destino = new Carteira(destinoId, ud, new BigDecimal("7500.00"), CarteiraStatus.ATIVA, "1.0");

            TransacaoRequest req = new TransacaoRequest(origem.getId(), destino.getId(), TipoTransacao.PIX, TransacaoStatus.PENDENTE, "1236ce99-5473-4461-b1b4-bd65c6ccfeb3", idpotency, createdAt);
            Transacao transacao = new Transacao(transacaoId, origem, destino, TipoTransacao.PIX, TransacaoStatus.PENDENTE, "1236ce99-5473-4461-b1b4-bd65c6ccfeb3", idpotency, createdAt);

            TransacaoResponse resposta = new TransacaoResponse(transacaoId, origem, destino, TipoTransacao.PIX, "1236ce99-5473-4461-b1b4-bd65c6ccfeb3", idpotency, createdAt);

            when(carteiraRepository.findById(req.carteiraOrigemId())).thenReturn(Optional.of(origem));
            when(carteiraRepository.findById(req.carteiraDestinoId())).thenReturn(Optional.of(destino));
            when(transacaoRepository.save(transacao)).thenReturn(transacao);

            try (MockedStatic<TransacaoMapper> mocked = mockStatic(TransacaoMapper.class)) {
                mocked.when(() -> TransacaoMapper.toEntity(req, origem, destino)).thenReturn(transacao);
                mocked.when(() -> TransacaoMapper.toDTO(transacao)).thenReturn(resposta);

                TransacaoResponse response = transacaoService.create(req, auth);

                assertEquals(resposta, response);
                mocked.verify(() -> TransacaoMapper.toEntity(req, origem, destino));
                mocked.verify(() -> TransacaoMapper.toDTO(transacao));
                verify(carteiraRepository).findById(req.carteiraOrigemId());
                verify(carteiraRepository).findById(req.carteiraDestinoId());

                verify(transacaoRepository).save(transacao);
            }
        }

        @Test
        void create_origem_nao_encontrada() {
            String origemId = UUID.randomUUID().toString();
            String destinoId = UUID.randomUUID().toString();
            String idpotencykey = UUID.randomUUID().toString();
            LocalDateTime createdAt = LocalDateTime.now();
            Authentication auth = new UsernamePasswordAuthenticationToken("victor.claudio.dossantos@rgsa.com.br", null, List.of());
            TransacaoRequest req = new TransacaoRequest(origemId, destinoId, TipoTransacao.PIX, TransacaoStatus.PENDENTE, "539b429f-4b8c-4d0e-977e-68c8cf461962", idpotencykey, createdAt);

            when(carteiraRepository.findById(origemId)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> transacaoService.create(req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(carteiraRepository, times(1)).findById(req.carteiraOrigemId());
            verify(carteiraRepository, never()).findById(req.carteiraDestinoId());
            verify(carteiraRepository, never()).save(any(Carteira.class));
        }

        @Test
        void create_destino_nao_encontrado() {
            String id = UUID.randomUUID().toString();
            LocalDateTime createdAt = LocalDateTime.now();
            Authentication auth = new UsernamePasswordAuthenticationToken("victor.claudio.dossantos@rgsa.com.br", null, List.of());
            Usuario usuario = new Usuario(1L, "Kaique Juan Melo", "270.511.539-00", "juanmelo@munhozengenharia.com.br", "aO60FbSNTx", Role.CLIENTE);
            TransacaoRequest req = new TransacaoRequest(id, id, TipoTransacao.PIX, TransacaoStatus.PENDENTE, "539b429f-4b8c-4d0e-977e-68c8cf461962", id, createdAt);

            Carteira origem = new Carteira(id, usuario, new BigDecimal("7500.00"), CarteiraStatus.ATIVA, "1.0");

            when(carteiraRepository.findById(req.carteiraOrigemId())).thenReturn(Optional.of(origem));
            when(carteiraRepository.findById(req.carteiraDestinoId())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> transacaoService.create(req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(carteiraRepository).findById(req.carteiraOrigemId());
            verify(carteiraRepository).findById(req.carteiraDestinoId());
            verify(transacaoRepository, never()).save(any(Transacao.class));
        }

        @Test
        void create_transacao_nao_autenticada() {
            String origemId = UUID.randomUUID().toString();
            String destinoId = UUID.randomUUID().toString();
            String idpotencykey = UUID.randomUUID().toString();
            LocalDateTime createdAt = LocalDateTime.now();
            Authentication auth = new UsernamePasswordAuthenticationToken("marcos_dacunha@pmi.com", null, List.of());
            Usuario uo = new Usuario(1L, "Lara Stella Cardoso", "270.511.539-00", "lara.cardoso@flexchange.com.br", "Epn05Jw5qg", Role.CLIENTE);
            Usuario ud = new Usuario(2L, "Jéssica Louise Viana", "698.069.779-04", "jessica-viana99@hotmail.com", "xEOryn8bPs", Role.CLIENTE);
            TransacaoRequest req = new TransacaoRequest(origemId, destinoId, TipoTransacao.PIX, TransacaoStatus.PENDENTE, "dc1a7eda-e67e-4d54-a6a4-c85c91f03131", idpotencykey, createdAt);

            Carteira origem = new Carteira(origemId, uo, new BigDecimal("9500.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira destino = new Carteira(destinoId, ud, new BigDecimal("700.00"), CarteiraStatus.ATIVA, "1.0");

            when(carteiraRepository.findById(req.carteiraOrigemId())).thenReturn(Optional.of(origem));
            when(carteiraRepository.findById(req.carteiraDestinoId())).thenReturn(Optional.of(destino));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> transacaoService.create(req, auth));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
            verify(carteiraRepository).findById(req.carteiraOrigemId());
            verify(carteiraRepository).findById(req.carteiraDestinoId());
            verify(transacaoRepository, never()).save(any(Transacao.class));
        }
    }

    @Nested
    class update {

        @Test
        void update() {
            Authentication auth = new UsernamePasswordAuthenticationToken("andrerobertonascimento@pubdesign.com.br", null, List.of());
            LocalDateTime createdAt = LocalDateTime.now();
            String origemId = UUID.randomUUID().toString();
            String destinoId = UUID.randomUUID().toString();
            String idempotencykey1 = UUID.randomUUID().toString();
            String idTransacao = UUID.randomUUID().toString();
            Usuario uo = new Usuario(1L, "André Roberto Pedro Henrique Nascimento", "667.359.239-79", "andrerobertonascimento@pubdesign.com.br", "J8EUOguuDZ", Role.CLIENTE);
            Usuario ud = new Usuario(2L, "Catarina Tânia Renata de Paula", "760.322.029-76", "catarina_tania_depaula@metroquali.com.br", "I4XKGmdM7F", Role.CLIENTE);
            Carteira origem = new Carteira(origemId, uo, new BigDecimal("5984.21"), CarteiraStatus.ATIVA, "1.0");
            Carteira destino = new Carteira(destinoId, ud, new BigDecimal("4984.64"), CarteiraStatus.ATIVA, "1.0");
            TransacaoRequest req = new TransacaoRequest(origemId, destinoId, TipoTransacao.PIX, TransacaoStatus.PENDENTE, "23b7491d-6308-41e8-9524-db3abf854b8a", idempotencykey1, createdAt);
            Transacao transacao = new Transacao(idTransacao, origem, destino, TipoTransacao.PIX, TransacaoStatus.PENDENTE, "23b7491d-6308-41e8-9524-db3abf854b8a", idempotencykey1, createdAt);
            TransacaoResponse resposta = new TransacaoResponse(idTransacao, origem, destino, TipoTransacao.PIX, "23b7491d-6308-41e8-9524-db3abf854b8a", idempotencykey1, createdAt);

            when(carteiraRepository.findById(req.carteiraOrigemId())).thenReturn(Optional.of(origem));
            when(carteiraRepository.findById(req.carteiraDestinoId())).thenReturn(Optional.of(destino));
            when(transacaoRepository.findById(idTransacao)).thenReturn(Optional.of(transacao));
            when(transacaoRepository.save(transacao)).thenReturn(transacao);

            try (MockedStatic<TransacaoMapper> mocked = mockStatic(TransacaoMapper.class)) {
                mocked.when(() -> TransacaoMapper.toDTO(transacao)).thenReturn(resposta);

                TransacaoResponse response = transacaoService.update(idTransacao, req, auth);

                mocked.verify(() -> TransacaoMapper.toDTO(transacao));
                assertEquals(resposta, response);
                verify(carteiraRepository).findById(req.carteiraOrigemId());
                verify(carteiraRepository).findById(req.carteiraDestinoId());
                verify(transacaoRepository).findById(idTransacao);
                verify(transacaoRepository).save(transacao);
            }
        }

        @Test
        void update_transacao_nao_encontrada() {
            Authentication auth = new UsernamePasswordAuthenticationToken("breno_caua_drumond@urbam.com.br", null, List.of());
            String id = UUID.randomUUID().toString();
            String idempotencykey = UUID.randomUUID().toString();
            String origemId = UUID.randomUUID().toString();
            String destinoId = UUID.randomUUID().toString();
            LocalDateTime createdAt = LocalDateTime.now();
            TransacaoRequest req = new TransacaoRequest(origemId, destinoId, TipoTransacao.PIX, TransacaoStatus.PENDENTE, "7009d17e-fe23-444c-ba8f-012df635582c", idempotencykey, createdAt);

            when(transacaoRepository.findById(id)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> transacaoService.update(id, req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(transacaoRepository).findById(id);
            verify(carteiraRepository, never()).findById(origemId);
            verify(carteiraRepository, never()).findById(destinoId);
            verify(transacaoRepository, never()).save(any(Transacao.class));
        }

        @Test
        void update_origem_nao_encontrada() {
            String id = UUID.randomUUID().toString();
            String idempotencykey = UUID.randomUUID().toString();
            String origemId = UUID.randomUUID().toString();
            String destinoId = UUID.randomUUID().toString();
            Authentication auth = new UsernamePasswordAuthenticationToken("yago.filipe.rocha@estadao.com.br", null, List.of());

            LocalDateTime createdAt = LocalDateTime.now();

            Usuario uo = new Usuario(1L, "Yago Filipe Tomás Rocha", "211.112.389-79", "yago.filipe.rocha@estadao.com.br", "yPKwgzy1gn", Role.CLIENTE);
            Usuario ud = new Usuario(2L, "João Pedro Henrique Alves", "251.618.929-00", "joaopedroalves@fertau.com.br", "DHMx5TtH5U", Role.CLIENTE);

            Carteira origem = new Carteira(origemId, uo, new BigDecimal("500.00"), CarteiraStatus.ATIVA, "2.0");
            Carteira destino = new Carteira(destinoId, ud, new BigDecimal("431.00"), CarteiraStatus.ATIVA, "2.0");

            Transacao transacao = new Transacao(id, origem, destino, TipoTransacao.TRANSFERENCIA, TransacaoStatus.CONCLUIDA, "997afd32-b198-4fe8-892b-f6c4c91234a4", idempotencykey, createdAt);

            TransacaoRequest req = new TransacaoRequest(origemId, destinoId, TipoTransacao.PAGAMENTO, TransacaoStatus.CONCLUIDA, "997afd32-b198-4fe8-892b-f6c4c91234a4", idempotencykey, createdAt);

            when(transacaoRepository.findById(id)).thenReturn(Optional.of(transacao));
            when(carteiraRepository.findById(req.carteiraOrigemId())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> transacaoService.update(id, req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(transacaoRepository).findById(id);
            verify(carteiraRepository).findById(req.carteiraOrigemId());
            verify(carteiraRepository, never()).findById(req.carteiraDestinoId());
            verify(transacaoRepository, never()).save(transacao);
        }

        @Test
        void update_destino_nao_encontrada() {
            Authentication auth = new UsernamePasswordAuthenticationToken("claudia_fabiana_dasneves@caporal.biz", null, List.of());
            String id = UUID.randomUUID().toString();
            String idempotencykey = UUID.randomUUID().toString();
            String origemId = UUID.randomUUID().toString();
            String destinoId = UUID.randomUUID().toString();

            LocalDateTime createdAt = LocalDateTime.now();

            Usuario uo = new Usuario(1L, "Cláudia Fabiana das Neves", "107.215.539-74", "claudia_fabiana_dasneves@caporal.biz", "UNxelBOazG", Role.CLIENTE);
            Usuario ud = new Usuario(2L, "Murilo Thiago Cavalcanti", "740.879.139-61", "murilo_thiago_cavalcanti@suzano.com.br", "JiCzRR8WQB", Role.CLIENTE);

            Carteira origem = new Carteira(origemId, uo, new BigDecimal("6043.00"), CarteiraStatus.ATIVA, "2.0");
            Carteira destino = new Carteira(destinoId, ud, new BigDecimal("2182.00"), CarteiraStatus.ATIVA, "2.0");

            Transacao transacao = new Transacao(id, origem, destino, TipoTransacao.TRANSFERENCIA, TransacaoStatus.CONCLUIDA, "602997d9-58ec-4188-84e0-591e1821c04f", idempotencykey, createdAt);
            TransacaoRequest req = new TransacaoRequest(origemId, destinoId, TipoTransacao.PAGAMENTO, TransacaoStatus.CONCLUIDA, "602997d9-58ec-4188-84e0-591e1821c04f", idempotencykey, createdAt);

            when(transacaoRepository.findById(id)).thenReturn(Optional.of(transacao));
            when(carteiraRepository.findById(req.carteiraOrigemId())).thenReturn(Optional.of(origem));
            when(carteiraRepository.findById(req.carteiraDestinoId())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> transacaoService.update(id, req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(transacaoRepository).findById(id);
            verify(carteiraRepository).findById(req.carteiraOrigemId());
            verify(carteiraRepository).findById(req.carteiraDestinoId());
            verify(transacaoRepository, never()).save(transacao);
        }

        @Test
        void update_nao_autenticado() {
            Authentication auth = new UsernamePasswordAuthenticationToken("cecilia_aparicio@ig.com", null, List.of());
            String id = UUID.randomUUID().toString();
            String idempotencykey = UUID.randomUUID().toString();
            String origemId = UUID.randomUUID().toString();
            String destinoId = UUID.randomUUID().toString();

            LocalDateTime createdAt = LocalDateTime.now();

            Usuario uo = new Usuario(1L, "Liz Jennifer Bruna Carvalho", "734.256.009-07", "lizjennifercarvalho@hoatmail.com", "UNxelBOazG", Role.CLIENTE);
            Usuario ud = new Usuario(2L, "Severino Renan Vitor Souza", "217.061.129-04", "severino_souza@br.loreal.com", "mZe6dhnxRG", Role.CLIENTE);

            Carteira origem = new Carteira(origemId, uo, new BigDecimal("4833.00"), CarteiraStatus.ATIVA, "2.0");
            Carteira destino = new Carteira(destinoId, ud, new BigDecimal("3216.00"), CarteiraStatus.ATIVA, "2.0");

            Transacao transacao = new Transacao(id, origem, destino, TipoTransacao.TRANSFERENCIA, TransacaoStatus.CONCLUIDA, "63b88b29-e08d-4c64-a15c-050df45be499", idempotencykey, createdAt);
            TransacaoRequest req = new TransacaoRequest(origemId, destinoId, TipoTransacao.PAGAMENTO, TransacaoStatus.CONCLUIDA, "63b88b29-e08d-4c64-a15c-050df45be499", idempotencykey, createdAt);

            when(transacaoRepository.findById(id)).thenReturn(Optional.of(transacao));
            when(carteiraRepository.findById(req.carteiraOrigemId())).thenReturn(Optional.of(origem));
            when(carteiraRepository.findById(req.carteiraDestinoId())).thenReturn(Optional.of(destino));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> transacaoService.update(id, req, auth));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
            verify(transacaoRepository).findById(id);
            verify(carteiraRepository).findById(req.carteiraOrigemId());
            verify(carteiraRepository).findById(req.carteiraDestinoId());
            verify(transacaoRepository, never()).save(transacao);
        }

        @Test
        void update_origem_diferentes() {
            Authentication auth = new UsernamePasswordAuthenticationToken("breno.martin.aragao@tam.com.br", null, List.of());
            String id = UUID.randomUUID().toString();
            String idempotencykey = UUID.randomUUID().toString();
            String origemId = UUID.randomUUID().toString();
            String destinoId = UUID.randomUUID().toString();

            LocalDateTime createdAt = LocalDateTime.now();

            Usuario uo = new Usuario(1L, "Breno Martin Marcos Vinicius Aragão", "120.694.279-78", "breno.martin.aragao@tam.com.br", "o2UWhycth4", Role.CLIENTE);
            Usuario ud = new Usuario(2L, "Emanuel Cauê Jorge Monteiro", "327.881.139-94", "emanuel-monteiro90@bol.co.br", "XM329DnOhc", Role.CLIENTE);

            Carteira origem = new Carteira(origemId, uo, new BigDecimal("9218.00"), CarteiraStatus.ATIVA, "2.0");
            Carteira destino = new Carteira(destinoId, ud, new BigDecimal("1202.00"), CarteiraStatus.ATIVA, "2.0");

            Transacao transacao = new Transacao(id, origem, destino, TipoTransacao.TRANSFERENCIA, TransacaoStatus.CONCLUIDA, "937cbd3e-6edc-42e6-bb54-d8fb234a97cd", idempotencykey, createdAt);
            TransacaoRequest req = new TransacaoRequest(origemId, destinoId, TipoTransacao.PAGAMENTO, TransacaoStatus.CONCLUIDA, "937cbd3e-6edc-42e6-bb54-d8fb234a97cd", idempotencykey, createdAt);

            when(transacaoRepository.findById(id)).thenReturn(Optional.of(transacao));
            when(carteiraRepository.findById(req.carteiraOrigemId())).thenReturn(Optional.of(destino));
            when(carteiraRepository.findById(req.carteiraDestinoId())).thenReturn(Optional.of(destino));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> transacaoService.update(id, req, auth));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
            verify(transacaoRepository).findById(id);
            verify(carteiraRepository).findById(req.carteiraOrigemId());
            verify(carteiraRepository).findById(req.carteiraDestinoId());
            verify(transacaoRepository, never()).save(transacao);
        }
    }

    @Nested
    class deletar {

        @Test
        void deletar() {
            String id = UUID.randomUUID().toString();
            String idempotencykey = UUID.randomUUID().toString();
            String transacaoId = UUID.randomUUID().toString();
            String origemId = UUID.randomUUID().toString();
            String destinoId = UUID.randomUUID().toString();

            LocalDateTime createdAt = LocalDateTime.now();

            Authentication auth = new UsernamePasswordAuthenticationToken("lucca-galvao95@gmx.ca", null, List.of());

            Usuario usuarioOrigem = new Usuario(1L, "Lucca Nathan Galvão", "089.495.329-05", "lucca-galvao95@gmx.ca", "r6utxepbwt", Role.CLIENTE);
            Usuario usuarioDestino = new Usuario(2L, "Iago Osvaldo Aparício", "310.544.469-62", "iago-aparicio72@victorseguros.com.br", "3ZxwjmI65T", Role.CLIENTE);

            Carteira origem = new Carteira(origemId, usuarioOrigem, new BigDecimal("3093.21"), CarteiraStatus.ATIVA, "1.0");
            Carteira destino = new Carteira(destinoId, usuarioDestino, new BigDecimal("2102.21"), CarteiraStatus.ATIVA, "1.0");

            Transacao transacao = new Transacao(transacaoId, origem, destino, TipoTransacao.TRANSFERENCIA, TransacaoStatus.CONCLUIDA, "a3de8a3e-fd05-4d5e-b0ad-d3ed4884355e", idempotencykey, createdAt);

            when(carteiraRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(origem));
            when(transacaoRepository.findById(id)).thenReturn(Optional.of(transacao));

            transacaoService.delete(id, auth);

            verify(carteiraRepository).findByUsuarioEmail(auth.getName());
            verify(transacaoRepository).findById(id);
            verify(transacaoRepository).delete(transacao);
        }

        @Test
        void deletar_origem_nao_encontrada() {
            String id = UUID.randomUUID().toString();
            Authentication auth = new UsernamePasswordAuthenticationToken("isaac.bernardo.dacruz@lukin4.com.br", null, List.of());
            when(carteiraRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> transacaoService.delete(id, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(carteiraRepository).findByUsuarioEmail(auth.getName());
            verify(transacaoRepository, never()).findById(id);
            verify(transacaoRepository, never()).delete(any(Transacao.class));
        }

        @Test
        void deletar_transacao_nao_encontrada() {
            Authentication auth = new UsernamePasswordAuthenticationToken("vicente_almada@santosdumonthospital.com", null, List.of());
            String id = UUID.randomUUID().toString();
            String transacaoId = UUID.randomUUID().toString();
            Usuario uo = new Usuario(1L, "Vicente Igor Breno Almada", "690.155.912-70", "vicente_almada@santosdumonthospital.com", "qq3qNycxTA", Role.CLIENTE);

            Carteira origem = new Carteira(id, uo, new BigDecimal("300.00"), CarteiraStatus.ATIVA, "1.0");

            when(carteiraRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(origem));
            when(transacaoRepository.findById(transacaoId)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> transacaoService.delete(transacaoId, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(carteiraRepository).findByUsuarioEmail(auth.getName());
            verify(transacaoRepository).findById(transacaoId);
            verify(transacaoRepository, never()).save(any(Transacao.class));
        }

        @Test
        void deletar_origens_diferentes() {
            Authentication auth = new UsernamePasswordAuthenticationToken("vicente_almada@santosdumonthospital.com", null, List.of());
            LocalDateTime createdAt = LocalDateTime.now();
            String origemId = UUID.randomUUID().toString();
            String destinoId = UUID.randomUUID().toString();
            String transacaoId = UUID.randomUUID().toString();
            String idempotencykey = UUID.randomUUID().toString();

            Usuario uo = new Usuario(1L, "Mateus Tomás Nelson Porto", "832.853.159-38", "mateustomasporto@locare-eventos.com.br", "OfxF0UjlRu", Role.CLIENTE);
            Usuario ud = new Usuario(2L, "André Rafael Carlos Eduardo Costa", "752.496.335-10", "andre.rafael.costa@uou.com.br", "TNRLR42F1k", Role.CLIENTE);

            Carteira origem = new Carteira(origemId, uo, new BigDecimal("5321.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira destino = new Carteira(destinoId, ud, new BigDecimal("9328.00"), CarteiraStatus.ATIVA, "1.0");

            Transacao transacao = new Transacao(transacaoId, origem, destino, TipoTransacao.DEPOSITO, TransacaoStatus.CONCLUIDA, "", idempotencykey, createdAt);

            when(carteiraRepository.findByUsuarioEmail(auth.getName())).thenReturn(Optional.of(destino));
            when(transacaoRepository.findById(transacaoId)).thenReturn(Optional.of(transacao));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> transacaoService.delete(transacaoId, auth));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
            verify(carteiraRepository).findByUsuarioEmail(auth.getName());
            verify(transacaoRepository).findById(transacaoId);
            verify(transacaoRepository, never()).delete(transacao);
        }

    }

}
