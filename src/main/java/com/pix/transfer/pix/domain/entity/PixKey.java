package com.pix.transfer.pix.domain.entity;

import com.pix.transfer.pix.domain.enuns.PixKeyType;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "pix_keys")
public class PixKey {
    @Id
    private String id;

    @Field("walletId")
    @Indexed
    private String walletId;

    @Field("type")
    @Indexed
    private PixKeyType type;

    @Field("keyValue")
    @Indexed(unique = true)
    private String keyValue;

    @CreatedDate
    @Field("createdAt")
    @Builder.Default
    private OffsetDateTime createdAt = OffsetDateTime.now();
}