package com.pix.transfer.pix.application.service;

import com.pix.transfer.pix.domain.entity.LedgerEntry;
import com.pix.transfer.pix.domain.entity.PixKey;
import com.pix.transfer.pix.domain.entity.Wallet;
import com.pix.transfer.pix.domain.enuns.LedgerType;
import com.pix.transfer.pix.domain.enuns.PixKeyType;
import com.pix.transfer.pix.infrastructure.repository.LedgerEntryRepository;
import com.pix.transfer.pix.infrastructure.repository.PixKeyRepository;
import com.pix.transfer.pix.infrastructure.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;
    private final PixKeyRepository pixKeyRepository;
    private final LedgerEntryRepository ledgerRepository;

    @Transactional
    public Wallet createWallet(String ownerName) {
        Wallet w = Wallet.builder()
                .ownerName(ownerName)
                .build();
        return walletRepository.save(w);
    }

    @Transactional
    public PixKey registerPixKey(String walletId, PixKeyType type, String keyValue) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet não encontrada"));

        // verificar unicidade manualmente para melhor mensagem
        pixKeyRepository.findByKeyValue(keyValue).ifPresent(k -> {
            throw new IllegalArgumentException("Chave Pix já registrada");
        });

        PixKey key = PixKey.builder()
                .walletId(walletId)
                .type(type)
                .keyValue(keyValue)
                .build();
        return pixKeyRepository.save(key);
    }

    @Transactional
    public void deposit(String walletId, BigDecimal amount, String endToEndId) {
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("Valor inválido");
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet não encontrada"));
        LedgerEntry entry = LedgerEntry.builder()
                .walletId(walletId)
                .type(LedgerType.CREDIT)
                .amount(amount)
                .endToEndId(endToEndId)
                .build();
        ledgerRepository.save(entry);
    }

    @Transactional
    public void withdraw(String walletId, BigDecimal amount, String endToEndId) {
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("Valor inválido");
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet não encontrada"));
        BigDecimal current = computeCurrentBalance(walletId);
        if (current.compareTo(amount) < 0) {
            throw new IllegalStateException("Saldo insuficiente");
        }
        LedgerEntry entry = LedgerEntry.builder()
                .walletId(walletId)
                .type(LedgerType.DEBIT)
                .amount(amount)
                .endToEndId(endToEndId)
                .build();
        ledgerRepository.save(entry);
    }

    @Transactional(readOnly = true)
    public BigDecimal getCurrentBalance(String walletId) {
        // garante existência
        walletRepository.findById(walletId).orElseThrow(() -> new RuntimeException("Wallet não encontrada"));
        return computeCurrentBalance(walletId);
    }

    @Transactional(readOnly = true)
    public BigDecimal getHistoricalBalance(String walletId, OffsetDateTime at) {
        walletRepository.findById(walletId).orElseThrow(() -> new RuntimeException("Wallet não encontrada"));
        return computeHistoricalBalance(walletId, at);
    }

    // Helpers
    private BigDecimal computeCurrentBalance(String walletId) {
        List<LedgerEntry> entries = ledgerRepository.findByWalletIdOrderByCreatedAtDesc(walletId);
        BigDecimal balance = BigDecimal.ZERO;
        for (LedgerEntry e : entries) {
            if (e.getType() == LedgerType.CREDIT) {
                balance = balance.add(e.getAmount());
            } else if (e.getType() == LedgerType.DEBIT) {
                balance = balance.subtract(e.getAmount());
            }
        }
        return balance;
    }

    private BigDecimal computeHistoricalBalance(String walletId, OffsetDateTime at) {
        List<LedgerEntry> entries = ledgerRepository.findByWalletIdOrderByCreatedAtDesc(walletId);
        BigDecimal balance = BigDecimal.ZERO;
        for (LedgerEntry e : entries) {
            if (e.getCreatedAt() == null || e.getCreatedAt().isAfter(at)) continue;
            if (e.getType() == LedgerType.CREDIT) {
                balance = balance.add(e.getAmount());
            } else if (e.getType() == LedgerType.DEBIT) {
                balance = balance.subtract(e.getAmount());
            }
        }
        return balance;
    }
}