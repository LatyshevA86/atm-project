package ru.otus.bank.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import ru.otus.bank.model.Account;
import ru.otus.bank.model.IdempotentOperation;
import ru.otus.bank.model.Transaction;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationResponse;
import ru.otus.common.dto.TransactionDto;

import java.time.LocalDateTime;

@Mapper(
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        componentModel = MappingConstants.ComponentModel.SPRING)
public interface DtoMapper {

    AccountDto toAccountDto(Account account);

    @Mapping(source = "responseSuccess", target = "success")
    @Mapping(source = "responseBalance", target = "balance")
    @Mapping(source = "responseMessage", target = "message")
    @Mapping(source = "responseTransactionId", target = "transactionId")
    @Mapping(source = "responseStatus", target = "status")
    OperationResponse toOperationResponse(IdempotentOperation operation);

    @Mapping(target = "createdAt", source = "createdAt", qualifiedByName = "localDateTimeToString")
    @Mapping(target = "status", source = "status", qualifiedByName = "statusToString")
    @Mapping(target = "type", source = "type", qualifiedByName = "typeToString")
    TransactionDto toTransactionDto(Transaction transaction);

    @Named("localDateTimeToString")
    default String localDateTimeToString(LocalDateTime value) {
        return value == null ? null : value.toString();
    }

    @Named("statusToString")
    default String statusToString(ru.otus.bank.enumerator.TransactionStatus status) {
        return status == null ? null : status.name();
    }

    @Named("typeToString")
    default String typeToString(ru.otus.bank.enumerator.TransactionType type) {
        return type == null ? null : type.name();
    }
}
