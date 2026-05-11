package me.xanderium.xlox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Scanner {

    private final String source;
    private final List<Token> tokens = new ArrayList<Token>();
    private int start = 0;
    private int current = 0;
    private int line = 1;
    private static final Map<String, TokenType> keywords = new HashMap<String, TokenType>();

    static {
        keywords.put("and", TokenType.AND);
        keywords.put("class", TokenType.CLASS);
        keywords.put("else", TokenType.ELSE);
        keywords.put("false", TokenType.FALSE);
        keywords.put("for", TokenType.FOR);
        keywords.put("fun", TokenType.FUN);
        keywords.put("if", TokenType.IF);
        keywords.put("nil", TokenType.NIL);
        keywords.put("or", TokenType.OR);
        keywords.put("print", TokenType.PRINT);
        keywords.put("return", TokenType.RETURN);
        keywords.put("super", TokenType.SUPER);
        keywords.put("this", TokenType.THIS);
        keywords.put("true", TokenType.TRUE);
        keywords.put("var", TokenType.VAR);
        keywords.put("while", TokenType.WHILE);

    }

    Scanner(String source) {
        this.source = source;
    }

    // Scan each token in the source
    List<Token> scanTokens() {
        while(!isAtEnd()) {
            start = current;
            scanToken();
        }
        tokens.add(new Token(TokenType.EOF, "", null, line));
        return tokens;
    }

    // Scan the next token in the source
    private void scanToken() {
        char c = advance();
        switch(c) {
            // Single character tokens
            case '(':
                addToken(TokenType.LEFT_PAREN);
                break;
            case ')':
                addToken(TokenType.RIGHT_PAREN);
                break;
            case '{':
                addToken(TokenType.LEFT_BRACE);
                break;
            case '}':
                addToken(TokenType.RIGHT_BRACE);
                break;
            case ',':
                addToken(TokenType.COMMA);
                break;
            case '.':
                addToken(TokenType.PERIOD);
                break;
            case '-':
                addToken(TokenType.MINUS);
                break;
            case '+':
                addToken(TokenType.PLUS);
                break;
            case ';':
                addToken(TokenType.SEMICOLON);
                break;
            case '*':
                addToken(TokenType.STAR);
                break;
            // Potentially multi-character tokens
            case '!':
                // If an '=' is found next, the two characters should be added as a single BANG_EQUAL token; otherwise, it is only a BANG token
                addToken(match('=') ? TokenType.BANG_EQUAL : TokenType.BANG);
                break;
            case '=':
                addToken(match('=') ? TokenType.EQUAL_EQUAL : TokenType.EQUAL);
                break;
            case '<':
                addToken(match('=') ? TokenType.LESS_EQUAL : TokenType.LESS);
                break;
            case '>':
                addToken(match('=') ? TokenType.GREATER_EQUAL : TokenType.GREATER);
                break;
            case '/':
                // If next character is also a '/', the following sequence is a comment and can be advanced past
                if(match('/')) {
                    while(peek() != '\n' && !isAtEnd()) advance();
                } else {
                    addToken(TokenType.SLASH);
                }
            // Skip over whitespace characters
            case ' ':
            case '\r':
            case '\t':
                break;
            case '\n':
                line++;
                break;
            // Multi-character lexemes
            case '"':
                string();
                break;
            default:
                // If the next character is a digit, consume a number
                if(isDigit(c)) {
                    number();
                // If the next character is an '_' or a letter, consume an identifier
                } else if(isAlpha(c)) {
                    identifier();
                // Throw an error if an invalid character is found in the source
                } else {
                    Lox.error(line, "Unexpected character");
                }
                break;
        }
    }

    // Consume the next characters as a string token
    private void string() {
        // Consume all of the following characters up until the closing '"'
        while(peek() != '"' && !isAtEnd()) {
            if(peek() == '\n') line++;
            advance();
        }

        // If end of input is reached, throw an error
        if(isAtEnd()) {
            Lox.error(line, "Unexpected end of input");
            return;
        }

        // Consume the closing quotation marks with the rest of the string
        advance();

        // Add the string as a token with a String literal
        String value = source.substring(start + 1, current - 1);
        addToken(TokenType.STRING, value);
    }

    // Consume the next characters as a number token
    private void number() {
        // Consume all of the following digits as well as a single '.' in between if present
        while(isDigit(peek())) advance();
        // If next two characters are a '.' and a digit, the lexeme is a decimal number
        if(peek() == '.' && isDigit(peekNext())) {
            advance();
            while(isDigit(peek())) advance();
        }
        // Add the number as a token with a Double literal
        addToken(TokenType.NUMBER, Double.parseDouble(source.substring(start, current)));
    }

    // Consume the next characters as an identifier token
    private void identifier() {
        // Consume all of the following alphanumeric characters
        while(isAlphaNumeric(peek())) advance();
        // Determine if character sequence is a keyword or identifier
        String text = source.substring(start, current);
        TokenType type = keywords.get(text);
        if(type == null) type = TokenType.IDENTIFIER;
        // Add character sequence as the determined type with no literal
        addToken(type);
    }

    // Determine if next character is equal to the expected character and consume it if so
    private boolean match(char expected) {
        if(isAtEnd()) return false;
        if(source.charAt(current) != expected) return false;
        current++;
        return true;
    }

    // Get the next character without advancing
    private char peek() {
        if(isAtEnd()) return '\0';
        return source.charAt(current);
    }

    // Get the token after the next without advancing
    private char peekNext() {
        if(current + 1 >= source.length()) return '\0';
        return source.charAt(current + 1);
    }

    // Determine if character is a letter or underscore
    private boolean isAlpha(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_';
    }

    // Determine if character is a letter, underscore, or number
    private boolean isAlphaNumeric(char c) {
        return isAlpha(c) || isDigit(c);
    }

    // Determine if character is a digit
    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    // Check if reached the end of source
    private boolean isAtEnd() {
        return current >= source.length();
    }

    // Get next character in source and move pointer forward
    private char advance() {
        return source.charAt(current++);
    }

    // Add the given lexeme to token list
    private void addToken(TokenType type) {
        addToken(type, null);
    }

    // Add the given lexeme to token list with the given literal
    private void addToken(TokenType type, Object literal) {
        String text = source.substring(start, current);
        tokens.add(new Token(type, text, literal, line));
    }



}
