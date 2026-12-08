package com.alves.picpay.service;

import com.alves.picpay.domain.RefreshToken;
import com.alves.picpay.domain.Usuario;
import com.alves.picpay.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class RefreshTokenService {

    @Value("${jwt.expiration}")
    private long expiration;

    private final RefreshTokenRepository refreshTokenTokenRepositoryRepository;

    public RefreshTokenService(RefreshTokenRepository refreshTokenTokenRepositoryRepository) {
        this.refreshTokenTokenRepositoryRepository = refreshTokenTokenRepositoryRepository;
    }

    @Transactional
    public com.alves.picpay.domain.RefreshToken criar(Usuario usuario) {
        refreshTokenTokenRepositoryRepository.deleteByUsuario(usuario);

        RefreshToken rt = new RefreshToken();
        rt.setUsuario(usuario);
        rt.setToken(UUID.randomUUID().toString());
        rt.setExpiraEm(Instant.now().plus(expiration, ChronoUnit.MINUTES));
        return refreshTokenTokenRepositoryRepository.save(rt);
    }

    @Transactional
    public com.alves.picpay.domain.RefreshToken validarERotacionar(String refresh) {
        com.alves.picpay.domain.RefreshToken atual = refreshTokenTokenRepositoryRepository.findByToken(refresh)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (atual.getExpiraEm().isBefore(Instant.now())) {
            refreshTokenTokenRepositoryRepository.delete(atual);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        return criar(atual.getUsuario());
    }

    @Transactional
    public void apagarPorToken(String token) {
        refreshTokenTokenRepositoryRepository.findByToken(token).ifPresent(refreshTokenTokenRepositoryRepository::delete);
    }

}
