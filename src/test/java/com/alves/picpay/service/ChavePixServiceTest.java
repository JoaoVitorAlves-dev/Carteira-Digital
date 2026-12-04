package com.alves.picpay.service;

import com.alves.picpay.domain.Carteira;
import com.alves.picpay.domain.ChavePix;
import com.alves.picpay.domain.Usuario;
import com.alves.picpay.domain.enums.CarteiraStatus;
import com.alves.picpay.domain.enums.Role;
import com.alves.picpay.dto.request.ChavePixRequest;
import com.alves.picpay.dto.response.ChavePixResponse;
import com.alves.picpay.mapper.ChavePixMapper;
import com.alves.picpay.repository.CarteiraRepository;
import com.alves.picpay.repository.ChavePixRepository;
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
public class ChavePixServiceTest {

    @Mock
    private ChavePixRepository chavePixRepository;

    @Mock
    private CarteiraRepository carteiraRepository;

    @InjectMocks
    private ChavePixService chavePixService;

    @Nested
    class listarChavePix {

        @Test
        void listarChavePixAll() {
            Pageable pageable = PageRequest.of(0, 2, Sort.by("id"));

            ChavePix c1 = new ChavePix(UUID.randomUUID().toString(), null, "destino", new BigDecimal("9120.00"), true);
            ChavePix c2 = new ChavePix(UUID.randomUUID().toString(), null, "qrcode", new BigDecimal("4430.00"), true);
            ChavePix c3 = new ChavePix(UUID.randomUUID().toString(), null, "compra", new BigDecimal("210.00"), true);

            Page<ChavePix> pageEntidades = new PageImpl<>(List.of(c1, c2, c3), pageable, 3);

            when(chavePixRepository.findAll(pageable)).thenReturn(pageEntidades);

            Page<ChavePixResponse> result = chavePixService.list(pageable);

            assertEquals(ChavePixMapper.toDTO(c1), result.getContent().get(0));
            assertEquals(ChavePixMapper.toDTO(c2), result.getContent().get(1));
            assertEquals(ChavePixMapper.toDTO(c3), result.getContent().get(2));

            assertEquals(3, result.getTotalElements());
            assertEquals(2, result.getTotalPages());
            assertEquals(0, result.getNumber());
            assertEquals(2, result.getSize());

            verify(chavePixRepository).findAll(pageable);
        }

    }

    @Nested
    class criarChavePix {

        @Test
        void criarChavePix() {
            String uuid = UUID.randomUUID().toString();
            ChavePixRequest req = new ChavePixRequest(uuid, "copia", new BigDecimal("100.00"), true);
            Authentication auth = new UsernamePasswordAuthenticationToken("joaovitor@gmail.com", null, List.of());
            Usuario usuario = new Usuario(1L, "joao", "021.542.121-21", "joaovitor@gmail.com", "2134", Role.CLIENTE);
            Carteira carteira = new Carteira(uuid, usuario, new BigDecimal("1000.00"), CarteiraStatus.ATIVA, "10");
            ChavePix chavePix = new ChavePix(uuid, carteira, "copia", new BigDecimal("100.00"), true);
            ChavePixResponse resposta = new ChavePixResponse(uuid, carteira, "copia", new BigDecimal("100.00"), true);

            when(carteiraRepository.findById(req.carteiraId())).thenReturn(Optional.of(carteira));
            when(chavePixRepository.save(any(ChavePix.class))).thenReturn(chavePix);

            try (MockedStatic<ChavePixMapper> mocked = mockStatic(ChavePixMapper.class)) {
                mocked.when(() -> ChavePixMapper.toEntity(req, carteira)).thenReturn(chavePix);
                mocked.when(() -> ChavePixMapper.toDTO(chavePix)).thenReturn(resposta);

                ChavePixResponse response = chavePixService.create(req, auth);

                assertEquals(resposta, response);
                mocked.verify(() -> ChavePixMapper.toEntity(req, carteira));
                mocked.verify(() -> ChavePixMapper.toDTO(chavePix));
                verify(carteiraRepository).findById(req.carteiraId());
                verify(chavePixRepository).save(any(ChavePix.class));
            }
        }

