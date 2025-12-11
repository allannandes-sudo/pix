package com.pix.transfer.pix.application.service;

import com.pix.transfer.pix.domain.entity.LedgerEntry;
import com.pix.transfer.pix.domain.entity.Transfer;
import com.pix.transfer.pix.domain.enuns.EventType;
import com.pix.transfer.pix.domain.enuns.LedgerType;
import com.pix.transfer.pix.domain.enuns.TransferStatus;
import com.pix.transfer.pix.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebhookService {

    private final TransferRepository transferRepository;
    private final LedgerEntryRepository ledgerRepository;
    private final WalletRepository walletRepository;
    private final IdempotencyService idempotencyService;

    @Transactional
    public void processWebhookEvent(String eventId, String endToEndId, EventType eventType) {
        // Idempotência por eventId
        idempotencyService.executeIdempotent("WEBHOOK_EVENT", eventId, () -> {
            Transfer transfer = transferRepository.findByEndToEndId(endToEndId)
                    .orElseThrow(() -> new RuntimeException("Transferência não encontrada"));

            log.info("Processando evento: eventId={}, endToEndId={}, type={}, currentStatus={}",
                    eventId, endToEndId, eventType, transfer.getStatus());

            // Máquina de estados
            switch (transfer.getStatus()) {
                case PENDING -> processFromPending(transfer, eventType);
                case CONFIRMED -> {
                    if (eventType == EventType.REJECTED) {
                        log.warn("Evento REJECTED ignorado após CONFIRMED: endToEndId={}", endToEndId);
                    }
                }
                case REJECTED -> {
                    log.warn("Transfer já rejeitada: endToEndId={}", endToEndId);
                }
            }

            return null;
        });
    }

    private void processFromPending(Transfer transfer, EventType eventType) {
        if (eventType == EventType.CONFIRMED) {
            // Creditar na carteira destino
            LedgerEntry credit = LedgerEntry.builder()
                    .walletId(transfer.getToWalletId())
                    .type(LedgerType.CREDIT)
                    .amount(transfer.getAmount())
                    .endToEndId(transfer.getEndToEndId())
                    .build();
            ledgerRepository.save(credit);

            transfer.setStatus(TransferStatus.CONFIRMED);
            transferRepository.save(transfer);

            log.info("Transferência confirmada: endToEndId={}", transfer.getEndToEndId());
        } else if (eventType == EventType.REJECTED) {
            // Estornar débito (creditar de volta na origem)
            LedgerEntry reversal = LedgerEntry.builder()
                    .walletId(transfer.getFromWalletId())
                    .type(LedgerType.CREDIT)
                    .amount(transfer.getAmount())
                    .endToEndId(transfer.getEndToEndId())
                    .build();
            ledgerRepository.save(reversal);

            transfer.setStatus(TransferStatus.REJECTED);
            transferRepository.save(transfer);

            log.info("Transferência rejeitada e estornada: endToEndId={}", transfer.getEndToEndId());
        }
    }
}