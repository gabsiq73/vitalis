package com.vitalis.demo.mapper;

import com.vitalis.demo.dto.response.AccountPayableResponseDTO;
import com.vitalis.demo.model.AccountPayable;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AccountPayableMapper {
    AccountPayableResponseDTO toResponseDTO(AccountPayable account);
}
