package ma.enset.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonSerializer<T> {
    private ObjectMapper objectMapper = new ObjectMapper();

    public String toJson(T object) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(object);
        } catch (JsonProcessingException e) {
            // On transforme l'exception surveillée en exception non surveillée
            throw new RuntimeException(e);
        }
    }
}