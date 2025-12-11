package com.pix.transfer.pix.infrastructure.repository;

import com.pix.transfer.pix.domain.entity.Transfer;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface TransferRepository extends MongoRepository<Transfer, String> {
    Optional<Transfer> findByEndToEndId(String endToEndId);
    Optional<Transfer> findByIdempotencyKey(String idempotencyKey);
    List<Transfer> findByFromWalletIdOrToWalletIdOrderByCreatedAtDesc(String fromWalletId, String toWalletId);
}