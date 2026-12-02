package br.com.pokedex.seed;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Lê os comandos INSERT INTO de um script SQL (como o Script_Pokedex.sql)
 * e devolve as linhas de cada tabela como mapas "coluna → valor".
 *
 * Não é um parser SQL completo: entende o formato
 *   INSERT INTO Tabela (`col1`, `col2`) VALUES (1, 'texto'), (2, 'O''Brien');
 * com números, textos entre aspas simples (incluindo '' como aspas escapadas) e NULL.
 * Comandos CREATE TABLE e SELECT são ignorados.
 *
 * Os valores ficam como Long (números inteiros), Double, String ou null.
 */
public final class SqlInsertParser {

    private final String sql;
    private int pos;

    private SqlInsertParser(String sql) {
        this.sql = sql;
    }

    /** @return mapa "nome da tabela" → lista de linhas, na ordem em que aparecem no script */
    public static Map<String, List<Map<String, Object>>> parse(String sql) {
        return new SqlInsertParser(sql).parseAll();
    }

    private Map<String, List<Map<String, Object>>> parseAll() {
        Map<String, List<Map<String, Object>>> tables = new LinkedHashMap<>();
        String upper = sql.toUpperCase(Locale.ROOT);

        while (true) {
            int start = upper.indexOf("INSERT INTO", pos);
            if (start < 0) {
                break;
            }
            pos = start + "INSERT INTO".length();

            String table = readIdentifier();
            List<String> columns = readColumnList();
            expectKeyword("VALUES");

            List<Map<String, Object>> rows = tables.computeIfAbsent(table, k -> new ArrayList<>());
            while (true) {
                skipWhitespace();
                List<Object> values = readValueTuple();
                if (values.size() != columns.size()) {
                    throw error("A tabela " + table + " tem " + columns.size()
                            + " colunas mas a linha tem " + values.size() + " valores");
                }
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 0; i < columns.size(); i++) {
                    row.put(columns.get(i), values.get(i));
                }
                rows.add(row);

                skipWhitespace();
                char c = peek();
                if (c == ',') {
                    pos++;
                } else if (c == ';') {
                    pos++;
                    break;
                } else {
                    throw error("Esperado ',' ou ';' após a linha de valores");
                }
            }
        }
        return tables;
    }

    private String readIdentifier() {
        skipWhitespace();
        StringBuilder name = new StringBuilder();
        boolean quoted = peek() == '`' || peek() == '"';
        char quote = quoted ? sql.charAt(pos++) : 0;
        while (pos < sql.length()) {
            char c = sql.charAt(pos);
            if (quoted ? c == quote : !(Character.isLetterOrDigit(c) || c == '_')) {
                break;
            }
            name.append(c);
            pos++;
        }
        if (quoted) {
            pos++; // fecha a crase/aspas
        }
        if (name.isEmpty()) {
            throw error("Nome esperado");
        }
        return name.toString();
    }

    private List<String> readColumnList() {
        skipWhitespace();
        expectChar('(');
        List<String> columns = new ArrayList<>();
        while (true) {
            columns.add(readIdentifier());
            skipWhitespace();
            char c = sql.charAt(pos++);
            if (c == ')') {
                return columns;
            }
            if (c != ',') {
                throw error("Esperado ',' ou ')' na lista de colunas");
            }
        }
    }

    private List<Object> readValueTuple() {
        expectChar('(');
        List<Object> values = new ArrayList<>();
        while (true) {
            skipWhitespace();
            values.add(readValue());
            skipWhitespace();
            char c = sql.charAt(pos++);
            if (c == ')') {
                return values;
            }
            if (c != ',') {
                throw error("Esperado ',' ou ')' na lista de valores");
            }
        }
    }

    private Object readValue() {
        char c = peek();
        if (c == '\'') {
            return readString();
        }
        int start = pos;
        while (pos < sql.length() && ",) \t\r\n".indexOf(sql.charAt(pos)) < 0) {
            pos++;
        }
        String token = sql.substring(start, pos);
        if (token.equalsIgnoreCase("NULL")) {
            return null;
        }
        try {
            return token.contains(".") ? (Object) Double.parseDouble(token) : (Object) Long.parseLong(token);
        } catch (NumberFormatException e) {
            throw error("Valor inválido: " + token);
        }
    }

    private String readString() {
        pos++; // aspas de abertura
        StringBuilder value = new StringBuilder();
        while (pos < sql.length()) {
            char c = sql.charAt(pos++);
            if (c == '\'') {
                if (pos < sql.length() && sql.charAt(pos) == '\'') {
                    value.append('\''); // '' → '
                    pos++;
                } else {
                    return value.toString();
                }
            } else if (c == '\\' && pos < sql.length()) {
                value.append(sql.charAt(pos++)); // \' → '
            } else {
                value.append(c);
            }
        }
        throw error("Texto sem aspas de fechamento");
    }

    private void expectKeyword(String keyword) {
        skipWhitespace();
        if (!sql.regionMatches(true, pos, keyword, 0, keyword.length())) {
            throw error("Esperado " + keyword);
        }
        pos += keyword.length();
    }

    private void expectChar(char expected) {
        if (pos >= sql.length() || sql.charAt(pos) != expected) {
            throw error("Esperado '" + expected + "'");
        }
        pos++;
    }

    private char peek() {
        if (pos >= sql.length()) {
            throw error("Fim inesperado do script");
        }
        return sql.charAt(pos);
    }

    private void skipWhitespace() {
        while (pos < sql.length()) {
            char c = sql.charAt(pos);
            if (Character.isWhitespace(c)) {
                pos++;
            } else if (sql.startsWith("--", pos)) {
                while (pos < sql.length() && sql.charAt(pos) != '\n') {
                    pos++;
                }
            } else {
                break;
            }
        }
    }

    private IllegalArgumentException error(String message) {
        int line = 1;
        for (int i = 0; i < Math.min(pos, sql.length()); i++) {
            if (sql.charAt(i) == '\n') {
                line++;
            }
        }
        return new IllegalArgumentException(message + " (linha " + line + " do script SQL)");
    }
}
