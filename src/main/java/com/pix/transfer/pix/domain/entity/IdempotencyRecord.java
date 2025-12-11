package com.pix.transfer.pix.domain.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "idempotency_records")
@CompoundIndex(name = "uk_idempotency_scope_key", def = "{'scope': 1, 'idempotencyKey': 1}", unique = true)
public class IdempotencyRecord {
    @Id
    private String id;

    @Field
    private String scope; // PIX_TRANSFER, WEBHOOK_EVENT

    @Field
    private String idempotencyKey;

    @Field
    private String responsePayload;

    // Nome FQN da classe serializada em responsePayload, para desserialização segura
    @Field
    private String responseClass;

    @CreatedDate
    private OffsetDateTime createdAt;
}
