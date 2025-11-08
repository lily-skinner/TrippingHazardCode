package data.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import data.model.Status;

public class StatusRepository {

    private final ObjectMapper mapper = new ObjectMapper();

    public Status deserialiseStatus(String json) {
        try {
            return mapper.readValue(json, Status.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
