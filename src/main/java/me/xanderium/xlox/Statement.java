package me.xanderium.xlox;

import java.util.List;

public abstract class Statement {

	public abstract <R> R accept(Visitor<R> visitor);

	public interface Visitor<R> {
		public R visitBlockStatement(Block statement);
		public R visitClassStatement(Class statement);
		public R visitExpressionStatement(ExpressionStatement statement);
		public R visitFunctionStatement(Function statement);
		public R visitIfControlStatement(IfControl statement);
		public R visitPrintStatement(Print statement);
		public R visitReturnStatement(Return statement);
		public R visitVarStatement(Var statement);
		public R visitWhileStatement(While statement);
	}

	public static class Block extends Statement {

		public final List<Statement> statements;

		Block(List<Statement> statements) {
			this.statements = statements;
		}

		@Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitBlockStatement(this);
		}

	}

	public static class Class extends Statement {

		public final Token name;
		public final List<Statement.Function> methodss;

		Class(Token name,List<Statement.Function> methodss) {
			this.name = name;
			this.methodss = methodss;
		}

		@Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitClassStatement(this);
		}

	}

	public static class ExpressionStatement extends Statement {

		public final Expression expression;

		ExpressionStatement(Expression expression) {
			this.expression = expression;
		}

        @Override
        public int hashCode() {
            return super.hashCode();
        }

        @Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitExpressionStatement(this);
		}

	}

	public static class Function extends Statement {

		public final Token name;
		public final List<Token> params;
		public final List<Statement> body;

		Function(Token name,List<Token> params,List<Statement> body) {
			this.name = name;
			this.params = params;
			this.body = body;
		}

		@Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitFunctionStatement(this);
		}

	}

	public static class IfControl extends Statement {

		public final Expression condition;
		public final Statement thenBranch;
		public final Statement elseBranch;

		IfControl(Expression condition,Statement thenBranch,Statement elseBranch) {
			this.condition = condition;
			this.thenBranch = thenBranch;
			this.elseBranch = elseBranch;
		}

		@Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitIfControlStatement(this);
		}

	}

	public static class Print extends Statement {

		public final Expression expression;

		Print(Expression expression) {
			this.expression = expression;
		}

		@Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitPrintStatement(this);
		}

	}

	public static class Return extends Statement {

		public final Token keyword;
		public final Expression value;

		Return(Token keyword,Expression value) {
			this.keyword = keyword;
			this.value = value;
		}

		@Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitReturnStatement(this);
		}

	}

	public static class Var extends Statement {

		public final Token name;
		public final Expression initialization;

		Var(Token name,Expression initialization) {
			this.name = name;
			this.initialization = initialization;
		}

		@Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitVarStatement(this);
		}

	}

	public static class While extends Statement {

		public final Expression condition;
		public final Statement body;

		While(Expression condition,Statement body) {
			this.condition = condition;
			this.body = body;
		}

		@Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitWhileStatement(this);
		}

	}


}
