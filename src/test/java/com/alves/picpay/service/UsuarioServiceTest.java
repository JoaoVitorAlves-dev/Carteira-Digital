package com.alves.picpay.service;

import com.alves.picpay.config.TokenService;
import com.alves.picpay.domain.RefreshToken;
import com.alves.picpay.domain.Usuario;
import com.alves.picpay.domain.enums.Role;
import com.alves.picpay.dto.request.LoginRequest;
import com.alves.picpay.dto.request.RefreshTokenRequest;
import com.alves.picpay.dto.request.RegisterRequest;
import com.alves.picpay.dto.response.UsuarioResponse;
import com.alves.picpay.repository.RefreshTokenRepository;
import com.alves.picpay.repository.UsuarioRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private UsuarioService usuarioService;

    @Nested
    class listar {

        @Test
        void listar() {

            Pageable pageable = PageRequest.of(0, 2, Sort.by("nome"));

            UsuarioResponse u1 = new UsuarioResponse(1L, "Noah Leonardo Otávio Araújo", "566.886.975-05", "noah_敌湯牡潤_araujo@boldcron.com.br", Role.CLIENTE);
            UsuarioResponse u2 = new UsuarioResponse(2L, "Louise Lúcia da Cunha", "292.463.364-88", "louise_dacunha@tuds.com.br", Role.CLIENTE);
            UsuarioResponse u3 = new UsuarioResponse(3L, "Alana Beatriz Oliveira", "042.849.190-16", "alana_beatriz_oliveira@cbsaperfeicoamento.com.br", Role.CLIENTE);

            Page<UsuarioResponse> pages = new PageImpl<>(List.of(u1, u2, u3), pageable, 3);

            when(usuarioRepository.findAllBy(pageable)).thenReturn(pages);

            Page<UsuarioResponse> all = usuarioService.findAll(pageable);

            assertEquals(2, all.getSize());
            assertEquals(2, all.getTotalPages());
            assertEquals(0, all.getNumber());
            assertEquals(3, all.getTotalElements());
        }
    }

    @Nested
    class refresh {

        @Test
        void refresh() {
            String accessTokenId = UUID.randomUUID().toString();
            String refreshTokenId = UUID.randomUUID().toString();
            RefreshTokenRequest req = new RefreshTokenRequest(accessTokenId);

            String id = UUID.randomUUID().toString();
            Usuario usuario = new Usuario(1L, "Bento Victor da Cunha", "816.172.860-79", "bento_dacunha@edepbr.com.br", "k6LUw9jHBg", Role.CLIENTE);

            RefreshToken refreshToken = new RefreshToken(id, refreshTokenId, usuario, Instant.now().plus(5, ChronoUnit.HOURS));

            String token = UUID.randomUUID().toString();

            when(refreshTokenService.validarERotacionar(req.accessToken())).thenReturn(refreshToken);
            when(tokenService.gerarToken(refreshToken.getUsuario().getEmail())).thenReturn(token);

            usuarioService.refresh(req);

            verify(refreshTokenService).validarERotacionar(req.accessToken());
            verify(tokenService).gerarToken(refreshToken.getUsuario().getEmail());
        }
    }

    @Nested
    class register {

        @Test
        void registrar() {
            RegisterRequest req = new RegisterRequest("Milena Sandra Sophia Jesus", "828.981.625-15", "milena_jesus@baltico.com.br", "nrxYOzwpo5");

            when(usuarioRepository.existsByEmail(req.email())).thenReturn(false);
            when(encoder.encode(req.password())).thenReturn(UUID.randomUUID().toString());

            usuarioService.register(req);

            verify(usuarioRepository).existsByEmail(req.username());
            verify(encoder).encode(req.password());
            verify(usuarioRepository).save(any(Usuario.class));
        }

        @Test
        void registrar_username_existente() {
            RegisterRequest req = new RegisterRequest("Levi Márcio César Santos", "144.051.600-66", "levi.marcio.santos@tasaut.com.br", "ehOdbFXWdK");

            when(usuarioRepository.existsByEmail(req.email())).thenReturn(true);

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> usuarioService.register(req));

            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            verify(usuarioRepository).existsByEmail(req.email());
            verify(encoder, never()).encode(req.password());
            verify(usuarioRepository, never()).save(any(Usuario.class));
        }
    }

    @Nested
    class login {

        @Test
        void logar() {
            LoginRequest req = new LoginRequest("kevin-gomes73@igui.com.br", "dexYs0Zob5");

            String token = UUID.randomUUID().toString();

            Usuario usuario = new Usuario(1L, "Kevin Martin Gomes", "023.214.784-11", "kevin-gomes73@igui.com.br", "dexYs0Zob5", Role.CLIENTE);

            Authentication auth = new UsernamePasswordAuthenticationToken(usuario, null, List.of());

            when(authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.email(), req.password()))).thenReturn(auth);
            when(usuarioRepository.findByEmail(req.email())).thenReturn(Optional.of(usuario));
            when(tokenService.gerarToken(usuario.getEmail())).thenReturn(token);

            usuarioService.login(req);

            verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
            verify(usuarioRepository).findByEmail(req.email());
            verify(tokenService).gerarToken(usuario.getEmail());
        }

        @Test
        void logar_erro_usuario_nao_encontrado() {
            LoginRequest req = new LoginRequest("sandra-barbosa99@triunfante.com.br", "kgRMNQERIK");

            Usuario usuario = new Usuario(1L, "Sandra Sabrina Barbosa", "165.621.535-73", "sandra-barbosa99@triunfante.com.brr", "kgRMNQERIK", Role.CLIENTE);

            Authentication auth = new UsernamePasswordAuthenticationToken(usuario, null, List.of());

            when(authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.email(), req.password()))).thenReturn(auth);
            when(usuarioRepository.findByEmail(req.email())).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> usuarioService.login(req));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
            verify(usuarioRepository).findByEmail(req.email());
            verify(tokenService, never()).gerarToken(usuario.getEmail());
        }
    }

    @Nested
    class apagar {

        @Test
        void apagar() {
            String token = UUID.randomUUID().toString();
            RefreshTokenRequest req = new RefreshTokenRequest(token);

            refreshTokenService.apagarPorToken(req.accessToken());
        }

    }

}
