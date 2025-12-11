// language: java
package com.pix.transfer.pix.domain.entity;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "wallets")
public class Wallet {
    @Id
    @Builder.Default
    private String id = UUID.randomUUID().toString();

    @Field("ownerName")
    private String ownerName;

    @Version
    private Long version;

    @CreatedDate
    @Field("createdAt")
    @Builder.Default
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @LastModifiedDate
    @Field("updatedAt")
    @Builder.Default
    private OffsetDateTime updatedAt = OffsetDateTime.now();
}
