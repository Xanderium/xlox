package me.xanderium.xlox;

import java.util.HashMap;
import java.util.Map;

public class LoxInstance {

    private LoxClass loxClass;
    private final Map<String, Object> fields = new HashMap<>();

    LoxInstance(LoxClass loxClass) {
        this.loxClass = loxClass;
    }

    public Object get(Token name) {
        // If field exists, return it
        if(fields.containsKey(name.lexeme)) {
            return fields.get(name.lexeme);
        }
        // Otherwise, look for method with given name
        LoxFunction method = loxClass.findMethod(name.lexeme);
        // Create intermediate environment binding
        if(method != null) return method.bind(this);
        // If neither a field nor method exist with given name, throw a runtime error
        throw new RuntimeError(name, "Object has no property " + name.lexeme + ".");
    }

    public void set(Token name, Object value) {
        // If field doesn't exist, create it
        fields.put(name.lexeme, value);
    }

    @Override
    public String toString() {
        return loxClass.name + " instance";
    }

}
