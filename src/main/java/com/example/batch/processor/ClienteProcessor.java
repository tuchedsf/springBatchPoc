package com.example.batch.processor;

import java.math.BigDecimal;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import com.example.batch.model.Cliente;

/* Processa os dados do cliente - Regras de negócio */
@Component
public class ClienteProcessor implements ItemProcessor<Cliente, Cliente> {

    @Override
    @Nullable
    public Cliente process(@NonNull Cliente cliente) throws Exception {
        if (cliente.getEmail() == null || !cliente.getEmail().contains("@")) {
            return null;
        }

        String status = cliente.getSaldo().compareTo(BigDecimal.ZERO) >= 0 ? "ATIVO" : "INATIVO";
        cliente.setStatus(status);
        return cliente;
    }

}
