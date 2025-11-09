package com.documenteditor.patterns.adapter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

// Third-party JSON library simulation
public class JSONSerializationLibrary {
    private Gson gson;
    
    public JSONSerializationLibrary() {
        this.gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();
    }
    
    public String stringify(Object object) {
        return gson.toJson(object);
    }
    
    public <T> T parse(String json, Class<T> classOfT) {
        return gson.fromJson(json, classOfT);
    }
}