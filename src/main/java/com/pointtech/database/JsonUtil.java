package com.pointtech.database;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

public class JsonUtil {
    private static final ObjectMapper mapper = new ObjectMapper();

    // Transforma um objeto Java (como um Map) em JsonNode
    public static JsonNode parse(Object obj) {
        return mapper.valueToTree(obj);
    }

    // Transforma uma String (vinda do Banco) em JsonNode
    public static JsonNode stringToJson(String json) {
        try {
            return mapper.readTree(json);
        } catch (Exception e) {
            return null;
        }
    }
}