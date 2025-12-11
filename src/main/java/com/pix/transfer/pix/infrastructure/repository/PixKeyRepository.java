package com.pix.transfer.pix.infrastructure.repository;

import com.pix.transfer.pix.domain.entity.PixKey;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface PixKeyRepository extends MongoRepository<PixKey, String> {
    Optional<PixKey> findByKeyValue(String keyValue);
    List<PixKey> findByWalletId(String walletId);
}