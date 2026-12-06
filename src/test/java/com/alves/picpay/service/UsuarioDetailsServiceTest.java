package com.alves.picpay.service;

import com.alves.picpay.domain.Usuario;
import com.alves.picpay.domain.enums.Role;
import com.alves.picpay.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class UsuarioDetailsServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioDetailsService usuarioDetailsService;

    @Test
    void loadByUsername() {
        String email = "pedro.murilo.galvao@padrejuliano.com";
        Usuario usuario = new Usuario(1L, "Pedro Murilo Galvão", "975.270.672-09", "pedro.murilo.galvao@padrejuliano.com", "NhbTtqfFI2", Role.CLIENTE);

        when(usuarioRepository.findByEmail(email)).thenReturn(Optional.of(usuario));

        usuarioDetailsService.loadUserByUsername(email);

        verify(usuarioRepository).findByEmail(email);
    }

    @Test
    void loadByUsername_nao_encontrado() {
        String email = "pedro.murilo.galvao@padrejuliano.com";
        when(usuarioRepository.findByEmail(email)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> usuarioDetailsService.loadUserByUsername(email));

        verify(usuarioRepository).findByEmail(email);
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

}
