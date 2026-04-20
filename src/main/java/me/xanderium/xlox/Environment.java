package me.xanderium.xlox;

import java.util.HashMap;
import java.util.Map;

public class Environment {

    private final Map<String, Object> values = new HashMap<>();

    public Object get(Token name) {
        // If variable by given name exists, return it
        if(values.containsKey(name.lexeme)) {
            return values.get(name.lexeme);
        }
        // Otherwise, let the user know via a runtime error
        throw new RuntimeError(name, "Undefined variable '"  + name.lexeme + "'");
    }

    public void define(String name, Object value) {
        values.put(name, value);
    }

}
