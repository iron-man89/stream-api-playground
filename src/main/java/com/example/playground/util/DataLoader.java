package com.example.playground.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.InputStream;

public class DataLoader {
    public static DataStore load() {
        try (InputStream is = DataLoader.class.getResourceAsStream("/data.json")) {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            return mapper.readValue(is, DataStore.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load data.json", e);
        }
    }
}
