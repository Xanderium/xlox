package me.xanderium.xlox;

import java.util.List;

public class LoxFunction implements LoxCallable {

    private final Statement.Function declaration;
    private final Environment closure;

    public LoxFunction(Statement.Function function, Environment closure) {
        this.declaration = function;
        this.closure = closure;
    }

    public LoxFunction bind(LoxInstance instance) {
        // Create an intermediate environment between closure and body
        Environment environment = new Environment(closure);
        // Define "this" as a reference to the instance
        environment.define("this", instance);
        return new LoxFunction(declaration, environment);
    }

    @Override
    public int arity() {
        return this.declaration.params.size();
    }

    @Override
    public Object call(Interpreter interpreter, List<Object> arguments) {
        // Environment for invocation should be one step away from the global environment
        Environment environment = new Environment(closure);
        // Define params in new environment
        for(int i = 0; i < arguments.size(); i++) {
            environment.define(this.declaration.params.get(i).lexeme, arguments.get(i));
        }
        // Execute the function's block using new environment
        try {
            interpreter.executeBlock(this.declaration.body, environment);
        // Catch returns using Return to exit the call stack
        } catch(Return returnException) {
            return returnException.value;
        }
        return null;
    }

    @Override
    public String toString() {
        return "<fn " + declaration.name.lexeme + ">";
    }
}
