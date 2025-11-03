package data.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import data.model.Status;

public class StatusRepository {
    public Status deserialiseStatus(ObjectMapper mapper, String json) {
        try {
            Status[] status = mapper.readValue(json, Status[].class);
            return status[0];
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
