package data.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import data.model.Status;
import data.source.HttpSource;

public class StatusRepository {
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpSource httpSource = new HttpSource();

    public Status getStatus() {
        String url = "http://192.168.1.1/status";
        String json = httpSource.get(url);
        if (json != null) {
            try {
                return mapper.readValue(json, Status.class);
            } catch (JsonProcessingException e) {
                System.err.println(e.getMessage());
            }
        }
        return null;
    }
}
