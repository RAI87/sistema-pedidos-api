package com.raimu.pedidos.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CpfTest {

    @Test
    void aceitaCpfValidoSemMascara() {
        assertTrue(Cpf.valido("52998224725"));
    }

    @Test
    void aceitaCpfValidoComMascara() {
        assertTrue(Cpf.valido("111.444.777-35"));
    }

    @Test
    void rejeitaCpfComDigitoVerificadorErrado() {
        assertFalse(Cpf.valido("52998224724"));
    }

    @Test
    void rejeitaCpfComDigitosRepetidos() {
        assertFalse(Cpf.valido("11111111111"));
    }

    @Test
    void rejeitaCpfComTamanhoErrado() {
        assertFalse(Cpf.valido("12345"));
    }

    @Test
    void rejeitaCpfNulo() {
        assertFalse(Cpf.valido(null));
    }
}
