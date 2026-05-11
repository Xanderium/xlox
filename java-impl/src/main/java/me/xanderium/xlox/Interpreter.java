package me.xanderium.xlox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Interpreter implements Expression.Visitor<Object>, Statement.Visitor<Void> {

    final Environment globals = new Environment();
    // Current environment will be the global environment upon initialization
    private Environment environment = globals;
    private final Map<Expression, Integer> locals = new HashMap<>();

    public Interpreter() {
        globals.define("clock", new LoxCallable() {
            @Override
            public int arity() { return 0; }

            @Override
            public Object call(Interpreter interpreter, List<Object> arguments) {
                return (double) System.currentTimeMillis() / 1_000.0;
            }

            @Override
            public String toString() { return "<native fn>"; }
        });
        globals.define("random", new LoxCallable() {
            @Override
            public int arity() { return 3; }
            @Override
            public Object call(Interpreter interpreter, List<Object> arguments) {
                double random = Math.random() * (double) arguments.get(1) + (double) arguments.get(0);
                return (Boolean) arguments.get(2) ? Math.floor(random) : random;
            }
            @Override
            public String toString() { return "<native fn>"; }
        });
    }

    public void interpret(List<Statement> statements) {
        try {
            for(Statement statement : statements) {
                execute(statement);
            }
        } catch (RuntimeError error) {
            Lox.runtimeError(error);
        }
    }

    @Override
    public Object visitAssignExpression(Expression.Assign expression) {
        Object value = evaluate(expression.value);
        // Get distance to environment in which variable is defined
        Integer distance = locals.get(expression);
        // If distance is defined, assign variable in environment at that distance from current environment
        if(distance != null) {
            environment.assignAt(distance, expression.name, value);
        // Otherwise, assign variable in global environment
        } else {
            globals.assign(expression.name, value);
        }
        return value;
    }

    @Override
    public Object visitBinaryExpression(Expression.Binary expression) {
        Object left = evaluate(expression.left);
        Object right = evaluate(expression.right);

        switch(expression.operator.type) {
            case TokenType.PLUS:
                if(left instanceof Double && right instanceof Double) {
                    return (double) left + (double) right;
                } else if(left instanceof String && right instanceof String) {
                    return (String) left + (String) right;
                }
                throw new RuntimeError(expression.operator, "Operands must both be strings or both be numbers.");
            case TokenType.MINUS:
                checkNumberOperands(expression.operator, left, right);
                return (double) left - (double) right;
            case TokenType.STAR:
                checkNumberOperands(expression.operator, left, right);
                return (double) left * (double) right;
            case TokenType.SLASH:
                checkNumberOperands(expression.operator, left, right);
                return (double) left / (double) right;
            case TokenType.GREATER:
                checkNumberOperands(expression.operator, left, right);
                return (double) left > (double) right;
            case TokenType.GREATER_EQUAL:
                checkNumberOperands(expression.operator, left, right);
                return (double) left >= (double) right;
            case  TokenType.LESS:
                checkNumberOperands(expression.operator, left, right);
                return (double) left < (double) right;
            case  TokenType.LESS_EQUAL:
                checkNumberOperands(expression.operator, left, right);
                return (double) left <= (double) right;
            case TokenType.EQUAL_EQUAL:
                return isEqual(left, right);
            case TokenType.BANG_EQUAL:
                return !isEqual(left, right);
        }

        return null;
    }

    @Override
    public Object visitCallExpression(Expression.Call expression) {
        Object callee = evaluate(expression.callee);

        List<Object> arguments = new ArrayList<>();
        for(Expression argument : expression.arguments) {
            arguments.add(evaluate(argument));
        }

        if(!(callee instanceof LoxCallable)) {
            throw new RuntimeError(expression.paren, "Only functions and classes may be invoked.");
        }
        LoxCallable function = (LoxCallable) callee;
        // Ensure function invocation's argument count matches the function's arity
        if(arguments.size() != function.arity()) {
            throw new RuntimeError(expression.paren, "Expected " + function.arity() + " arguments, but received " + arguments.size() + ".");
        }
        return function.call(this, arguments);
    }

    @Override
    public Object visitGetExpression(Expression.Get expression) {
        Object object = evaluate(expression.object);
        // If left side of expression is an object, return the property with the given name
        if(object instanceof LoxInstance) {
            return ((LoxInstance) object).get(expression.name);
        }
        // Otherwise, throw a runtime error
        throw new RuntimeError(expression.name, "Only properties of instances may be accessed with the '.' operator.");
    }

    @Override
    public Object visitGroupingExpression(Expression.Grouping expression) {
        return evaluate(expression.expression);
    }

    @Override
    public Object visitLiteralExpression(Expression.Literal expression) {
        return expression.value;
    }

    @Override
    public Object visitLogicalExpression(Expression.Logical expression) {
        Object left = evaluate(expression.left);

        // The value of the expression reached is returned rather than if it is truthy or not
        if(expression.operator.type == TokenType.OR) {
            // If left side of OR is truthy, no need to evaluate right
            if(isTruthy(left)) return left;
        } else {
            // If left side of AND is not truthy, no need to evaluate right
            if(!isTruthy(left)) return left;
        }

        return evaluate(expression.right);
    }

    @Override
    public Object visitSetExpression(Expression.Set expression) {
        // Evaluate object and ensure it is an instance
        Object object = evaluate(expression.object);
        if(!(object instanceof LoxInstance)) {
            throw new RuntimeError(expression.name, "Only properties of instances may be accessed with the '.' operator.");
        }

        // Evaluate value and set the property with the given name to value
        Object value = evaluate(expression.value);
        ((LoxInstance) object).set(expression.name, value);
        return value;
    }

    @Override
    public Object visitThisExpression(Expression.This expression) {
        return lookupVariable(expression.keyword, expression);
    }

    @Override
    public Object visitUnaryExpression(Expression.Unary expression) {
        Object right = evaluate(expression);
        switch(expression.operator.type) {
            case TokenType.MINUS:
                checkNumberOperand(expression.operator, right);
                return - (double) right;
            case TokenType.BANG:
                return !isTruthy(right);
        }
        return null;
    }

    private Object lookupVariable(Token name, Expression expression) {
        // Get distance to environment in which variable is defined
        Integer distance = locals.get(expression);
        // If distance exists, get the variable in environment at that distance
        if(distance != null) {
            return environment.getAt(distance, name.lexeme);
        // Otherwise, get variable from global variables
        } else {
            return globals.get(name);
        }
    }

    @Override
    public Object visitVariableExpression(Expression.Variable expression) {
        // Find resolved variable and return it
        return lookupVariable(expression.name, expression);
    }

    private Object evaluate(Expression expression) {
        return expression.accept(this);
    }

    private void execute(Statement statement) {
        statement.accept(this);
    }

    // Determine if object is truthy
    private boolean isTruthy(Object object) {
        // Only nil and false will be falsey
        if(object == null) return false;
        if(object instanceof Boolean) return (boolean) object;
        return true;
    }

    // Determine if the two objects are "roughly" equivalent
    private boolean isEqual(Object left, Object right) {
        if(left == null && right == null) return true;
        if(left == null) return false;
        return left.equals(right);
    }

    // Throw a runtime error if operand is not a number
    private void checkNumberOperand(Token operator, Object operand) {
        if(operand instanceof Double) return;
        throw new RuntimeError(operator, "Operand must be a number.");
    }

    private void checkNumberOperands(Token operator, Object left, Object right) {
        if(left instanceof Double && right instanceof Double) return;
        throw new RuntimeError(operator, "Operands must be numbers.");
    }

    private String stringify(Object object) {
        if(object == null) return "nil";
        // Trim .0 from any whole number Doubles
        if(object instanceof Double) {
            String text = object.toString();
            if(text.endsWith(".0")) {
                text = text.substring(0, text.length() - 2);
            }
            return text;
        }
        return object.toString();
    }

    public void executeBlock(List<Statement> statements, Environment environment) {
        Environment previous = this.environment;
        try {
            this.environment = environment;
            for(Statement statement : statements) {
                execute(statement);
            }
        } finally {
            // Exit environment by reassigning it to old environment
            this.environment = previous;
        }
    }

    @Override
    public Void visitBlockStatement(Statement.Block statement) {
        // Execute block using a new environment
        executeBlock(statement.statements, new Environment(environment));
        return null;
    }

    @Override
    public Void visitClassStatement(Statement.Class statement) {
        // Define variable to later set value to a Lox class
        environment.define(statement.name.lexeme, null);
        // Create map of methods to be added to class
        Map<String, LoxFunction> methods = new HashMap<>();
        for(Statement.Function method : statement.methods) {
            LoxFunction loxFunction = new LoxFunction(method, environment);
            methods.put(method.name.lexeme, loxFunction);
        }
        // Assign variable for class definition to Lox class
        LoxClass loxClass = new LoxClass(statement.name.lexeme, methods);
        environment.assign(statement.name, loxClass);
        return null;
    }

    @Override
    public Void visitExpressionStatement(Statement.ExpressionStatement statement) {
        evaluate(statement.expression);
        return null;
    }

    @Override
    public Void visitFunctionStatement(Statement.Function statement) {
        // Define function in environment
        LoxFunction function = new LoxFunction(statement, environment);
        environment.define(statement.name.lexeme, function);
        return null;
    }

    @Override
    public Void visitIfControlStatement(Statement.IfControl statement) {
        // Execute appropriate branch depending on truthy-falsey value of condition
        if(isTruthy(evaluate(statement.condition))) {
            execute(statement.thenBranch);
        // Only execute else branch if one exists. Otherwise, do nothing
        } else if(statement.elseBranch != null) {
            execute(statement.elseBranch);
        }
        return null;
    }

    @Override
    public Void visitPrintStatement(Statement.Print statement) {
        Object value = evaluate(statement.expression);
        System.out.println(stringify(value));
        return null;
    }

    @Override
    public Void visitReturnStatement(Statement.Return statement) {
        Object value = null;
        // If statement's value is not null, evaluate it
        if(statement.value != null) value = evaluate(statement.value);
        // Throw a Return exception to exit part of the call stack
        throw new Return(value);
    }

    @Override
    public Void visitVarStatement(Statement.Var statement) {
        Object value = null;
        // If statement has an initialization, evaluate it
        if(statement.initialization != null) {
            value = evaluate(statement.initialization);
        }
        // Define the variable
        environment.define(statement.name.lexeme, value);
        return null;
    }

    @Override
    public Void visitWhileStatement(Statement.While statement) {
        // While condition evaluates to a truthy value, execute its body
        while(isTruthy(evaluate(statement.condition))) {
            statement.body.accept(this);
        }
        return null;
    }

    public void resolve(Expression expression, int distance) {
        // Record distance up environment chain that expression can be resolved at
        locals.put(expression, distance);
    }
}
