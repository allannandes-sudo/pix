package com.pix.transfer.pix.application.service;

import com.pix.transfer.pix.application.dto.TransferCreatedResult;
import com.pix.transfer.pix.domain.entity.LedgerEntry;
import com.pix.transfer.pix.domain.entity.PixKey;
import com.pix.transfer.pix.domain.entity.Transfer;
import com.pix.transfer.pix.domain.entity.Wallet;
import com.pix.transfer.pix.domain.enuns.LedgerType;
import com.pix.transfer.pix.domain.enuns.TransferStatus;

import com.pix.transfer.pix.infrastructure.repository.LedgerEntryRepository;
import com.pix.transfer.pix.infrastructure.repository.PixKeyRepository;
import com.pix.transfer.pix.infrastructure.repository.TransferRepository;
import com.pix.transfer.pix.infrastructure.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransferService {

    private final TransferRepository transferRepository;
    private final PixKeyRepository pixKeyRepository;
    private final WalletRepository walletRepository;
    private final LedgerEntryRepository ledgerRepository;
    private final IdempotencyService idempotencyService;

    @Transactional
    public Transfer createTransfer(String fromWalletId, String toPixKey, BigDecimal amount, String idempotencyKey) {
        // 1. Verificar idempotência, armazenando um resultado leve (endToEndId)
        TransferCreatedResult created = idempotencyService.executeIdempotent("PIX_TRANSFER", idempotencyKey, () -> {
            // 2. Validar valor
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Valor inválido");
            }

            // 3. Buscar carteiras (Mongo: findById)
            Wallet fromWallet = walletRepository.findById(fromWalletId)
                    .orElseThrow(() -> new RuntimeException("Carteira origem não encontrada"));

            PixKey key = pixKeyRepository.findByKeyValue(toPixKey)
                    .orElseThrow(() -> new RuntimeException("Chave Pix não encontrada"));

            String toWalletId = key.getWalletId();
            Wallet toWallet = walletRepository.findById(toWalletId)
                    .orElseThrow(() -> new RuntimeException("Carteira destino não encontrada"));

            // 4. Validar saldo (calcula somando ledger)
            List<LedgerEntry> entries = ledgerRepository.findByWalletIdOrderByCreatedAtDesc(fromWalletId);
            BigDecimal balance = BigDecimal.ZERO;
            for (LedgerEntry e : entries) {
                if (e.getType() == LedgerType.CREDIT) {
                    balance = balance.add(e.getAmount());
                } else if (e.getType() == LedgerType.DEBIT) {
                    balance = balance.subtract(e.getAmount());
                }
            }
            if (balance.compareTo(amount) < 0) {
                throw new IllegalStateException("Saldo insuficiente");
            }

            // 5. Gerar endToEndId único
            String endToEndId = generateEndToEndId();

            // 6. Criar transferência com status PENDING (usa ids)
            Transfer transfer = Transfer.builder()
                    .endToEndId(endToEndId)
                    .fromWalletId(fromWalletId)
                    .toWalletId(toWalletId)
                    .amount(amount)
                    .status(TransferStatus.PENDING)
                    .idempotencyKey(idempotencyKey)
                    .build();

            transferRepository.save(transfer);

            // 7. Registrar débito no ledger da origem (PENDING)
            LedgerEntry debit = LedgerEntry.builder()
                    .walletId(fromWalletId)
                    .type(LedgerType.DEBIT)
                    .amount(amount)
                    .endToEndId(endToEndId)
                    .build();
            ledgerRepository.save(debit);

            log.info("Transferência criada: endToEndId={}, from={}, to={}, amount={}",
                    endToEndId, fromWalletId, toWalletId, amount);

            return new TransferCreatedResult(endToEndId);
        });

        // 8. Retornar a transferência atualizada do banco
        return transferRepository.findByEndToEndId(created.getEndToEndId())
                .orElseThrow(() -> new RuntimeException("Transferência não encontrada"));
    }

    private String generateEndToEndId() {
        // Formato: E + ISPB (8 dígitos) + AAAAMMDDHHMMSS (14 dígitos) + UUID curto
        String timestamp = OffsetDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
        return "E18236120" + timestamp + uuid;
    }
}