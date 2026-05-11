package me.xanderium.xlox.tools;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;

public class GenerateAST {

    public static void main(String[] args) throws IOException {
        if(args.length != 1) {
            System.err.println("Usage: generate-ast <output directory>");
            System.exit(64);
        }
        String outputDir = args[0];
        defineAST(outputDir, "Expression", Arrays.asList(
                "Assign:Token name,Expression value",
                "Binary:Expression left,Token operator,Expression right",
                "Call:Expression callee,Token paren,List<Expression> arguments",
                "Get:Expression object,Token name",
                "Grouping:Expression expression",
                "Literal:Object value",
                "Logical:Expression left,Token operator,Expression right",
                "Set:Expression object,Token name,Expression value",
                "This:Token keyword",
                "Unary:Token operator,Expression right",
                "Variable:Token name"
        ));
        defineAST(outputDir, "Statement", Arrays.asList(
                "Block:List<Statement> statements",
                "Class:Token name,List<Statement.Function> methods",
                "ExpressionStatement:Expression expression",
                "Function:Token name,List<Token> params,List<Statement> body",
                "IfControl:Expression condition,Statement thenBranch,Statement elseBranch",
                "Print:Expression expression",
                "Return:Token keyword,Expression value",
                "Var:Token name,Expression initialization",
                "While:Expression condition,Statement body"
        ));
    }

    // Create an AST class with the given name
    private static void defineAST(String outputDir, String baseName, List<String> types) throws IOException {
        String classFilePath = outputDir + "/" + baseName + ".java";

        PrintWriter writer = new PrintWriter(classFilePath, "UTF-8");
        writer.println("package me.xanderium.xlox;");
        writer.println();
        writer.println("import java.util.List;");
        writer.println();
        writer.println("public abstract class " + baseName + " {");
        writer.println();
        writer.println("\tpublic abstract <R> R accept(Visitor<R> visitor);");
        writer.println();
        defineVisitor(writer, baseName, types);
        writer.println();

        for(String type : types) {
            String className = type.split(":")[0];
            String fields = type.split(":")[1];
            defineType(writer, baseName, className, fields);
        }
        writer.println();
        writer.println("}");
        writer.close();
    }

    private static void defineVisitor(PrintWriter writer, String baseName, List<String> types) {
        writer.println("\tpublic interface Visitor<R> {");
        for(String type : types) {
            String typeName = type.split(":")[0];
            writer.println("\t\tpublic R visit" + typeName + baseName + "(" + typeName + " " + baseName.toLowerCase() + ");");
        }
        writer.println("\t}");
    }

    private static void defineType(PrintWriter writer, String baseName,  String className, String fieldsList) {
        writer.println("\tpublic static class " + className + " extends " + baseName + " {");
        writer.println();
        String[] fields = fieldsList.split(",");
        for(String field : fields) {
            writer.println("\t\tpublic final " + field + ";");
        }
        writer.println();
        writer.println("\t\t" + className + "(" + fieldsList + ") {");
        for(String field : fields) {
            String fieldIdentifier = field.split(" ")[1];
            writer.println("\t\t\tthis." + fieldIdentifier + " = " + fieldIdentifier + ";");
        }
        writer.println("\t\t}");
        writer.println();
        writer.println("\t\t@Override");
        writer.println("\t\tpublic <R> R accept(Visitor<R> visitor) {");
        writer.println("\t\t\treturn visitor.visit" + className + baseName + "(this);");
        writer.println("\t\t}");
        writer.println();
        writer.println("\t}");
        writer.println();
    }

}
