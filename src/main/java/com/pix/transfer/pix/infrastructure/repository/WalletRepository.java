package com.pix.transfer.pix.infrastructure.repository;


import com.pix.transfer.pix.domain.entity.Wallet;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface WalletRepository extends MongoRepository<Wallet, String> {
    Optional<Wallet> findByOwnerName(String ownerName);
}