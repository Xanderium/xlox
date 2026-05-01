package me.xanderium.xlox;

import java.util.List;
import java.util.Map;

public class LoxClass implements LoxCallable {

    final String name;
    private final Map<String, LoxFunction> methods;

    public LoxClass(String name, Map<String, LoxFunction> methods) {
        this.name = name;
        this.methods = methods;
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public int arity() {
        return 0;
    }

    @Override
    public Object call(Interpreter interpreter, List<Object> arguments) {
        // Create and return an instance of the class
        LoxInstance classInstance = new LoxInstance(this);
        return classInstance;
    }

    public LoxFunction findMethod(String name) {
        if(methods.containsKey(name)) return methods.get(name);
        return null;
    }
}
