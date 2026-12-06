package com.alves.picpay.service;

import com.alves.picpay.domain.Usuario;
import com.alves.picpay.domain.enums.Role;
import com.alves.picpay.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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

}
