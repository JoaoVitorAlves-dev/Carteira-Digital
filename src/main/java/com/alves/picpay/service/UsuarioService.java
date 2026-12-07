package com.alves.picpay.service;

import com.alves.picpay.config.TokenService;
import com.alves.picpay.domain.RefreshToken;
import com.alves.picpay.domain.Usuario;
import com.alves.picpay.domain.enums.Role;
import com.alves.picpay.dto.request.LoginRequest;
import com.alves.picpay.dto.request.RefreshTokenRequest;
import com.alves.picpay.dto.request.RegisterRequest;
import com.alves.picpay.dto.request.TokenResponse;
import com.alves.picpay.dto.response.RefreshTokenResponse;
import com.alves.picpay.dto.response.UsuarioResponse;
import com.alves.picpay.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final TokenService tokenService;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public UsuarioService(UsuarioRepository usuarioRepository, TokenService tokenService, RefreshTokenService refreshTokenService, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager) {
        this.usuarioRepository = usuarioRepository;
        this.tokenService = tokenService;
        this.refreshTokenService = refreshTokenService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    public Page<UsuarioResponse> findAll(Pageable pageable) {
        return usuarioRepository.findAllBy(pageable);
    }

    public RefreshTokenResponse refresh(RefreshTokenRequest req) {
        RefreshToken refreshToken = refreshTokenService.validarERotacionar(req.accessToken());

        String token = tokenService.gerarToken(refreshToken.getUsuario().getEmail());

        return new RefreshTokenResponse(token, refreshToken.getToken());
    }

    public void register(RegisterRequest req) {
        if (usuarioRepository.existsByEmail(req.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        Usuario usuario = new Usuario();
        usuario.setNome(req.username());
        usuario.setPassword(passwordEncoder.encode(req.password()));
        usuario.setCpf(req.cpf());
        usuario.setEmail(req.email());
        usuario.setRole(Role.CLIENTE);

        usuarioRepository.save(usuario);
    }

    public TokenResponse login(LoginRequest req) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.email(), req.password()));

        Usuario usuario = usuarioRepository.findByEmail(req.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        String token = tokenService.gerarToken(usuario.getEmail());

        return new TokenResponse(token);
    }

    public void apagarPorToken(RefreshTokenRequest req) {
        refreshTokenService.apagarPorToken(req.accessToken());
    }

}
