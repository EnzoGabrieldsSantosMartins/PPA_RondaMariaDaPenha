package com.example.PPA_MDP.util;

import com.example.PPA_MDP.exception.RegraNegocioException;

public class CpfUtil {

    // Remove pontos/traços e garante 11 dígitos
    public static String normalizar(String cpf) {
        if (cpf == null) {
            throw new RegraNegocioException("CPF é obrigatório");
        }
        String limpo = cpf.replaceAll("\\D", "");
        if (limpo.length() != 11) {
            throw new RegraNegocioException("CPF deve ter 11 dígitos");
        }
        return limpo;
    }
}
