package com.residuos.lixoeletronico.model;

import static org.junit.jupiter.api.Assertions.*;

import com.residuos.lixoeletronico.model.enums.StatusLote;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class StatusLoteTest {

    @ParameterizedTest
    @CsvSource({
        "EM_ESTOQUE, EM_PROCESSAMENTO, true",
        "EM_PROCESSAMENTO, DESTINADO, true",
        "EM_ESTOQUE, EM_ESTOQUE, false",
        "EM_ESTOQUE, DESTINADO, false",
        "EM_PROCESSAMENTO, EM_ESTOQUE, false",
        "EM_PROCESSAMENTO, EM_PROCESSAMENTO, false",
        "DESTINADO, EM_ESTOQUE, false",
        "DESTINADO, EM_PROCESSAMENTO, false",
        "DESTINADO, DESTINADO, false"
    })
    @DisplayName("Deve validar todas as combinações de transição do ciclo de vida de StatusLote")
    void deveValidarCombinacoesDeTransicao(
        StatusLote origem,
        StatusLote destino,
        boolean esperado
    ) {
        assertEquals(esperado, origem.podeTransicionarPara(destino));
    }

    @ParameterizedTest
    @EnumSource(StatusLote.class)
    @DisplayName("Deve rejeitar transição para status nulo")
    void deveRejeitarTransicaoParaNulo(StatusLote origem) {
        assertFalse(origem.podeTransicionarPara(null));
    }

    @Test
    @DisplayName("LoteResiduo recém-criado deve iniciar com status EM_ESTOQUE")
    void loteNovoDeveIniciarEmEstoque() {
        LoteResiduo lote = new LoteResiduo();
        assertEquals(StatusLote.EM_ESTOQUE, lote.getStatus());
    }
}
