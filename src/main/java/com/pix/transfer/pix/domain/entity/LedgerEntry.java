package com.pix.transfer.pix.domain.entity;

import com.pix.transfer.pix.domain.enuns.LedgerType;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "ledger_entries")
@CompoundIndex(name = "idx_ledger_wallet_created", def = "{'walletId': 1, 'createdAt': 1}")
public class LedgerEntry {
    @Id
    private String id;

    @Field("walletId")
    @Indexed
    private String walletId;

    @Field("type")
    @Indexed
    private LedgerType type;

    @Field("amount")
    private BigDecimal amount;

    @Field("endToEndId")
    private String endToEndId;

    @CreatedDate
    @Field("createdAt")
    private OffsetDateTime createdAt;
}