        @Test
        void criarChavePix_carteira_nao_encontrada() {
            String uuid = UUID.randomUUID().toString();
            Authentication auth = new UsernamePasswordAuthenticationToken("ytmarcos43@gmail.com", null, List.of());
            ChavePixRequest req = new ChavePixRequest(uuid, "qrcode", new BigDecimal("500.00"), true);

            when(carteiraRepository.findById(uuid)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.create(req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(carteiraRepository).findById(uuid);
            verify(chavePixRepository, never()).save(any(ChavePix.class));
        }

        @Test
        void criarChavePix_nao_autorizado() {
            Authentication auth = new UsernamePasswordAuthenticationToken("sabeno_nada@gmail.com", null, List.of());
            String uuid = UUID.randomUUID().toString();
            Usuario usuario = new Usuario(1L, "nana", "012.213.344-02", "sabeno@gmail.com", "1234", Role.CLIENTE);
            ChavePixRequest req = new ChavePixRequest(uuid, "origem", new BigDecimal("140.00"), true);
            Carteira carteira = new Carteira(uuid, usuario, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.0");

            when(carteiraRepository.findById(uuid)).thenReturn(Optional.of(carteira));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.create(req, auth));

            assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
            verify(carteiraRepository).findById(uuid);
            verify(chavePixRepository, never()).save(any(ChavePix.class));
        }

        @Test
        void criarChavePix_req_desativo() {
            String uuid = UUID.randomUUID().toString();
            ChavePixRequest req = new ChavePixRequest(uuid, "destino", new BigDecimal("150.00"), false);
            Authentication auth = new UsernamePasswordAuthenticationToken("joaovitor@gmail.com", null, List.of());
            Usuario usuario = new Usuario(1L, "João", "121.431.212-93", "joaovitor@gmail.com", "1234", Role.CLIENTE);
            Carteira carteira = new Carteira(uuid, usuario, new BigDecimal("150.00"), CarteiraStatus.ATIVA, "1.0");

            when(carteiraRepository.findById(uuid)).thenReturn(Optional.of(carteira));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.create(req, auth));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
            verify(carteiraRepository).findById(uuid);
            verify(chavePixRepository, never()).save(any(ChavePix.class));
        }

        @Nested
        class update {

            @Test
            void update() {
                String id = UUID.randomUUID().toString();
                String uuidCorpo = UUID.randomUUID().toString();
                Usuario usuarioCorpo = new Usuario(1L, "joao", "012.312.212-32", "joao@gmail.com", "12345", Role.CLIENTE);
                ChavePixRequest corpo = new ChavePixRequest(uuidCorpo, "destino", new BigDecimal("1000.00"), true);
                Carteira carteiraCorpo = new Carteira(uuidCorpo, usuarioCorpo, new BigDecimal("1302.00"), CarteiraStatus.ATIVA, "1.0");
                Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());

                ChavePix chavePix = new ChavePix(id, carteiraCorpo, "destino", new BigDecimal("200.00"), true);

                when(carteiraRepository.findById(corpo.carteiraId())).thenReturn(Optional.of(carteiraCorpo));
                when(chavePixRepository.findByIdAndCarteiraId(id, carteiraCorpo.getId())).thenReturn(Optional.of(chavePix));
                when(chavePixRepository.save(chavePix)).thenReturn(chavePix);

                ChavePixResponse resposta = new ChavePixResponse(id, carteiraCorpo, "destino", new BigDecimal("200.00"), true);

                try (MockedStatic<ChavePixMapper> mocked = mockStatic(ChavePixMapper.class)) {
                    mocked.when(() -> ChavePixMapper.toDTO(chavePix)).thenReturn(resposta);

                    ChavePixResponse response = chavePixService.update(id, corpo, auth);

                    assertEquals(resposta, response);
                    mocked.verify(() -> ChavePixMapper.toDTO(chavePix));
                    verify(carteiraRepository).findById(corpo.carteiraId());
                    verify(chavePixRepository).findByIdAndCarteiraId(id, corpo.carteiraId());
                    verify(chavePixRepository).save(chavePix);
                }
            }

            @Test
            void update_carteira_nao_encontrada() {
                String id = UUID.randomUUID().toString();
                String uuid = UUID.randomUUID().toString();
                Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
                ChavePixRequest req = new ChavePixRequest(uuid, "destino", new BigDecimal("100.00"), true);

                when(carteiraRepository.findById(req.carteiraId())).thenReturn(Optional.empty());

                ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.update(id, req, auth));

                assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
                verify(carteiraRepository).findById(req.carteiraId());
                verify(chavePixRepository, never()).findByIdAndCarteiraId(id, req.carteiraId());
                verify(chavePixRepository, never()).save(any(ChavePix.class));
            }

