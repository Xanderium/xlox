package me.xanderium.xlox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

public class Resolver implements Expression.Visitor<Void>, Statement.Visitor<Void> {

    public enum FunctionType {
        NONE,
        FUNCTION,
        METHOD
    };

    public enum ClassType {
        NONE,
        CLASS
    }

    private final Interpreter interpreter;
    private final Stack<Map<String, Boolean>> scopes = new Stack<>();
    private FunctionType currentFunction = FunctionType.NONE;
    private ClassType currentClass = ClassType.NONE;

    public Resolver(Interpreter interpreter) {
        this.interpreter = interpreter;
    }

    @Override
    public Void visitAssignExpression(Expression.Assign expression) {
        resolve(expression.value);
        resolveLocal(expression, expression.name);
        return null;
    }

    @Override
    public Void visitBinaryExpression(Expression.Binary expression) {
        // Resolve both left and right sides
        resolve(expression.left);
        resolve(expression.right);
        return null;
    }

    @Override
    public Void visitCallExpression(Expression.Call expression) {
        // Resolve name of function
        resolve(expression.callee);
        // Resolve arguments to call
        for(Expression argument : expression.arguments) {
            resolve(argument);
        }
        return null;
    }

    @Override
    public Void visitGetExpression(Expression.Get expression) {
        resolve(expression.object);
        return null;
    }

    @Override
    public Void visitGroupingExpression(Expression.Grouping expression) {
        // Resolve grouped expression
        resolve(expression.expression);
        return null;
    }

    @Override
    public Void visitLiteralExpression(Expression.Literal expression) {
        // No need to resolve anything
        return null;
    }

    @Override
    public Void visitLogicalExpression(Expression.Logical expression) {
        // Resolve both left and right sides
        resolve(expression.left);
        resolve(expression.right);
        return null;
    }

    @Override
    public Void visitSetExpression(Expression.Set expression) {
        // Resolve property being set
        resolve(expression.value);
        resolve(expression.object);
        return null;
    }

    @Override
    public Void visitThisExpression(Expression.This expression) {
        // If not in a class, report error
        if(currentClass == ClassType.NONE) {
            Lox.error(expression.keyword, "Can not reference 'this' outside of a class.");
            return null;
        }

        resolveLocal(expression, expression.keyword);
        return null;
    }

    @Override
    public Void visitUnaryExpression(Expression.Unary expression) {
        // Resolve right side
        resolve(expression.right);
        return null;
    }

    @Override
    public Void visitVariableExpression(Expression.Variable expression) {
        // If variable exists in scope, but is unitialized, report error
        if(!scopes.isEmpty() && scopes.peek().get(expression.name.lexeme) == Boolean.FALSE) {
            Lox.error(expression.name, "Can not read local variable in its initializer.");
        }
        resolveLocal(expression, expression.name);
        return null;
    }

    @Override
    public Void visitBlockStatement(Statement.Block statement) {
        beginScope();
        resolve(statement.statements);
        endScope();
        return null;
    }

    @Override
    public Void visitClassStatement(Statement.Class statement) {
        // Record class type of enclosing environment so we can return to it later
        ClassType enclosingClassType = ClassType.CLASS;
        currentClass = enclosingClassType;

        // Declare class but do not resolve it yet
        declare(statement.name);

        // Add an intermediate scope in between current scope and method scopes and resolve "this" keyword
        beginScope();
        scopes.peek().put("this", true);

        // Set class as resolved
        define(statement.name);

        // Resolve each method
        for(Statement.Function method : statement.methods) {
            FunctionType declaration = FunctionType.METHOD;
            resolveFunction(method, declaration);
        }

        // Exit from intermediate scope back to class's scope
        endScope();

        // Return to enclosing function type
        currentClass = enclosingClassType;

        return null;
    }

    @Override
    public Void visitExpressionStatement(Statement.ExpressionStatement statement) {
        resolve(statement.expression);
        return null;
    }

    @Override
    public Void visitFunctionStatement(Statement.Function statement) {
        // Set function as resolved
        declare(statement.name);
        define(statement.name);
        // Resolve function body in a new scope
        resolveFunction(statement, FunctionType.FUNCTION);
        return null;
    }

    @Override
    public Void visitIfControlStatement(Statement.IfControl statement) {
        // Resolve condition, then branch, and if it has one, the else branch
        resolve(statement.condition);
        resolve(statement.thenBranch);
        if(statement.elseBranch != null) {
            resolve(statement.elseBranch);
        }
        return null;
    }

    @Override
    public Void visitPrintStatement(Statement.Print statement) {
        resolve(statement.expression);
        return null;
    }

    @Override
    public Void visitReturnStatement(Statement.Return statement) {
        // If we are not in a function, report error
        if(currentFunction == FunctionType.NONE) {
            Lox.error(statement.keyword, "Can not return in top environment");
        }
        // If return statement has a return value, resolve it
        if(statement.value != null) resolve(statement.value);
        return null;
    }

    @Override
    public Void visitVarStatement(Statement.Var statement) {
        declare(statement.name);
        if(statement.initialization != null) {
            resolve(statement.initialization);
        }
        define(statement.name);
        return null;
    }

    @Override
    public Void visitWhileStatement(Statement.While statement) {
        // Resolve condition and body
        resolve(statement.condition);
        resolve(statement.body);
        return null;
    }

    public void resolve(Expression expression) {
        expression.accept(this);
    }

    public void resolve(Statement statement) {
        statement.accept(this);
    }

    // For resolving multiple statements at once
    public void resolve(List<Statement> statements) {
        for(Statement statement : statements) {
            resolve(statement);
        }
    }

    public void resolveLocal(Expression expression, Token name) {
        for(int i = scopes.size() - 1; i >= 0; i--) {
            if(scopes.get(i).containsKey(name.lexeme)) {
                interpreter.resolve(expression, scopes.size() - 1 - i);
                return;
            }
        }
    }

    public void resolveFunction(Statement.Function function, FunctionType functionType) {
        // Record function type of enclosing environment so we can return to it later
        FunctionType enclosingFunction = currentFunction;
        currentFunction = functionType;
        beginScope();
        for(Token param : function.params) {
            // Set each parameter as resolved
            declare(param);
            define(param);
        }
        // Resolve function body statements
        resolve(function.body);
        endScope();
        // Return to enclosing function type
        currentFunction = enclosingFunction;
    }

    public void beginScope() {
        scopes.push(new HashMap<>());
    }

    public void endScope() {
        scopes.pop();
    }

    public void declare(Token name) {
        if(scopes.isEmpty()) return;
        // Set variable as uninitialized in highest scope
        scopes.peek().put(name.lexeme, false);
    }

    public void define(Token name) {
        if(scopes.isEmpty()) return;
        // Set variable as initialized in highest scope
        scopes.peek().put(name.lexeme, true);
    }
}
