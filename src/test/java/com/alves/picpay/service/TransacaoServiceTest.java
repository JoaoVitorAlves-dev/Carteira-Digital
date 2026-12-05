package com.alves.picpay.service;

import com.alves.picpay.domain.Carteira;
import com.alves.picpay.domain.Transacao;
import com.alves.picpay.domain.Usuario;
import com.alves.picpay.domain.enums.CarteiraStatus;
import com.alves.picpay.domain.enums.Role;
import com.alves.picpay.domain.enums.TipoTransacao;
import com.alves.picpay.domain.enums.TransacaoStatus;
import com.alves.picpay.dto.response.TransacaoResponse;
import com.alves.picpay.mapper.TransacaoMapper;
import com.alves.picpay.repository.CarteiraRepository;
import com.alves.picpay.repository.TransacaoRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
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
            String id = UUID.randomUUID().toString();
            LocalDateTime createdAt = LocalDateTime.now();

            Usuario uo1 = new Usuario(1L, "Geraldo Gael Geraldo Porto", "319.820.259-05", "geraldogaelporto@leonardopereira.com", "hssmSLr0OY", Role.CLIENTE);
            Usuario ud1 = new Usuario(2L, "Louise Jaqueline Freitas", "134.987.549-04", "louisejaquelinefreitas@humanfit.com.br", "AlIfo4oeMB", Role.CLIENTE);

            Usuario uo2 = new Usuario(3L, "Evelyn Mariah Rocha", "501.393.039-10", "evelyn.mariah.rocha@rizan.com.br", "I05suDGEjj", Role.CLIENTE);
            Usuario ud2 = new Usuario(4L, "Benício Marcos Vinicius Henry Souza", "150.565.639-78", "benicio.marcos.souza@emerson.com", "TzBmWUt7zL", Role.CLIENTE);

            Usuario uo3 = new Usuario(5L, "Maitê Lavínia Maya dos Santos", "657.905.599-56", "maite-dossantos99@sheilabenavente.com.br", "6SxCTjRmli", Role.CLIENTE);
            Usuario ud3 = new Usuario(6L, "Flávia Esther Aparício", "861.831.049-22", "flavia_aparicio@dominiozeladoria.com.br", "FpD7rsuC3a", Role.CLIENTE);

            Carteira co1 = new Carteira(id, uo1, new BigDecimal("532.03"), CarteiraStatus.ATIVA, "1.0");
            Carteira cd1 = new Carteira(id, ud1, new BigDecimal("732.23"), CarteiraStatus.ATIVA, "1.0");

            Carteira co2 = new Carteira(id, uo2, new BigDecimal("7500.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira cd2 = new Carteira(id, ud2, new BigDecimal("9000.72"), CarteiraStatus.ATIVA, "1.0");

            Carteira co3 = new Carteira(id, uo3, new BigDecimal("1000.00"), CarteiraStatus.ATIVA, "1.0");
            Carteira cd3 = new Carteira(id, ud3, new BigDecimal("5200.81"), CarteiraStatus.ATIVA, "1.0");

            Transacao t1 = new Transacao(id, co1, cd1, TipoTransacao.DEPOSITO, TransacaoStatus.PENDENTE, "5f31419a-d57d-40c9-b102-452348105383", id, createdAt);
            Transacao t2 = new Transacao(id, co2, cd2, TipoTransacao.PIX, TransacaoStatus.CONCLUIDA, "535431db-ccc8-4529-82c0-0d70ba6092b7", id, createdAt);
            Transacao t3 = new Transacao(id, co3, cd3, TipoTransacao.PAGAMENTO, TransacaoStatus.ESTORNADA, "d0664f9e-3b63-42f4-9292-d7e9a9b6661f", id, createdAt);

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

}
