package com.alves.picpay.service;

import com.alves.picpay.domain.Usuario;
import com.alves.picpay.domain.enums.Role;
import com.alves.picpay.dto.response.UsuarioResponse;
import com.alves.picpay.repository.UsuarioRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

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



}
