package me.xanderium.xlox;

import java.util.HashMap;
import java.util.Map;

public class Environment {

    private final Environment enclosingEnvironment;
    private final Map<String, Object> values = new HashMap<>();

    public Environment() {
        this.enclosingEnvironment = null;
    }

    public Environment(Environment enclosingEnvironment) {
        this.enclosingEnvironment = enclosingEnvironment;
    }

    public Object get(Token name) {
        // If variable by given name exists, return it
        if(values.containsKey(name.lexeme)) {
            return values.get(name.lexeme);
        }

        // If variable does not exist in current scope, search higher scopes
        if(enclosingEnvironment != null) {
            return enclosingEnvironment.get(name);
        }

        // If variable can not be found, let the user know via a runtime error
        throw new RuntimeError(name, "Undefined variable '"  + name.lexeme + "'");
    }

    public void define(String name, Object value) {
        values.put(name, value);
    }

    public void assign(Token name, Object value) {
        // If variable by given name exists, overwrite it
        if(values.containsKey(name.lexeme)) {
            values.put(name.lexeme, value);
            return;
        }

        // If variable does not exist in current scope, try again in higher scopes
        if(enclosingEnvironment != null) {
            enclosingEnvironment.assign(name, value);
            return;
        }

        // If variable can not be found, let the user know via a runtime error
        throw new RuntimeError(name, "Undefined variable '"  + name.lexeme + "'");
    }

    private Environment ancestor(Integer distance) {
        Environment ancestor = this;
        // Continue to move up chain of environments till distance is reached
        for(int i = 0; i < distance; i++) {
            ancestor = ancestor.enclosingEnvironment;
        }
        // Return ancestor environment at given distance
        return ancestor;
    }

    public Object getAt(int distance, String name) {
        // Get environment from ancestor environment at given distance
        return ancestor(distance).values.get(name);
    }

    public void assignAt(int distance, Token name, Object value) {
        // Assigne value in ancestor environment at given distance
        ancestor(distance).values.put(name.lexeme, value);
    }
}
