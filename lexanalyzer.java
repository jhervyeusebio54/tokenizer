import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.Map;

public class lexanalyzer {
    private String input;
    private int i;
    private static final Set<String> KEYWORD_SET = new HashSet<>();

    private static final String[] PRIMITIVE_TYPES = {
        "boolean", "byte", "char", "double", "float", "int", "long", "short", "void"
    };

    private static final String[] ACCESS_MODIFIERS = {
        "private", "protected", "public", "static", "final",
        "abstract", "native", "strictfp", "synchronized", "transient", "volatile"
    };

    private static final String[] CONTROL_FLOW = {
        "break", "case", "continue", "default", "do", "else",
        "for", "if", "return", "switch", "while"
    };

    private static final String[] OOP_KEYWORDS = {
        "class", "enum", "extends", "implements", "instanceof",
        "interface", "new", "super", "this"
    };

    private static final String[] EXCEPTION_KEYWORDS = {
        "assert", "catch", "finally", "throw", "throws", "try"
    };

    private static final String[] MISC_KEYWORDS = {
        "const", "goto", "import", "package", "String"
    };

    static {
        for (String[] group : new String[][]{
            PRIMITIVE_TYPES, ACCESS_MODIFIERS, CONTROL_FLOW,
            OOP_KEYWORDS, EXCEPTION_KEYWORDS, MISC_KEYWORDS
        }) {
            for (String kw : group) KEYWORD_SET.add(kw);
        }
    }

   
    private static final Map<String, tokentype> TWO_CHAR_OP_MAP = new HashMap<>();

    static {
        String[] equalityOps   = { "==", "!=", "<=", ">=" };
        String[] logicalOps    = { "&&", "||" };
        String[] incrementOps  = { "++", "--" };
        String[] assignmentOps = { "+=", "-=", "*=", "/=", "%=" };
        String[] bitwiseOps    = { "<<", ">>" };
        String[] arrowOps      = { "->" };

        for (String[] group : new String[][]{
            equalityOps, logicalOps, incrementOps,
            assignmentOps, bitwiseOps, arrowOps
        }) {
            for (String op : group)
                 TWO_CHAR_OP_MAP.put(op, tokentype.OPERATOR);
        }
    }

    private static final Set<Character> OPERATOR_SET = new HashSet<>();
    private static final Set<Character> DELIMITER_SET = new HashSet<>();

    static {
        char[] singleOps = { '+', '-', '*', '/', '%', '=', '<', '>', '!', '&', '|', '^', '~' };
        for (char c : singleOps)
             OPERATOR_SET.add(c);

        char[] groupingDelimiters  = { '(', ')', '{', '}', '[', ']' };
        char[] separatorDelimiters = { ';', ',', '.', ':' };
        for (char c : groupingDelimiters)
              DELIMITER_SET.add(c);
        for (char c : separatorDelimiters)
             DELIMITER_SET.add(c);
    }

    public List<token> tokenize(String input) {
        this.input = input;
        this.i = 0;
        List<token> tokens = new ArrayList<>();

        while (i < input.length()) {
            char c = input.charAt(i);

            if (Character.isWhitespace(c)) {
                i++;
            } else if (Character.isDigit(c)) {
                tokens.add(scanNumber());
            } else if (c == '"') {
                tokens.add(scanString());
            } else if (c == '\'') {
                tokens.add(scanChar());
            } else if (Character.isLetter(c) || c == '_') {
                tokens.add(scanWord());
            } else if (OPERATOR_SET.contains(c)) {
                tokens.add(scanOperator());
            } else if (DELIMITER_SET.contains(c)) {
                tokens.add(new token(String.valueOf(c), tokentype.DELIMITER));
                i++;
            } else {
                tokens.add(new token(String.valueOf(c), tokentype.UNKNOWN));
                i++;
            }
        }

        return tokens;
    }

    private token scanNumber() {
        StringBuilder num = new StringBuilder();
        boolean isFloat = false;
        while (i < input.length() &&
               (Character.isDigit(input.charAt(i)) || input.charAt(i) == '.')) {
            if (input.charAt(i) == '.') isFloat = true;
            num.append(input.charAt(i++));
        }
        return new token(num.toString(), isFloat ? tokentype.FLOAT_LITERAL : tokentype.INT_LITERAL);
    }

    private token scanString() {
        StringBuilder str = new StringBuilder();
        str.append(input.charAt(i)); i++;
        while (i < input.length() && input.charAt(i) != '"') {
            if (input.charAt(i) == '\\' && i + 1 < input.length())
                str.append(input.charAt(i++));
            str.append(input.charAt(i++));
        }
        if (i < input.length()) str.append(input.charAt(i++));
        return new token(str.toString(), tokentype.STRING_LITERAL);
    }

    private token scanChar() {
        StringBuilder ch = new StringBuilder();
        ch.append(input.charAt(i)); i++;
        while (i < input.length() && input.charAt(i) != '\'')
            ch.append(input.charAt(i++));
        if (i < input.length()) { ch.append(input.charAt(i)); i++; }
        return new token(ch.toString(), tokentype.CHAR_LITERAL);
    }

    private token scanWord() {
        StringBuilder word = new StringBuilder();
        while (i < input.length() &&
               (Character.isLetterOrDigit(input.charAt(i)) || input.charAt(i) == '_'))
            word.append(input.charAt(i++));
        String w = word.toString();
        return new token(w, classifyWord(w));
    }

    private token scanOperator() {
        char c = input.charAt(i);
        if (i + 1 < input.length()) {
            String two = "" + c + input.charAt(i + 1);
            if (TWO_CHAR_OP_MAP.containsKey(two)) {
                i += 2;
                return new token(two, tokentype.OPERATOR);
            }
        }
        i++;
        return new token(String.valueOf(c), tokentype.OPERATOR);
    }

    private tokentype classifyWord(String w) {
        if (w.equals("true") || w.equals("false"))
             return tokentype.BOOLEAN_LITERAL;
        if (w.equals("null"))
             return tokentype.NULL_LITERAL;
        if (KEYWORD_SET.contains(w))               
             return tokentype.KEYWORD;
        return tokentype.IDENTIFIER;
    }
}