package org.example;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
public class OralArithmeticGenerator {
    // 存储已生成的算式（用于去重）
    private List<String> generatedExpressions;
    // 随机数生成器
    private Random random;
    public OralArithmeticGenerator() {
        generatedExpressions = new ArrayList<>();
        random = new Random();
    }
    public void generateExpressions(int count) {
        while (generatedExpressions.size() < count) {
            int num1 = random.nextInt(101);
            int num2 = random.nextInt(101);
            char operator = random.nextBoolean() ? '+' : '-';
            String expression = null;
            if (operator == '+') {
                if (num1 + num2 <= 100) {
                    expression = num1 + " + " + num2 + " = ";
                }
            } else {
                if (num1 - num2 >= 0) {
                    expression = num1 + " - " + num2 + " = ";
                }
            }
            if (expression != null && !generatedExpressions.contains(expression)) {
                generatedExpressions.add(expression);
            }
        }
        printExpressions();
    }
    private void printExpressions() {
        System.out.println("======= 100以内加减法口算习题（共50道）=======");
        for (int i = 0; i < generatedExpressions.size(); i++) {
            System.out.print(generatedExpressions.get(i) + "\t");
            if ((i + 1) % 5 == 0) {
                System.out.println();
            }
        }
    }
    public static void main(String[] args) {
        OralArithmeticGenerator generator = new OralArithmeticGenerator();
        generator.generateExpressions(50);
    }
}