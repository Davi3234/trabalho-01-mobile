package com.studyflow.model;

public class OllamaResponse {

    private String response;
    private String model;
    private boolean done;

    public String getResponse() { return response; }
    public void setResponse(String response) { this.response = response; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public boolean isDone() { return done; }
    public void setDone(boolean done) { this.done = done; }
}
