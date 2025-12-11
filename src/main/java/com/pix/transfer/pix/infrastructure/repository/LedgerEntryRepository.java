package com.pix.transfer.pix.infrastructure.repository;

import com.pix.transfer.pix.domain.entity.LedgerEntry;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface LedgerEntryRepository extends MongoRepository<LedgerEntry, String> {
    List<LedgerEntry> findByWalletIdOrderByCreatedAtDesc(String walletId);
    Optional<LedgerEntry> findByEndToEndId(String endToEndId);
}