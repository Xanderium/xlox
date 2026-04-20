package me.xanderium.xlox;

public abstract class Statement {

	public abstract <R> R accept(Visitor<R> visitor);

	public interface Visitor<R> {
		public R visitExpressionStatement(ExpressionStatement statement);
		public R visitPrintStatement(Print statement);
		public R visitVarStatement(Var statement);
	}

	public static class ExpressionStatement extends Statement {

		public final Expression expression;

		ExpressionStatement(Expression expression) {
			this.expression = expression;
		}

		@Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitExpressionStatement(this);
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


}
