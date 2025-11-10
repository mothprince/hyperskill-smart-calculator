package calculator;

import java.math.BigInteger;
import java.util.*;


public class Main {
    public enum OPERATOR {
        PLUS("+"), MINUS("-"), MULT("*"), DIVIDE("/"), NEG("~");

        OPERATOR(String s) {
        }
    }

    public static boolean isOperator(String token) {
        OPERATOR op = findOp(token);
        return op != null;
    }
    
    public static BigInteger binop(BigInteger a, BigInteger b, OPERATOR op) {
//        System.out.println(a + " " + op + " " + b);
        return switch (op) {
            case PLUS -> a.add(b);
            case MINUS -> a.subtract(b);
            case MULT -> a.multiply(b);
            case DIVIDE -> a.divide(b);
            case NEG -> b.negate();
        };
    }
    
    public static OPERATOR findOp(String op){
        OPERATOR parsed = null;
        if(op.matches("[-+]+")){
            char[] c = op.toCharArray();
            for (char cc : c) {
                if(cc == '-'){
                    if(parsed == OPERATOR.MINUS){
                        parsed = OPERATOR.PLUS;
                    }else {
                        parsed = OPERATOR.MINUS;
                    }
                }else if(cc == '+'){
                    if(parsed != OPERATOR.MINUS){
                        parsed = OPERATOR.PLUS;
                    }

                }
            }
        }else if(op.equals("*")){
            parsed = OPERATOR.MULT;
        }else if(op.equals("/")){
            parsed = OPERATOR.DIVIDE;
        }else if(op.equals("~")){
            parsed = OPERATOR.NEG;
        }
        return parsed;
    }

    public static void parseCommand(String input){
        if(input.equals("/exit")) {
            System.out.println("Bye!");
        } else if (input.equals("/help")) {
            System.out.println("""
                This program computes addition and subtraction operations.
                Input numbers and operations separated by spaces, e.g. 1 + 2 - 3
                The program also condenses operations. 1 ++ 2 +- 3 -- 4 = 1 + 2 - 3 + 4
                The program also accepts variable declaration and assignment. Variable names must be Latin letters only.
                Input variable name to display value.
                Input /help to read this message. Input /exit to quit.
                """);
        }else{
            System.out.println("Unknown command");
        }
    }

    public static ArrayList<String> tokenizer(String input){
        ArrayList<String> tokens = new ArrayList<>();
        //the tokenizerrrrrrrr
        String[] temp = input.split(" ");
        for(int i  = 0; i < temp.length; i++){
            if(temp[i].matches("-\\d+")){
                temp[i] = temp[i].replaceAll("-","~");
            }
        }
        input = String.join(" ", temp);
        input = input.replaceAll("\\s", "");
        char[] chars = input.toCharArray();
        for(int i = 0; i < chars.length; i++){
            if(Character.isDigit(chars[i])){
                StringBuilder num  = new StringBuilder();
                while(i < chars.length && Character.isDigit(chars[i])){
                    num.append(chars[i]);
                    i++;
                }
                i--;
                tokens.add(num.toString());
            }else if(Character.isLetter(chars[i])){
                StringBuilder var = new StringBuilder();
                while(i < chars.length && Character.isLetter(chars[i])){
                    var.append(chars[i]);
                    i++;
                }
                i--;
                tokens.add(var.toString());
            } else if (chars[i] == '+' || chars[i] == '-') {
                StringBuilder op = new StringBuilder();
                while(i < chars.length && (chars[i] == '+' || chars[i] == '-')){
                    op.append(chars[i]);
                    i++;
                }
                i--;
                tokens.add(op.toString());
            } else{
                tokens.add(chars[i] + "");
            }
        }
//        System.out.println(tokens);
        return tokens;
    }

    public static boolean isHigherPrecedence(String subject, String object){
        if(Objects.equals(subject, object)){
            return false;
        }else if(Objects.equals(subject, "*")){
            return !object.equals("/");
        }else if(Objects.equals(subject, "/")){
            return !object.equals("*");
        }
        return false;
    }

