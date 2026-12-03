package com.universidad.assistant.llm;

public interface LlmClient {

    String completar(String instrucciones, String contenido);
}
