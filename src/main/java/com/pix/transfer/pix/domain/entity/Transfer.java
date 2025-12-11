// language: java
package com.pix.transfer.pix.domain.entity;

import com.pix.transfer.pix.domain.enuns.TransferStatus;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.index.Indexed;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "transfers")
public class Transfer {
    @Id
    @Builder.Default
    private String id = UUID.randomUUID().toString();

    @Field("endToEndId")
    @Indexed(unique = true)
    private String endToEndId;

    // Referências por id (evita DBRef)
    @Field("fromWalletId")
    @Indexed
    private String fromWalletId;

    @Field("toWalletId")
    @Indexed
    private String toWalletId;

    @Field("amount")
    private BigDecimal amount;

    @Field("status")
    @Indexed
    private TransferStatus status;

    @Field("idempotencyKey")
    @Indexed(unique = true)
    private String idempotencyKey;

    @CreatedDate
    @Field("createdAt")
    @Builder.Default
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @LastModifiedDate
    @Field("updatedAt")
    @Builder.Default
    private OffsetDateTime updatedAt = OffsetDateTime.now();
}
