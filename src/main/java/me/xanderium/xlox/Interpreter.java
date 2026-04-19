package me.xanderium.xlox;

import javax.management.RuntimeErrorException;

public class Interpreter implements Expression.Visitor<Object> {

    public void interpret(Expression expression) {
        try {
            Object value = evaluate(expression);
            System.out.println(stringify(value));
        } catch (RuntimeError error) {
            Lox.runtimeError(error);
        }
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
            case TokenType.EQUAL:
                return isEqual(left, right);
            case TokenType.BANG_EQUAL:
                return !isEqual(left, right);
        }

        return null;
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

    private Object evaluate(Expression expression) {
        return expression.accept(this);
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
}
