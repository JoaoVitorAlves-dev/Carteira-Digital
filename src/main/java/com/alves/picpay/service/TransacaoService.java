package com.alves.picpay.service;

import com.alves.picpay.domain.Carteira;
import com.alves.picpay.domain.Transacao;
import com.alves.picpay.domain.enums.CarteiraStatus;
import com.alves.picpay.domain.enums.TransacaoStatus;
import com.alves.picpay.dto.request.TransacaoRequest;
import com.alves.picpay.dto.response.TransacaoResponse;
import com.alves.picpay.mapper.CarteiraMapper;
import com.alves.picpay.mapper.TransacaoMapper;
import com.alves.picpay.repository.CarteiraRepository;
import com.alves.picpay.repository.TransacaoRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TransacaoService {

    private final TransacaoRepository transacaoRepository;
    private final CarteiraRepository carteiraRepository;

    public TransacaoService(TransacaoRepository transacaoRepository, CarteiraRepository carteiraRepository) {
        this.transacaoRepository = transacaoRepository;
        this.carteiraRepository = carteiraRepository;
    }

    public Page<TransacaoResponse> list(Pageable pageable) {
        return transacaoRepository.findAll(pageable).map(TransacaoMapper::toDTO);
    }

    @Transactional
    public TransacaoResponse create(TransacaoRequest req, Authentication auth) {
        Carteira carteiraDestino = carteiraRepository.findById(req.carteiraDestinoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Carteira destino não encontrada."));

        Carteira carteiraOrigem = carteiraRepository.findById(req.carteiraOrigemId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Carteira origem não encontrada."));

        if (!carteiraDestino.getUsuario().getEmail().equals(auth.getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Sem permissões suficientes.");
        }

        if (carteiraDestino.getStatus() != CarteiraStatus.ATIVA || carteiraOrigem.getStatus() != CarteiraStatus.ATIVA) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Carteira destino ou carteira origem desativadas.");
        }

        Transacao entity = TransacaoMapper.toEntity(req, carteiraDestino, carteiraOrigem);
        entity.setStatus(TransacaoStatus.PENDENTE);
        return TransacaoMapper.toDTO(transacaoRepository.save(entity));
    }

    @Transactional
    public TransacaoResponse update(String id, TransacaoRequest req, Authentication auth) {
        Transacao transacao = transacaoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transação não encontrada."));

        Carteira destinoNovo = carteiraRepository.findById(req.carteiraDestinoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (destinoNovo.getStatus() != CarteiraStatus.ATIVA) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Carteira destino inativa.");
        }

        if (!transacao.getOrigem().getUsuario().getEmail().equals(auth.getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Sem permissões suficientes.");
        }

        Carteira carteira = carteiraRepository.findById(req.carteiraOrigemId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Carteira não encontrada."));

        if (!transacao.getOrigem().equals(carteira)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Não pode alterar conta origem.");
        }

        if (transacao.getStatus() != TransacaoStatus.PENDENTE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Transação não pode ser alterada.");
        }

        transacao.setStatus(req.status());
        transacao.setChaveDestino(req.chaveDestino());
        transacao.setDestino(destinoNovo);
        transacao.setIdempotencyKey(req.idempotencyKey());
        transacao.setTipo(req.tipoTransacao());

        return TransacaoMapper.toDTO(transacaoRepository.save(transacao));
    }

    @Transactional
    public void delete(String id, Authentication auth) {
        Carteira origem = carteiraRepository.findByUsuarioEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        Transacao transacao = transacaoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (!transacao.getOrigem().equals(origem)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        transacaoRepository.delete(transacao);
    }

}
