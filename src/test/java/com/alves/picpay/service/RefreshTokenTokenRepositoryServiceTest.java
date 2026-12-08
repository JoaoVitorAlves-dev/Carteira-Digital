package com.alves.picpay.service;

import com.alves.picpay.domain.RefreshToken;
import com.alves.picpay.domain.Usuario;
import com.alves.picpay.domain.enums.Role;
import com.alves.picpay.repository.RefreshTokenRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RefreshTokenTokenRepositoryServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @InjectMocks
    private RefreshTokenService refreshTokenService;

    @Test
    void criar() {
        Usuario usuario = new Usuario(1L, "Thiago Murilo Moreira", "337.898.019-25", "thiago.murilo.moreira@manjubinhafilmes.com.br", "Ikn8MNwada", Role.CLIENTE);
        refreshTokenService.criar(usuario);
        verify(refreshTokenRepository).deleteByUsuario(usuario);
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    void validarERotacionar() {
        String refresh = "AIqesdyxLbuPJfRrlziKeNOkatTyQuTPgNCxlILVJiquQlsgIwlRnOtAiFteOYYY";
        Usuario usuario = new Usuario(1L, "Thiago Murilo Moreira", "337.898.019-25", "thiago.murilo.moreira@manjubinhafilmes.com.br", "Ikn8MNwada", Role.CLIENTE);
        String id = UUID.randomUUID().toString();

        RefreshToken atual = new RefreshToken(id, refresh, usuario, Instant.now().plus(10, ChronoUnit.HOURS));

        when(refreshTokenRepository.findByToken(refresh)).thenReturn(Optional.of(atual));

        refreshTokenService.validarERotacionar(refresh);

        verify(refreshTokenRepository).findByToken(refresh);
        verify(refreshTokenRepository, never()).delete(atual);
        verify(refreshTokenRepository).deleteByUsuario(usuario);
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    void validarERotacionar_token_nao_encontrado() {
        String token = "TEuzf0J0NGpaI2TaymwUj020NklJRhjNYgO40tDc69seOmzhJrrxfSBWIA0_3HuG";

        when(refreshTokenRepository.findByToken(token)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> refreshTokenService.validarERotacionar(token));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(refreshTokenRepository).findByToken(token);
        verify(refreshTokenRepository, never()).delete(any(RefreshToken.class));
        verify(refreshTokenRepository, never()).deleteByUsuario(any(Usuario.class));
        verify(refreshTokenRepository, never()).save(any(RefreshToken.class));
    }

    @Test
    void validarERotacionar_refresh_token_expirado() {
        String token = "GCpdGIT7F9_auNa45c5FOh-Fl9Z4RVpiIq97r8tHpLaXD7kjKiJ6sLYAsdojQxAr";
        String id = UUID.randomUUID().toString();
        Usuario usuario = new Usuario(1L, "Agatha Sabrina Rodrigues", "618.474.279-52", "agatha_sabrina_rodrigues@megapremiumvip.com", "5k8qL55kNw", Role.CLIENTE);

        RefreshToken atual = new RefreshToken(id, token, usuario, Instant.now().minus(1, ChronoUnit.HOURS));

        when(refreshTokenRepository.findByToken(token)).thenReturn(Optional.of(atual));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> refreshTokenService.validarERotacionar(token));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        verify(refreshTokenRepository).findByToken(token);
        verify(refreshTokenRepository).delete(atual);
        verify(refreshTokenRepository, never()).deleteByUsuario(any(Usuario.class));
        verify(refreshTokenRepository, never()).save(any(RefreshToken.class));
    }

    @Test
    void apagarPorToken() {
        String token = "lvgE67WEW-mJna-vfwEsFhtcVJMp3HpvXEW227VzBQRL-_3279CWG4hKiLIJSvty";
        String id = UUID.randomUUID().toString();
        Usuario usuario = new Usuario(1L, "Raquel Rebeca Maitê Santos", "115.091.709-10", "raquelrebecasantos@sinelcom.com.br", "fINccxFIrf", Role.CLIENTE);

        RefreshToken atual = new RefreshToken(id, token, usuario, Instant.now().plus(10, ChronoUnit.HOURS));

        when(refreshTokenRepository.findByToken(token)).thenReturn(Optional.of(atual));

        refreshTokenService.apagarPorToken(token);

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);

        verify(refreshTokenRepository).delete(captor.capture());

        RefreshToken value = captor.getValue();

        assertEquals(atual, value);

        verify(refreshTokenRepository).findByToken(token);
        verify(refreshTokenRepository).delete(atual);
    }

}