    public static ArrayList<String> parseExpression(ArrayList<String> tokens){
        Deque<String> stack = new ArrayDeque<>();
        ArrayList<String> result = new ArrayList<>();
        for (String token : tokens) {
            if(!isOperator(token) && !token.equals("(") && !token.equals(")")) {
                result.add(token);
            } else if (stack.isEmpty() || stack.peekFirst().equals("(") || token.equals("(") || isHigherPrecedence(token, stack.peekFirst())) {
                stack.push(token);
            } else if (token.equals(")")) {
                while (!stack.isEmpty() && !stack.peekFirst().equals("(")) {
                    result.add(stack.pop());
                }
                if(!stack.isEmpty())
                    stack.pop();
                else {
                    System.out.println("Invalid expression");
                    return null;
                }
            } else {
                //is not higher precedence or parenthesis
                while(!stack.isEmpty() && !isHigherPrecedence(token, stack.peekFirst()) && !stack.peekFirst().equals("(")) {
                    result.add(stack.pop());
                }
                stack.push(token);
            }
        }
        if(stack.contains("(") || stack.contains(")")){
            System.out.println("Invalid expression");
            return null;
        }

        while (!stack.isEmpty()) {
            result.add(stack.pop());
        }
//        System.out.println(result);
        return result;
    }

    public static void assignmentGenerator(String input, Map<String, BigInteger> vars){
        //parse valid input
        input = input.replaceAll(" ", "");
        if(input.matches("^[a-zA-Z]+(=[+-]*[a-zA-Z0-9]+)?$") && input.split("=").length == 2){
            //if input is valid
            String[] toParse = input.split("=");
//            System.out.println(Arrays.toString(toParse));
//            System.out.println("parsed assignment: " + toParse[0] + " = " + toParse[1]);
            //if variable exists, reassign
            if (isVariable(toParse[1], vars)) {
//                System.out.println("object variable found, assigning");
                vars.put(toParse[0], vars.get(toParse[1]));
                return;
            }

            try {
//                System.out.println("assigning");
                vars.put(toParse[0], new BigInteger(toParse[1]));
            } catch (NumberFormatException e) {
                System.out.println("Invalid assignment");
            }
        }else{
            System.out.println("Invalid identifier");
        }
    }

    public static boolean isVariable(String var, Map<String, BigInteger> vars){
        return vars.containsKey(var);
    }

    public static BigInteger calcSums(ArrayList<String> expression, Map<String, BigInteger> vars) {
        Iterator<String> it = expression.iterator();
        Deque<BigInteger> stack = new ArrayDeque<>();
        BigInteger a;
        BigInteger b;
        OPERATOR op;
        do {
            String token = it.next();
            try{
                a =  new BigInteger(token);
                stack.push(a);
            }catch(NumberFormatException nfe){
                if(isVariable(token, vars)) {
                    stack.push(vars.get(token));
                } else if (isOperator(token)) {
                    b  = stack.pop();
                    op = findOp(token);
                    if(stack.isEmpty() && op == OPERATOR.NEG){
                        a = BigInteger.ZERO;
                    } else if (stack.isEmpty()) {
                        System.out.println("Invalid expression");
                        return null;
                    } else{
                        a =  stack.pop();
                    }
                    stack.push(binop(a,b,op));
                }
            }
//          System.out.println(sum);
        } while (it.hasNext());
        return stack.peek();
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // put your code here
        String input;
        Map<String, BigInteger> variables = new HashMap<>();
        do {
            input = scanner.nextLine();
//            System.out.println("input: " + input);
            if (!input.isEmpty()) {
                if(input.startsWith("/")){
                    parseCommand(input);
                } else if (input.matches("^[a-zA-Z]+$")) {
//                    System.out.println("matches variable");
                    if(variables.containsKey(input)){
                        System.out.println(variables.get(input));
                    }else{
                        System.out.println("Unknown variable");
                    }
                } else if (input.contains("=")) {
//                    System.out.println("matches assignment");
                    assignmentGenerator(input, variables);
                } else{
//                    System.out.println("no match, assumed expression");
//                    if(!input.matches("^\\s*[+-]?[a-zA-Z0-9]+(\\s*[+*/-]+\\s*[+\\-(]?[a-zA-Z0-9]+\\)*)*\\s*$")){
//                        System.out.println("Invalid expression");
//                    }else{
                        ArrayList<String> tokens = tokenizer(input);
                        ArrayList<String> expression = parseExpression(tokens);
                        if(expression != null) {
                            BigInteger sum =  calcSums(expression, variables);
                            if(sum != null)
                                System.out.println(sum);
                        }
//                    }
                }
            }
        }while(!input.equals("/exit"));

    }
}
