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
import org.springframework.data.domain.*;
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
    class listar {

        @Test
        void listar() {
            Pageable pageable = PageRequest.of(0, 2, Sort.by("id"));

            Usuario u1 = new Usuario(1L, "joao_vitor", "021.232.656-31", "joao_vitor_alves@gmail.com", "12345", Role.CLIENTE);
            Usuario u2 = new Usuario(2L, "joao_alves", "131.342.252-56", "joao_vitor_jesus@gmail.com", "54321", Role.CLIENTE);
            Usuario u3 = new Usuario(3L, "joao_jesus", "311.462.513-78", "joao@gmail.com", "34521", Role.CLIENTE);

            Endereco e1 = new Endereco(UUID.randomUUID().toString(), u1, "getulio", "joinvile", "sc", "893234-12");
            Endereco e2 = new Endereco(UUID.randomUUID().toString(), u2, "alpine", "balneario", "sc", "218374-74");
            Endereco e3 = new Endereco(UUID.randomUUID().toString(), u3, "lhama", "florianopolis", "sc", "5434823-62");

            Page<Endereco> page = new PageImpl<>(List.of(e1, e2, e3), pageable, 3);

            when(enderecoRepository.findAll(pageable)).thenReturn(page);

            Page<EnderecoResponse> resultado = enderecoService.listar(pageable);

            assertEquals(EnderecoMapper.toDTO(e1), resultado.getContent().get(0));
            assertEquals(EnderecoMapper.toDTO(e2), resultado.getContent().get(1));
            assertEquals(EnderecoMapper.toDTO(e3), resultado.getContent().get(2));

            assertEquals(3, resultado.getTotalElements());
            assertEquals(2, resultado.getSize());
            assertEquals(0, resultado.getNumber());
            assertEquals(2, resultado.getTotalPages());

            verify(enderecoRepository).findAll(pageable);
        }

    }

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

    @Nested
    class apagar {

        @Test
        void apagarEndereco() {
            String id = UUID.randomUUID().toString();
            Usuario usuario = new Usuario(1L, "joao", "021.431-212-21", "joao@gmail.com", "2121", Role.CLIENTE);
            Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
            Endereco endereco = new Endereco(id, usuario, "getulio", "joinvile", "sc", "892132-21");

            when(enderecoRepository.findById(id)).thenReturn(Optional.of(endereco));

            enderecoService.apagarEndereco(id, auth);

            verify(enderecoRepository).findById(id);
            verify(enderecoRepository).delete(endereco);
        }

        @Test
        void endereco_nao_encontrado() {
            String id = UUID.randomUUID().toString();
            Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
            when(enderecoRepository.findById(id)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> enderecoService.apagarEndereco(id, auth));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(enderecoRepository).findById(id);
            verify(enderecoRepository, never()).delete(any(Endereco.class));
        }

        @Test
        void endereco_usuario_nao_autenticado() {
            String id = UUID.randomUUID().toString();
            Authentication auth = new UsernamePasswordAuthenticationToken("joao@gmail.com", null, List.of());
            Usuario usuario = new Usuario(1L, "joao", "213.423.545-32", "joaovitor@gmail.com","" , Role.CLIENTE);
            Endereco endereco = new Endereco(id, usuario, "trilha", "machado", "sc", "192929-23");
            when(enderecoRepository.findById(id)).thenReturn(Optional.of(endereco));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> enderecoService.apagarEndereco(id, auth));

            assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
            verify(enderecoRepository).findById(id);
            verify(enderecoRepository, never()).delete(endereco);
        }


    }

}
