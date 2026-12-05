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

}
