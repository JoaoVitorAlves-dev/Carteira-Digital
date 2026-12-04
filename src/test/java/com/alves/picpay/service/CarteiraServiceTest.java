package com.alves.picpay.service;

import com.alves.picpay.domain.Carteira;
import com.alves.picpay.domain.Usuario;
import com.alves.picpay.domain.enums.CarteiraStatus;
import com.alves.picpay.domain.enums.Role;
import com.alves.picpay.dto.request.CarteiraRequest;
import com.alves.picpay.dto.response.CarteiraResponse;
import com.alves.picpay.mapper.CarteiraMapper;
import com.alves.picpay.repository.CarteiraRepository;
import com.alves.picpay.repository.UsuarioRepository;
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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CarteiraServiceTest {

    @Mock
    private CarteiraRepository carteiraRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CarteiraService carteiraService;

    @Nested
    class listar {

        @Test
        void listar() {
            Pageable pageable = PageRequest.of(0, 2, Sort.by("id"));

            Usuario u1 = new Usuario(1L, "João", "353.531.252-41", "ytmarcos43@gmail.com", "1345", Role.CLIENTE);
            Usuario u2 = new Usuario(2L, "Lorenzo", "343.922.672-31", "joao@gmail.com", "1235", Role.CLIENTE);
            Usuario u3 = new Usuario(3L, "Cadar", "112.233.341-24", "joaovitor@gmail.com", "1345", Role.CLIENTE);

            Carteira c1 = new Carteira(UUID.randomUUID().toString(), u1, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.4");
            Carteira c2 = new Carteira(UUID.randomUUID().toString(), u2, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.4");
            Carteira c3 = new Carteira(UUID.randomUUID().toString(), u3, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.4");

            Page<Carteira> carteiras = new PageImpl<>(List.of(c1, c2, c3), pageable, 3);

            when(carteiraRepository.findAll(pageable)).thenReturn(carteiras);

            Page<CarteiraResponse> resultado = carteiraService.listar(pageable);

            assertEquals(CarteiraMapper.toDTO(c1), resultado.getContent().get(0));
            assertEquals(CarteiraMapper.toDTO(c2), resultado.getContent().get(1));
            assertEquals(CarteiraMapper.toDTO(c3), resultado.getContent().get(2));

            assertEquals(3, resultado.getTotalElements());
            assertEquals(2, resultado.getTotalPages());
            assertEquals(0, resultado.getNumber());
            assertEquals(2, resultado.getSize());

            verify(carteiraRepository).findAll(pageable);
        }

    }

    @Nested
    class CarteiraCriar {

        @Test
        @DisplayName("cria uma carteira com sucesso")
        void criarCarteira() {
            String uuid = UUID.randomUUID().toString();
            CarteiraRequest req = new CarteiraRequest(1L, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.4");
            Usuario usuario = new Usuario(1L, "João", "013.921.202-21", "ytmarcos43@gmail.com", "12345", Role.CLIENTE);
            Carteira carteira = new Carteira(uuid, usuario, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.4");
            Authentication auth = new UsernamePasswordAuthenticationToken("ytmarcos43@gmail.com", null, List.of());
            CarteiraResponse resposta = new CarteiraResponse(uuid, usuario, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.4");

            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
            when(carteiraRepository.save(any(Carteira.class))).thenReturn(carteira);

            try (MockedStatic<CarteiraMapper> mocked = mockStatic(CarteiraMapper.class)) {
                mocked.when(() -> CarteiraMapper.toEntity(req, usuario)).thenReturn(carteira);
                mocked.when(() -> CarteiraMapper.toDTO(carteira)).thenReturn(resposta);

                CarteiraResponse response = carteiraService.criar(req, auth);

                assertEquals(resposta, response);
                mocked.verify(() -> CarteiraMapper.toEntity(req, usuario));
                mocked.verify(() -> CarteiraMapper.toDTO(carteira));
                verify(usuarioRepository).findById(1L);
                verify(carteiraRepository).save(any(Carteira.class));
            }

        }

        @Test
        @DisplayName("Criar carteira com erro de busca de id")
        void criarCarteira_erro_busca_por_id() {
            CarteiraRequest req = new CarteiraRequest(1L, new BigDecimal("1000.00"), CarteiraStatus.ATIVA, "1.5");
            Authentication auth = new UsernamePasswordAuthenticationToken("joao9899@gmail.com", null, List.of());

            when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> carteiraService.criar(req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(usuarioRepository).findById(1L);
            verify(carteiraRepository, never()).save(any(Carteira.class));
        }

        @Test
        void criarCarteira_sem_autorizacao() {
            CarteiraRequest req = new CarteiraRequest(1L, new BigDecimal("1000.00"), CarteiraStatus.ATIVA, "4.1");
            Usuario usuario = new Usuario(1L, "João", "212.212.331-21", "joaofucture@gmail.com", "12345", Role.CLIENTE);
            Authentication auth = new UsernamePasswordAuthenticationToken("joaoantfucture@gmail.com", null, List.of());

            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> carteiraService.criar(req, auth));

            assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
            verify(usuarioRepository).findById(1L);
            verify(carteiraRepository, never()).save(any(Carteira.class));
        }

    }

    @Nested
    class atualizarCarteira {

        @Test
        void atualizarCarteira() {
            String uuid = UUID.randomUUID().toString();
            CarteiraRequest req = new CarteiraRequest(1L, new BigDecimal("200.00"), CarteiraStatus.ATIVA, "10.10");
            Authentication auth = new UsernamePasswordAuthenticationToken("joao.alves@gmail.com", null, List.of());
            Usuario usuario = new Usuario(1L, "joao", "021.334.421-21", "joao.alves@gmail.com", "1234", Role.CLIENTE);
            Carteira carteira = new Carteira(uuid, usuario, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "5.10");
            CarteiraResponse resposta = new CarteiraResponse(uuid, usuario, new BigDecimal("200.00"), CarteiraStatus.ATIVA, "10.10");

            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
            when(carteiraRepository.findByIdAndUsuarioId(uuid, 1L)).thenReturn(Optional.of(carteira));
            when(carteiraRepository.save(any(Carteira.class))).thenReturn(carteira);

            try (MockedStatic<CarteiraMapper> mocked = mockStatic(CarteiraMapper.class)) {
                mocked.when(() -> CarteiraMapper.toDTO(carteira)).thenReturn(resposta);

                CarteiraResponse response = carteiraService.atualizar(uuid, req, auth);

                assertEquals(resposta, response);
                mocked.verify(() -> CarteiraMapper.toDTO(carteira));
                verify(usuarioRepository).findById(1L);
                verify(carteiraRepository).findByIdAndUsuarioId(uuid, 1L);
                verify(carteiraRepository).save(any(Carteira.class));
            }
        }

        @Test
        void atualizarCarteira_usuario_nao_encontrado() {
            String uuid = UUID.randomUUID().toString();
            Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
            CarteiraRequest req = new CarteiraRequest(99L, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.0");

            when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> carteiraService.atualizar(uuid, req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(usuarioRepository).findById(99L);
            verify(carteiraRepository, never()).save(any(Carteira.class));
        }

        @Test
        void atualizarCarteira_sem_autorizacao() {
            String uuid = UUID.randomUUID().toString();
            Usuario usuario = new Usuario(1L, "joao", "021.334.421-21", "joao.alves@gmail.com", "1234", Role.CLIENTE);
            CarteiraRequest req = new CarteiraRequest(1L, new BigDecimal("59428.00"), CarteiraStatus.ATIVA, "5.9");
            Authentication auth = new UsernamePasswordAuthenticationToken("joao.alves.jorlan@gmail.com", null, List.of());

            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> carteiraService.atualizar(uuid, req, auth));

            assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
            verify(usuarioRepository).findById(1L);
            verify(carteiraRepository, never()).save(any(Carteira.class));
        }
    }

    @Nested
    class apagar {

        @Test
        void apagar() {
            String uuid = UUID.randomUUID().toString();
            Usuario usuario = new Usuario(1L, "joao", "021.334.421-21", "joao.alves@gmail.com", "1234", Role.CLIENTE);
            Carteira carteira = new Carteira(uuid, usuario, new BigDecimal("1000.00"), CarteiraStatus.ATIVA, "9.0");
            Authentication auth = new UsernamePasswordAuthenticationToken("joao.alves@gmail.com", null, List.of());

            when(carteiraRepository.findById(uuid)).thenReturn(Optional.of(carteira));

            carteiraService.apagar(uuid, auth);

            verify(carteiraRepository).findById(uuid);
            verify(carteiraRepository).delete(carteira);
        }

        @Test
        void apagar_carteira_nao_encontrada() {
            String uuid = UUID.randomUUID().toString();
            Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());

            when(carteiraRepository.findById(uuid)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> carteiraService.apagar(uuid, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(carteiraRepository).findById(uuid);
            verify(carteiraRepository, never()).delete(any(Carteira.class));
        }

        @Test
        void apagar_carteira_sem_autorizacao() {
            String uuid = UUID.randomUUID().toString();
            Usuario usuario = new Usuario(1L, "jao", "012.212.345-12", "joaovitor@gmail.com", "12345", Role.CLIENTE);
            Carteira carteira = new Carteira(uuid, usuario, new BigDecimal("1000.00"), CarteiraStatus.ATIVA, "10.0");
            Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());

            when(carteiraRepository.findById(uuid)).thenReturn(Optional.of(carteira));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> carteiraService.apagar(uuid, auth));

            assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
            verify(carteiraRepository).findById(uuid);
            verify(carteiraRepository, never()).delete(any(Carteira.class));
        }

    }

}
