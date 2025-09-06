import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Stack;

public class Main {
    private static <K, V> K getKeyByValue(HashMap<K, V> map, V value) {
        for (HashMap.Entry<K, V> entry : map.entrySet()) {
            if (entry.getValue().equals(value)) {
                return entry.getKey();
            }
        }
        return null;
    }


    public enum TokenType {
        None,
        GT,
        LT,
        Plus,
        Minus,
        Dot,
        Comma,
        L_Bracket,
        R_Bracket,
    }

    private static String readFile(String filename) {
        String data = "";
        try {
            data = Files.readString(Paths.get(filename));
        } catch (IOException err) {
            System.err.println(err.getMessage());
            System.exit(1);
        }
        return data;
    }

    public static TokenType[] tokenizeData(String data) {
        TokenType[] tokens = new TokenType[data.length()];
        for (int i = 0; i < data.length(); i++) {
            switch (data.charAt(i)) {
                case '>':
                    tokens[i] = TokenType.GT;
                    break;
                case '<':
                    tokens[i] = TokenType.LT;
                    break;
                case '.':
                    tokens[i] = TokenType.Dot;
                    break;
                case ',':
                    tokens[i] = TokenType.Comma;
                    break;
                case '+':
                    tokens[i] = TokenType.Plus;
                    break;
                case '-':
                    tokens[i] = TokenType.Minus;
                    break;
                case '[':
                    tokens[i] = TokenType.L_Bracket;
                    break;
                case ']':
                    tokens[i] = TokenType.R_Bracket;
                    break;
                default:
                    tokens[i] = TokenType.None;
            }
        }
        return tokens;
    }

    public static void interpretTokens(TokenType[] tokens) {
        // stores the index of the bracket
        Stack<Integer> brackets = new Stack<>();
        HashMap<Integer, Integer> jumps = new HashMap<>();

        int braceIndex = 0;
        for (TokenType token: tokens) {
            switch (token) {
                case L_Bracket:
                    brackets.push(braceIndex);
                    break;
                case R_Bracket:
                    if (brackets.isEmpty()) {
                        System.err.println("Mismatched bracket");
                        System.exit(1);
                    }
                    int lIndex = brackets.pop();
                    jumps.put(lIndex, braceIndex);
                    break;
            }
            braceIndex++;
        }

        if(!brackets.isEmpty()) {
            System.err.println("Mismatched brackets");
            System.exit(1);
        }

        char[] data = new char[30000];
        int data_p = 0;
        for (int runtimeIndex = 0; runtimeIndex < tokens.length; runtimeIndex++) {
            TokenType token = tokens[runtimeIndex];
            switch (token) {
                case GT:
                    data_p++;
                    break;
                case LT:
                    data_p--;
                    break;
                case Plus:
                    data[data_p]++;
                    break;
                case Minus:
                    data[data_p]--;
                    break;
                case Dot:
                    System.out.print((char)data[data_p]);
                    break;
                case Comma:
                    try {
                        data[data_p] = (char)System.in.read();
                    } catch (IOException e) {
                        System.err.println("Could not read from user");
                        System.exit(1);
                    }
                    break;
                case L_Bracket:
                    if (data[data_p] == 0)
                        runtimeIndex = jumps.get(runtimeIndex);
                    break;
                case R_Bracket:
                    if (data[data_p] != 0) {
                        Integer jump = getKeyByValue(jumps, runtimeIndex);
                        if (jump != null)
                            runtimeIndex = jump;
                    }
                    break;
                default:
                    // this gets called over and over because I didn't want to change the logic
                    // to allow for comments
            }
        }
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: program <filename>");
            System.exit(1);
        }
        String filename = args[0];
        String data = readFile(filename);
        TokenType[] tokens = tokenizeData(data);
        interpretTokens(tokens);
    }
}