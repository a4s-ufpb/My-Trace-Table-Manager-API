package com.ufpb.br.apps4society.my_trace_table_manager.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufpb.br.apps4society.my_trace_table_manager.service.exception.TraceTableException;

import java.util.List;

public class TableSerializationUtil {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final TypeReference<List<List<String>>> TABLE_TYPE_REF = new TypeReference<>() {};
    private static final TypeReference<List<String>> HEADER_TYPE_REF = new TypeReference<>() {};

    public static String serializeTable(List<List<String>> table) {
        try {
            return objectMapper.writeValueAsString(table);
        } catch (JsonProcessingException e) {
            throw new TraceTableException("Erro ao serializar a tabela");
        }
    }

    public static List<List<String>> deserializeTable(String table) {
        try {
            return objectMapper.readValue(table, TABLE_TYPE_REF);
        } catch (JsonProcessingException e) {
            throw new TraceTableException("Erro ao desserializar a tabela");
        }
    }

    public static String serializeHeader(List<String> header) {
        try {
            return objectMapper.writeValueAsString(header);
        } catch (JsonProcessingException e) {
            throw new TraceTableException("Erro ao serializar a tabela");
        }
    }

    public static List<String> deserializeHeader(String header) {
        try {
            return objectMapper.readValue(header, HEADER_TYPE_REF);
        } catch (JsonProcessingException e) {
            throw new TraceTableException("Erro ao desserializar a tabela");
        }
    }
}

