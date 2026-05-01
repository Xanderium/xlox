package me.xanderium.xlox;

import java.util.List;

public abstract class Expression {

	public abstract <R> R accept(Visitor<R> visitor);

	public interface Visitor<R> {
		public R visitAssignExpression(Assign expression);
		public R visitBinaryExpression(Binary expression);
		public R visitCallExpression(Call expression);
		public R visitGetExpression(Get expression);
		public R visitGroupingExpression(Grouping expression);
		public R visitLiteralExpression(Literal expression);
		public R visitLogicalExpression(Logical expression);
		public R visitSetExpression(Set expression);
		public R visitThisExpression(This expression);
		public R visitUnaryExpression(Unary expression);
		public R visitVariableExpression(Variable expression);
	}

	public static class Assign extends Expression {

		public final Token name;
		public final Expression value;

		Assign(Token name,Expression value) {
			this.name = name;
			this.value = value;
		}

		@Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitAssignExpression(this);
		}

	}

	public static class Binary extends Expression {

		public final Expression left;
		public final Token operator;
		public final Expression right;

		Binary(Expression left,Token operator,Expression right) {
			this.left = left;
			this.operator = operator;
			this.right = right;
		}

		@Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitBinaryExpression(this);
		}

	}

	public static class Call extends Expression {

		public final Expression callee;
		public final Token paren;
		public final List<Expression> arguments;

		Call(Expression callee,Token paren,List<Expression> arguments) {
			this.callee = callee;
			this.paren = paren;
			this.arguments = arguments;
		}

		@Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitCallExpression(this);
		}

	}

	public static class Get extends Expression {

		public final Expression object;
		public final Token name;

		Get(Expression object,Token name) {
			this.object = object;
			this.name = name;
		}

		@Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitGetExpression(this);
		}

	}

	public static class Grouping extends Expression {

		public final Expression expression;

		Grouping(Expression expression) {
			this.expression = expression;
		}

		@Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitGroupingExpression(this);
		}

	}

	public static class Literal extends Expression {

		public final Object value;

		Literal(Object value) {
			this.value = value;
		}

		@Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitLiteralExpression(this);
		}

	}

	public static class Logical extends Expression {

		public final Expression left;
		public final Token operator;
		public final Expression right;

		Logical(Expression left,Token operator,Expression right) {
			this.left = left;
			this.operator = operator;
			this.right = right;
		}

		@Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitLogicalExpression(this);
		}

	}

	public static class Set extends Expression {

		public final Expression object;
		public final Token name;
		public final Expression value;

		Set(Expression object,Token name,Expression value) {
			this.object = object;
			this.name = name;
			this.value = value;
		}

		@Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitSetExpression(this);
		}

	}

	public static class This extends Expression {

		public final Token keyword;

		This(Token keyword) {
			this.keyword = keyword;
		}

		@Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitThisExpression(this);
		}

	}

	public static class Unary extends Expression {

		public final Token operator;
		public final Expression right;

		Unary(Token operator,Expression right) {
			this.operator = operator;
			this.right = right;
		}

		@Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitUnaryExpression(this);
		}

	}

	public static class Variable extends Expression {

		public final Token name;

		Variable(Token name) {
			this.name = name;
		}

		@Override
		public <R> R accept(Visitor<R> visitor) {
			return visitor.visitVariableExpression(this);
		}

	}


}
