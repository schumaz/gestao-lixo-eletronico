package com.residuos.lixoeletronico.dto.empresa;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.residuos.lixoeletronico.model.Contato;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.model.Endereco;
import com.residuos.lixoeletronico.model.enums.CategoriaMaterial;

public record EmpresaProximaResponse(
        Long id,
        String nome,
        String email,
        String cnpj,
        String enderecoCompleto,
        String logradouro,
        String numero,
        String bairro,
        String cidade,
        String uf,
        String cep,
        String instrucoesDescarte,
        String quemSomos,
        String telefone,
        String whatsapp,
        List<String> materiaisAceitos,
        BigDecimal totalKgDescartado,
        Double distanciaKm,
        String etiquetaProximidade
) {
    public static EmpresaProximaResponse fromEntity(
            Empresa empresa,
            Double distanciaKm,
            String etiquetaProximidade
    ) {
        Endereco end = empresa.getEndereco();
        Contato cont = empresa.getContato();

        String logradouro = lerTexto(end, "getLogradouro");
        String numero = lerTexto(end, "getNumero");
        String bairro = lerTexto(end, "getBairro");
        String cidade = lerTexto(end, "getCidade");
        String uf = primeiroNaoVazio(lerTexto(end, "getUf"), lerTexto(end, "getEstado"));
        String cep = lerTexto(end, "getCep");

        String telefone = lerTexto(cont, "getTelefone");
        String whatsapp = lerTexto(cont, "getWhatsapp");

        Set<CategoriaMaterial> materiaisSet = empresa.getMateriaisAceitos();
        List<String> materiais = materiaisSet == null
                ? List.of()
                : materiaisSet.stream()
                        .filter(Objects::nonNull)
                        .map(Enum::name)
                        .sorted()
                        .toList();

        BigDecimal totalKg = empresa.getTotalKgDescartado() != null
                ? empresa.getTotalKgDescartado()
                : BigDecimal.ZERO;

        return new EmpresaProximaResponse(
                empresa.getId(),
                empresa.getNome(),
                empresa.getEmail(),
                empresa.getCnpj(),
                formatarEndereco(logradouro, numero, bairro, cidade, uf, cep),
                logradouro,
                numero,
                bairro,
                cidade,
                uf,
                cep,
                empresa.getInstrucoesDescarte(),
                empresa.getQuemSomos(),
                telefone,
                whatsapp,
                materiais,
                totalKg,
                distanciaKm,
                etiquetaProximidade
        );
    }

    public static String formatarEndereco(
            String logradouro,
            String numero,
            String bairro,
            String cidade,
            String uf,
            String cep
    ) {
        StringBuilder sb = new StringBuilder();
        if (!logradouro.isBlank()) {
            sb.append(logradouro);
            if (!numero.isBlank()) {
                sb.append(", ").append(numero);
            }
        }
        if (!bairro.isBlank()) {
            if (!sb.isEmpty()) sb.append(" - ");
            sb.append(bairro);
        }
        if (!cidade.isBlank()) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(cidade);
            if (!uf.isBlank()) {
                sb.append(" - ").append(uf);
            }
        }
        if (!cep.isBlank()) {
            if (!sb.isEmpty()) sb.append(" | CEP: ");
            sb.append(cep);
        }
        return sb.isEmpty() ? "Endereço não informado" : sb.toString();
    }

    private static String primeiroNaoVazio(String primeiro, String segundo) {
        return !primeiro.isBlank() ? primeiro : segundo;
    }

    private static String lerTexto(Object alvo, String getter) {
        if (alvo == null) return "";
        try {
            Method m = alvo.getClass().getMethod(getter);
            Object val = m.invoke(alvo);
            return val != null ? val.toString().trim() : "";
        } catch (Exception e) {
            return "";
        }
    }
}