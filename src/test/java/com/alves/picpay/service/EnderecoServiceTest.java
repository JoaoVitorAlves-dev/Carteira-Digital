package com.alves.picpay.service;

import com.alves.picpay.domain.Endereco;
import com.alves.picpay.domain.Usuario;
import com.alves.picpay.domain.enums.Role;
import com.alves.picpay.dto.request.EnderecoRequest;
import com.alves.picpay.dto.response.EnderecoResponse;
import com.alves.picpay.mapper.EnderecoMapper;
import com.alves.picpay.repository.EnderecoRepository;
import com.alves.picpay.repository.UsuarioRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EnderecoServiceTest {

    @Mock
    private EnderecoRepository enderecoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private EnderecoService enderecoService;

    @Nested
    class criar {

        @Test
        void criar() {
            String id = UUID.randomUUID().toString();
            Usuario usuario = new Usuario(1L, "joao", "021.312.212-32", "joao_vitor@gmail.com", "23431", Role.CLIENTE);
            EnderecoRequest req = new EnderecoRequest(1L, "getulio", "joinvile", "sc", "893234-12");
            Authentication auth = new UsernamePasswordAuthenticationToken("joao_vitor@gmail.com", null, List.of());
            Endereco endereco = new Endereco(id, usuario, "getulio", "joinvile", "sc", "893234-12");
            EnderecoResponse resposta = new EnderecoResponse(id, usuario, req.rua(), req.rua(), req.cidade(), req.cep());

            when(usuarioRepository.findById(req.usuarioId())).thenReturn(Optional.of(usuario));
            when(enderecoRepository.save(endereco)).thenReturn(endereco);

            try (MockedStatic<EnderecoMapper> mocked = mockStatic(EnderecoMapper.class)) {
                mocked.when(() -> EnderecoMapper.toEntity(req, usuario)).thenReturn(endereco);
                mocked.when(() -> EnderecoMapper.toDTO(endereco)).thenReturn(resposta);

                EnderecoResponse response = enderecoService.criar(req, auth);

                assertEquals(resposta, response);
                mocked.verify(() -> EnderecoMapper.toEntity(req, usuario));
                mocked.verify(() -> EnderecoMapper.toDTO(endereco));
                verify(usuarioRepository).findById(req.usuarioId());
                verify(enderecoRepository).save(endereco);
            }
        }

        @Test
        void criar_usuario_nao_encontrado() {
            EnderecoRequest req = new EnderecoRequest(99L, "getulio", "joinvile", "sc", "893234-12");
            Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());

            when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> enderecoService.criar(req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(usuarioRepository).findById(99L);
            verify(enderecoRepository, never()).save(any(Endereco.class));
        }

        @Test
        void criar_usuario_nao_autenticado() {
            EnderecoRequest req = new EnderecoRequest(1L, "getulio", "joinvile", "sc", "893234-12");
            Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
            Usuario usuario = new Usuario(1L, "joao", "012.331.565-76", "joao_vitor@gmail.com", "12345", Role.CLIENTE);

            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> enderecoService.criar(req, auth));

            assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
            verify(usuarioRepository).findById(1L);
            verify(enderecoRepository, never()).save(any(Endereco.class));
        }
    }

    @Nested
    class atualizar {

        @Test
        void atualizar() {
            String id = UUID.randomUUID().toString();
            Usuario usuario = new Usuario(1L, "joao", "012.331.565-76", "joao_vitor@gmail.com", "12345", Role.CLIENTE);
            EnderecoRequest req = new EnderecoRequest(1L, "getulio", "joinvile", "sc", "893234-12");
            Authentication auth = new UsernamePasswordAuthenticationToken("joao_vitor@gmail.com",null, List.of());
            Endereco endereco = new Endereco(id, usuario, req.rua(), req.cidade(), req.estado(), req.cep());
            EnderecoResponse resposta = new EnderecoResponse(id, usuario, req.rua(), req.cidade(), req.estado(), req.cep());

            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
            when(enderecoRepository.findByIdAndUsuarioId(id, 1L)).thenReturn(Optional.of(endereco));
            when(enderecoRepository.save(endereco)).thenReturn(endereco);

            try (MockedStatic<EnderecoMapper> mocked = mockStatic(EnderecoMapper.class)) {
                mocked.when(() -> EnderecoMapper.toDTO(endereco)).thenReturn(resposta);

                EnderecoResponse atualizar = enderecoService.atualizar(id, req, auth);

                assertEquals(resposta, atualizar);
                mocked.verify(() -> EnderecoMapper.toDTO(endereco));
                verify(usuarioRepository).findById(1L);
                verify(enderecoRepository).findByIdAndUsuarioId(id, 1L);
                verify(enderecoRepository).save(endereco);
            }
        }

        @Test
        void usuario_nao_encontrado() {
            String id = UUID.randomUUID().toString();
            EnderecoRequest req = new EnderecoRequest(99L, "getulio", "joinvile", "sc", "893234-12");
            Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());

            when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> enderecoService.atualizar(id, req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(usuarioRepository).findById(99L);
            verify(enderecoRepository, never()).save(any(Endereco.class));
        }

        @Test
        void usuario_nao_autenticado() {
            String id = UUID.randomUUID().toString();
            Usuario usuario = new Usuario(1L, "joao", "012.331.565-76", "joao_vitor@gmail.com", "12345", Role.CLIENTE);
            EnderecoRequest req = new EnderecoRequest(1L, "getulio", "joinvile", "sc", "893234-12");
            Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com",null, List.of());

            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> enderecoService.atualizar(id, req, auth));

            assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
            verify(usuarioRepository).findById(1L);
            verify(enderecoRepository, never()).findByIdAndUsuarioId(id, 1L);
            verify(enderecoRepository, never()).save(any(Endereco.class));
        }

        @Test
        void enderecoId_and_usuarioId_nao_encontrado() {
            String id = UUID.randomUUID().toString();
            EnderecoRequest req = new EnderecoRequest(1L, "getulio", "joinvile", "sc", "893234-12");
            Usuario usuario = new Usuario(1L, "joao", "012.331.565-76", "joao_vitor@gmail.com", "12345", Role.CLIENTE);
            Authentication auth = new UsernamePasswordAuthenticationToken("joao_vitor@gmail.com",null, List.of());

            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
            when(enderecoRepository.findByIdAndUsuarioId(id, 1L)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> enderecoService.atualizar(id, req, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(usuarioRepository).findById(1L);
            verify(enderecoRepository).findByIdAndUsuarioId(id, 1L);
            verify(enderecoRepository, never()).save(any(Endereco.class));
        }
    }

}
