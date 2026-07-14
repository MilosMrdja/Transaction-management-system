package com.tmsserver.application.mapper;

import com.tmsserver.application.dto.CreateTransactionRequest;
import com.tmsserver.application.dto.TransactionResponse;
import com.tmsserver.domain.model.Transaction;
import com.tmsserver.domain.model.TransactionStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    Transaction toDomain(CreateTransactionRequest request);

    @Mapping(target = "status", source = "status", qualifiedByName = "mapStatusToString")
    TransactionResponse toResponse(Transaction transaction);

    List<TransactionResponse> toResponseList(List<Transaction> transactions);

    @Named("mapStatusToString")
    default String mapStatusToString(TransactionStatus status) {
        if (status == null) {
            return null;
        }
        return status.getCsvLabel();
    }
}
