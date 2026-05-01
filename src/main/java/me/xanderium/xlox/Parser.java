package me.xanderium.xlox;

import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Parser {

    private static class ParseError extends RuntimeException {}

    private final List<Token> tokens;
    private int current = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    private ParseError error(Token token, String message) {
        // Report error and throw ParseError
        Lox.error(token, message);
        return new ParseError();
    }

    private void synchronize() {
        advance();

        // Until the end or any of a set of specific keywords are found, consume and disregard the following tokens
        while(!isAtEnd()) {
            if(previous().type == TokenType.SEMICOLON) return;
            switch(peek().type) {
                case TokenType.CLASS:
                case TokenType.FUN:
                case TokenType.VAR:
                case TokenType.FOR:
                case TokenType.IF:
                case TokenType.WHILE:
                case TokenType.PRINT:
                case TokenType.RETURN:
                    return;
            }

            advance();
        }
    }

    // Get current token
    private Token peek() {
        return tokens.get(current);
    }

    // Consume the given token type
    private Token consume(TokenType tokenType, String errorMessage) {
        // If the next token matches the given token type, consume and return it
        if(check(tokenType)) return advance();
        // Otherwise, throw an error with given message
        throw error(peek(), errorMessage);
    }

    private boolean isAtEnd() {
        // Check if next token is an EOF
        return peek().type == TokenType.EOF;
    }

    private boolean check(TokenType tokenType) {
        if(isAtEnd()) return false;
        return peek().type == tokenType;
    }

    // Get previous token
    private Token previous() {
        return tokens.get(current - 1);
    }

    private Token advance() {
        // If at the end, move pointer forward
        if(!isAtEnd()) current++;
        // Otherwise, return last token
        return previous();
    }

    private boolean match(TokenType ...tokenTypes) {
        // Check the next token for each of the given token types
        for(TokenType type : tokenTypes) {
            if(check(type)) {
                advance();
                return true;
            }
        }

        return false;
    }

    private Expression primary() {
        // If primary is a literal, return as such
        if(match(TokenType.NIL)) return new Expression.Literal(null);
        if(match(TokenType.TRUE)) return  new Expression.Literal(true);
        if(match(TokenType.FALSE)) return  new Expression.Literal(false);
        // If primary is a number or string, return it's literal
        if(match(TokenType.NUMBER)) return new Expression.Literal(previous().literal);
        if(match(TokenType.STRING)) return new Expression.Literal(previous().literal);
        if(match(TokenType.THIS)) return new Expression.This(previous());
        if(match(TokenType.IDENTIFIER)) return new Expression.Variable(previous());
        // Otherwise, if a grouping is detected, consume it
        if(match(TokenType.LEFT_PAREN)) {
            Expression expression = expression();
            consume(TokenType.RIGHT_PAREN, "Expected ')' after expression");
            return new Expression.Grouping(expression);
        }
        // Otherwise, throw error
        throw error(peek(), "Expected expression");
    }

    private Expression finishCall(Expression callee) {
        List<Expression> arguments = new ArrayList<>();
        // Consume any arguments found
        if(!check(TokenType.RIGHT_PAREN)) {
            do {
                // The max amount of arguments will be 255, to match that of Java
                if(arguments.size() >= 255) error(peek(), "Maximum of 255 arguments per function call.");
                arguments.add(expression());
            }
            while(match(TokenType.COMMA));
        }

        Token paren = consume(TokenType.RIGHT_PAREN, "Expected ')' after function call arguments");
        return new Expression.Call(callee, paren, arguments);
    }

    private Expression call() {
        Expression expression = primary();

        while(true) {
            // Chain together ever function call and get expression
            if(match(TokenType.LEFT_PAREN)) {
                expression = finishCall(expression);
            } else if(match(TokenType.PERIOD)) {
                Token name = consume(TokenType.IDENTIFIER, "Expected an identifier after '.'.");
                expression = new Expression.Get(expression, name);
            } else {
                break;
            }
        }

        return expression;
    }

    private Expression unary() {
        // If any unary operators are detected, consume it and the following unary
        if(match(TokenType.BANG, TokenType.MINUS)) {
            Token operator = previous();
            Expression right = unary();
            return new Expression.Unary(operator, right);
        // Otherwise, consume a primary
        } else {
            return call();
        }
    }

    private Expression factor() {
        // Grab starting unary
        Expression factor = unary();
        while(match(TokenType.STAR, TokenType.SLASH)) {
            Token operator = previous();
            Expression right = unary();
            factor = new Expression.Binary(factor, operator, right);
        }
        return factor;
    }

    private Expression term() {
        // Grab starting factor
        Expression term = factor();
        // If any term operators are detected, consume them and their following comparisons
        while(match(TokenType.PLUS, TokenType.MINUS)) {
            Token operator = previous();
            Expression right = factor();
            term = new Expression.Binary(term, operator, right);
        }
        return term;
    }

    private Expression comparison() {
        // Grab starting term
        Expression comparison = term();
        // If any comparison operators are detected, consume them and their following comparisons
        while(match(TokenType.EQUAL_EQUAL, TokenType.GREATER, TokenType.LESS, TokenType.GREATER_EQUAL, TokenType.LESS_EQUAL)) {
            Token operator = previous();
            Expression right = term();
            comparison = new Expression.Binary(comparison, operator, right);
        }
        return comparison;
    }

    private Expression equality() {
        // Grab starting comparison
        Expression equality = comparison();
        // If any equality operators are detected, consume them and them following comparisons
        while(match(TokenType.BANG_EQUAL, TokenType.EQUAL_EQUAL)) {
            Token operator = previous();
            Expression right = comparison();
            equality = new Expression.Binary(equality, operator, right);
        }
        return equality;
    }

    private Expression and() {
        Expression expression = equality();

        // If an and token is found, equality is part of a logical comparison; consume the right-hand side as well
        while(match(TokenType.AND)) {
            Token operator = previous();
            Expression right = equality();
            expression = new Expression.Binary(expression, operator, right);
        }

        return expression;
    }

    private Expression or() {
        // The and operator has a higher precedence and checked for first
        Expression expression = and();

        // If an or token is found, the expression is part of a logical comparison; consume right-hand side as well
        while(match(TokenType.OR)) {
            Token operator = previous();
            Expression right = and();
            expression = new Expression.Logical(expression, operator, right);
        }

        return expression;
    }

    private Expression assignment() {
        Expression expression = or();

        // If an equal sign succeeds the equality, consume an assignment
        if(match(TokenType.EQUAL)) {
            Token equals = previous();
            Expression value = assignment();

            if(expression instanceof Expression.Variable) {
                Token name = ((Expression.Variable) expression).name;
                return new Expression.Assign(name, value);
            } else if(expression instanceof Expression.Get) {
                Expression.Get get = (Expression.Get) expression;
                return new Expression.Set(get.object, get.name, value);
            }

            // If the left hand side of the assignment is not a variable name, notify the user of the error
            error(equals, "Invalid assignment target");
        }

        return expression;
    }

    private Expression expression() {
        return assignment();
    }

    public Statement forStatement() {
        consume(TokenType.LEFT_PAREN, "Expected '(' after 'for'.");

        Statement initialization;
        // If a semicolon token is found, no initialization exists
        if(match(TokenType.SEMICOLON)) {
            initialization = null;
        // If a var token is found, consume a variable declaration
        } else if(match(TokenType.VAR)) {
            initialization = varDeclaration();
        // Otherwise, consume an expression
        } else {
            initialization = expressionStatement();
        }

        // Consume a condition if one exists
        Expression condition = null;
        if(!check(TokenType.SEMICOLON)) {
            condition = expression();
        }
        consume(TokenType.SEMICOLON, "Expected ';' after condition in for loop.");

        // Consume an incrementer if one exists
        Expression incrementer = null;
        if(!check(TokenType.SEMICOLON)) {
            incrementer = expression();
        }
        consume(TokenType.RIGHT_PAREN, "Expected ')' at end of for loop declaration.");

        // Consume the for loop body
        Statement body = statement();

        // If incrementer exists, add it to end of body
        if(incrementer != null) {
            body = new Statement.Block(Arrays.asList(body, new Statement.ExpressionStatement(incrementer)));
        }

        // If no condition, set it to true
        if(condition == null) condition = new Expression.Literal(true);

        // Create a while loop out of condition and new body
        body = new Statement.While(condition, body);

        // If initialization exists, add while loop to a statement list with initialization at the beginning
        if(initialization != null) body = new Statement.Block(Arrays.asList(initialization, body));

        return body;
    }

    public Statement ifStatement() {
        // Consume condition to be checked in if statement
        consume(TokenType.LEFT_PAREN, "Expected '(' after 'if'.");
        Expression condition =  expression();
        consume(TokenType.RIGHT_PAREN, "Expected ')' after 'if'.");

        // Consume a then branch
        Statement thenBranch = statement();
        Statement elseBranch = null;
        // Only consume else branch if else keyword is found
        if(match(TokenType.ELSE)) {
            elseBranch = statement();
        }

        return new Statement.IfControl(condition, thenBranch, elseBranch);
    }

    public Statement printStatement() {
        // Get value of print statement and consume ending semicolon
        Expression value = expression();
        consume(TokenType.SEMICOLON, "Expected ';' after print value");
        return new Statement.Print(value);
    }

    public Statement.Return returnStatement() {
        // Get keyword for error reporting
        Token keyword = previous();
        // The value should be null, unless an expression is given
        Expression value = null;
        // If no semicolon is found next, consume an expression as the value
        if(!check(TokenType.SEMICOLON)) {
            value = expression();
        }
        consume(TokenType.SEMICOLON, "Expected ';' after return value.");
        return new Statement.Return(keyword, value);
    }

    public Statement whileStatement() {
        // Consume condition
        consume(TokenType.LEFT_PAREN, "Expected '(' after 'while'.");
        Expression condition = expression();
        consume(TokenType.RIGHT_PAREN, "Expected ')' after condition in while loop.");
        // Consume body statement
        Statement body = statement();

        return new Statement.While(condition, body);
    }

    public List<Statement> block() {
        List<Statement> statements = new ArrayList<>();

        // Continue adding declarations until right brace or end is found
        while(!check(TokenType.RIGHT_BRACE) && !isAtEnd()) {
            statements.add(declaration());
        }

        // Ensure a right brace is found at end of block
        consume(TokenType.RIGHT_BRACE, "Expected '}' after block.");
        return statements;
    }

    public Statement expressionStatement() {
        Expression expression = expression();
        consume(TokenType.SEMICOLON, "Expected ';' after expression");
        return new Statement.ExpressionStatement(expression);
    }

    public Statement statement() {
        // Determine what kind of statement this statement is
        if(match(TokenType.FOR)) return forStatement();
        if(match(TokenType.IF)) return ifStatement();
        if(match(TokenType.PRINT)) return printStatement();
        if(match(TokenType.RETURN)) return returnStatement();
        if(match(TokenType.WHILE)) return whileStatement();
        if(match(TokenType.LEFT_BRACE)) return new Statement.Block(block());
        return expressionStatement();
    }

    public Statement.Class classDeclaration() {
        Token name = consume(TokenType.IDENTIFIER, "Expected class identifier.");
        consume(TokenType.LEFT_BRACE, "Expected '{' after class identifier.");
        // Consume methods declarations if any
        List<Statement.Function> methods = new ArrayList<>();
        while(!check(TokenType.RIGHT_BRACE)) {
            methods.add(funDeclaration("method"));
        }
        consume(TokenType.RIGHT_BRACE, "Expected '}' after class declaration.");

        return new Statement.Class(name, methods);
    }

    // Takes type parameter for error reporting
    public Statement.Function funDeclaration(String type) {
        Token name = consume(TokenType.IDENTIFIER, "Expected " + type + " name in " + type + " declaration.");

        consume(TokenType.LEFT_PAREN, "Expected '(' after " + type + " identifier.");
        // Consume parameter identifiers if any
        List<Token> params = new ArrayList<>();
        if(!check(TokenType.RIGHT_PAREN)) {
            do {
                if(params.size() >= 255) {
                    error(peek(), "Maximum of 255 parameters per " + type + " declaration.");
                }

                params.add(consume(TokenType.IDENTIFIER, "Expected parameter name."));
            } while(match(TokenType.COMMA));
        }
        consume(TokenType.RIGHT_PAREN, "Expected ')' after " + type + " parameter list.");
        // Consume body of function
        consume(TokenType.LEFT_BRACE, "Expected '{' after " + type + " ')'.");
        List<Statement> body = block();

        return new Statement.Function(name, params, body);
    }

    public Statement.Var varDeclaration() {
        // Consume variable identifier
        Token name = consume(TokenType.IDENTIFIER, "Expected identifier");
        Expression initialization = null;
        // If variable is being initialized, consume equal sign and set initalization to expression after it
        if(match(TokenType.EQUAL)) {
            initialization = expression();
        }
        consume(TokenType.SEMICOLON, "Expected ';' after variable declaration");
        return new Statement.Var(name, initialization);
    }

    public Statement declaration() {
        try {
            // Determine if statement is a class declaration, function declaration, variable declaration, or a normal statement
            if(match(TokenType.CLASS)) return classDeclaration();
            if(match(TokenType.FUN)) return funDeclaration("function");
            if(match(TokenType.VAR)) return varDeclaration();
            return statement();
        } catch(ParseError error) {
            synchronize();
            return null;
        }
    }

    public List<Statement> parse() {
        List<Statement> statements = new ArrayList<>();
        while(!isAtEnd()) {
            statements.add(declaration());
        }
        return statements;
    }

}