            @Test
            void update_usuario_nao_autenticado() {
                String id = UUID.randomUUID().toString();
                String uuiddReq = UUID.randomUUID().toString();
                Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
                ChavePixRequest req = new ChavePixRequest(uuiddReq, "destino", new BigDecimal("100.00"), true);
                Usuario usuario = new Usuario(1L, "joao", "012.312.212-12", "ytmarcos@gmail.com", "1234", Role.CLIENTE);
                Carteira carteira = new Carteira(req.carteiraId(), usuario, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.0");

                when(carteiraRepository.findById(req.carteiraId())).thenReturn(Optional.of(carteira));

                ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.update(id, req, auth));

                assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
                verify(carteiraRepository).findById(req.carteiraId());
                verify(chavePixRepository, never()).findByIdAndCarteiraId(id, req.carteiraId());
                verify(chavePixRepository, never()).save(any(ChavePix.class));
            }

            @Test
            void update_req_ativa_false() {
                String id = UUID.randomUUID().toString();
                String uuid = UUID.randomUUID().toString();
                ChavePixRequest req = new ChavePixRequest(uuid, "destino", new BigDecimal("100.00"), false);
                Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());

                Usuario usuario = new Usuario(1L, "joao", "012.331.213-21", "joao@gmail.com", "1234", Role.CLIENTE);
                Carteira carteira = new Carteira(req.carteiraId(), usuario, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.0");

                when(carteiraRepository.findById(req.carteiraId())).thenReturn(Optional.of(carteira));

                ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.update(id, req, auth));

                assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
                verify(carteiraRepository).findById(req.carteiraId());
                verify(chavePixRepository, never()).findByIdAndCarteiraId(id, req.carteiraId());
                verify(chavePixRepository, never()).save(any(ChavePix.class));
            }

            @Test
            void update_chave_pixIdAndCarteiraId_notFound() {
                String id = UUID.randomUUID().toString();
                String uuid = UUID.randomUUID().toString();
                Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
                ChavePixRequest req = new ChavePixRequest(uuid, "destino", new BigDecimal("100.00"), true);

                Usuario usuario = new Usuario(1L, "joao", "012.212.345-21", "joao@gmail.com", "2244", Role.CLIENTE);
                Carteira carteira = new Carteira(req.carteiraId(), usuario, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.0");

                when(carteiraRepository.findById(req.carteiraId())).thenReturn(Optional.of(carteira));
                when(chavePixRepository.findByIdAndCarteiraId(id, req.carteiraId())).thenReturn(Optional.empty());

                ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.update(id, req, auth));

                assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
                verify(carteiraRepository).findById(req.carteiraId());
                verify(chavePixRepository).findByIdAndCarteiraId(id, req.carteiraId());
                verify(chavePixRepository, never()).save(any(ChavePix.class));
            }

        }

        @Nested
        class deletar {

            @Test
            void deletar() {
                String id = UUID.randomUUID().toString();
                Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
                Usuario usuario = new Usuario(1L, "joao", "012.212.312-21", "joao@gmail.com", "1212", Role.CLIENTE);
                Carteira carteira = new Carteira(id, usuario, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.0");
                ChavePix chavePix = new ChavePix(id, carteira, "destino", new BigDecimal("100.00"), true);

                when(chavePixRepository.findById(id)).thenReturn(Optional.of(chavePix));

                chavePixService.delete(id, auth);

                verify(chavePixRepository).delete(chavePix);
                verify(chavePixRepository).findById(id);
            }

            @Test
            void deletar_chavePix_id_notFound() {
                String id = UUID.randomUUID().toString();
                Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());

                when(chavePixRepository.findById(id)).thenReturn(Optional.empty());

                ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.delete(id, auth));

                assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
                verify(chavePixRepository).findById(id);
                verify(chavePixRepository, never()).delete(any(ChavePix.class));
            }

            @Test
            void deletar_sem_autenticacao() {
                String id = UUID.randomUUID().toString();
                Authentication auth = new UsernamePasswordAuthenticationToken("semautorizacao@gmail.com", null, List.of());
                Usuario usuario = new Usuario(1L, "joao", "012.212.312-21", "joao@gmail.com", "1212", Role.CLIENTE);
                Carteira carteira = new Carteira(id, usuario, new BigDecimal("100.00"), CarteiraStatus.ATIVA, "1.0");
                ChavePix chavePix = new ChavePix(id, carteira, "destino", new BigDecimal("100.00"), true);

                when(chavePixRepository.findById(id)).thenReturn(Optional.of(chavePix));

                ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chavePixService.delete(id, auth));

                assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
                verify(chavePixRepository).findById(id);
                verify(chavePixRepository, never()).delete(chavePix);
            }

        }

    }

}
