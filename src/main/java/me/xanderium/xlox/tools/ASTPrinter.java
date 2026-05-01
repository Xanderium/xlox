package me.xanderium.xlox.tools;

import me.xanderium.xlox.Expression;

public class ASTPrinter implements Expression.Visitor<String> {

    public String print(Expression expression) {
        return expression.accept(this);
    }

    @Override
    public String visitAssignExpression(Expression.Assign expression) {
        return "";
    }

    @Override
    public String visitBinaryExpression(Expression.Binary expression) {
        return parenthesize(expression.operator.lexeme, expression.left, expression.right);
    }

    @Override
    public String visitCallExpression(Expression.Call expression) {
        return "";
    }

    @Override
    public String visitGetExpression(Expression.Get expression) {
        return "";
    }

    @Override
    public String visitGroupingExpression(Expression.Grouping expression) {
        return parenthesize("group", expression.expression);
    }

    @Override
    public String visitLiteralExpression(Expression.Literal expression) {
        if(expression.value == null) return "nil";
        return expression.value.toString();
    }

    @Override
    public String visitLogicalExpression(Expression.Logical expression) {
        return "";
    }

    @Override
    public String visitSetExpression(Expression.Set expression) {
        return "";
    }

    @Override
    public String visitThisExpression(Expression.This expression) {
        return "";
    }

    @Override
    public String visitUnaryExpression(Expression.Unary expression) {
        return parenthesize(expression.operator.lexeme, expression.right);
    }

    @Override
    public String visitVariableExpression(Expression.Variable expression) {
        return "";
    }

    private String parenthesize(String name, Expression... expressions) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("(").append(name);
        for(Expression expression : expressions) {
            stringBuilder.append(" ").append(expression.accept(this));
        }
        stringBuilder.append(")");
        return stringBuilder.toString();
    }

}
