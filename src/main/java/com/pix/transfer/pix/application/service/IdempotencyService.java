package com.pix.transfer.pix.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pix.transfer.pix.domain.entity.IdempotencyRecord;
import com.pix.transfer.pix.infrastructure.repository.IdempotencyRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final IdempotencyRecordRepository idempotencyRepository;
    private final ObjectMapper objectMapper;

    @SneakyThrows
    public <T> T executeIdempotent(String scope, String idempotencyKey, Supplier<T> operation) {
        // Verificar se já existe
        return idempotencyRepository.findByScopeAndIdempotencyKey(scope, idempotencyKey)
                .map(record -> {
                    try {
                        if (record.getResponsePayload() == null) return null;
                        if (record.getResponseClass() != null) {
                            Class<?> clazz = Class.forName(record.getResponseClass());
                            return (T) objectMapper.readValue(record.getResponsePayload(), clazz);
                        }
                        return (T) objectMapper.readValue(record.getResponsePayload(), Object.class);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                })
                .orElseGet(() -> {
                    // Executar operação
                    T result = operation.get();

                    // Salvar para idempotência
                    try {
                        IdempotencyRecord record = IdempotencyRecord.builder()
                                .scope(scope)
                                .idempotencyKey(idempotencyKey)
                                .responsePayload(result == null ? null : objectMapper.writeValueAsString(result))
                                .responseClass(result == null ? null : result.getClass().getName())
                                .build();
                        idempotencyRepository.save(record);
                    } catch (DuplicateKeyException e) {

                        return idempotencyRepository.findByScopeAndIdempotencyKey(scope, idempotencyKey)
                                .map(r -> {
                                    try {
                                        if (r.getResponsePayload() == null) return null;
                                        if (r.getResponseClass() != null) {
                                            Class<?> clazz = Class.forName(r.getResponseClass());
                                            return (T) objectMapper.readValue(r.getResponsePayload(), clazz);
                                        }
                                        return (T) objectMapper.readValue(r.getResponsePayload(), Object.class);
                                    } catch (Exception ex) {
                                        throw new RuntimeException(ex);
                                    }
                                })
                                .orElse(result);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }

                    return result;
                });
    }
}