package com.pix.transfer.pix.infrastructure.config;

import com.pix.transfer.pix.domain.entity.LedgerEntry;
import org.springframework.data.mongodb.core.mapping.event.AbstractMongoEventListener;
import org.springframework.data.mongodb.core.mapping.event.BeforeConvertEvent;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class LedgerEntryListener extends AbstractMongoEventListener<LedgerEntry> {
    @Override
    public void onBeforeConvert(BeforeConvertEvent<LedgerEntry> event) {
        LedgerEntry entry = event.getSource();
        if (entry.getId() == null) {
            entry.setId(UUID.randomUUID().toString());
        }
    }
}