package com.raimu.pedidos.exception;

import java.util.Map;

public record ErroResposta(String erro, Map<String, String> campos) {
}
