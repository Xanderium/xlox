package me.xanderium.xlox;

import java.util.List;

public class LoxClass implements LoxCallable {

    final String name;

    public LoxClass(String name) {
        this.name = name;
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
}
