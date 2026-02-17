%%

%public
%class MyLexer
%unicode
%line
%column
%type Token


%{
	package Scanner;
    private Token token(int type, String value) {
        return new Token(type, value, yyline + 1, yycolumn + 1);
    }

%}

/* -------------------- REGEX DEFINITIONS -------------------- */

KEYWORD = (start|finish|loop|condition|declare|output|input|function|return|break|continue|else)

IDENTIFIER = [A-Z][a-z0-9 ]{0,30}

INTEGER = [+-]?[0-9]+

FLOAT = [+-]?[0-9]+\.[0-9]{1,6}([eE][+-]?[0-9]+)?

STRING = \"([^\"\\\n]|\\[\"\\ntr])*\"

CHAR = \'([^\'\\\n]|\\[\'\\ntr])\'

BOOLEAN = (true|false)

ARITH_OP = (\*\*|[+\-*/%])

REL_OP = (==|!=|<=|>=|<|>)

LOG_OP = (\&\&|\|\||!)

ASSIGN_OP = (\+=|-=|\*=|/=|=)

INC_DEC = (\+\+|--)

PUNCT = [(){}\[\],;:]

SINGLE_COMMENT = ##[^\n]*

MULTI_COMMENT = #\*([^*]|\*+[^*#])*\*+#

WHITESPACE = [ \t\r\n]+


%%

/* -------------------- RULES -------------------- */

{WHITESPACE}         { /* ignore */ }

{SINGLE_COMMENT}     { /* ignore */ }
{MULTI_COMMENT}      { /* ignore */ }

{KEYWORD}            { return token(Token.KEYWORD, yytext()); }

{BOOLEAN}            { return token(Token.BOOLEAN, yytext()); }

{FLOAT}              { return token(Token.FLOAT, yytext()); }

{INTEGER}            { return token(Token.INTEGER, yytext()); }

{STRING}             { return token(Token.STRING, yytext()); }

{CHAR}               { return token(Token.CHAR, yytext()); }

{ARITH_OP}           { return token(Token.ARITHMETIC_OP, yytext()); }

{REL_OP}             { return token(Token.RELATIONAL_OP, yytext()); }

{LOG_OP}             { return token(Token.LOGICAL_OP, yytext()); }

{ASSIGN_OP}          { return token(Token.ASSIGNMENT_OP, yytext()); }

{INC_DEC}            { return token(Token.INC_DEC_OP, yytext()); }

{PUNCT}              { return token(Token.PUNCTUATOR, yytext()); }

{IDENTIFIER}         { return token(Token.IDENTIFIER, yytext()); }

.                    { return token(Token.ERROR, yytext()); }
