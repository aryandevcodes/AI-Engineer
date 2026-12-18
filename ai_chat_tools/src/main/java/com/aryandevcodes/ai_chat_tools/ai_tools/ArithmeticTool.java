package com.aryandevcodes.ai_chat_tools.ai_tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class ArithmeticTool {

    @Tool(
        description = "Perform arithmetic calculations such as addition, subtraction, multiplication, division, modulo, and exponentiation."
    )
    public double calculate(
        @ToolParam(description = "Operation to perform: add, subtract, multiply, divide, modulo, power") String operation,
        @ToolParam(description = "First number") double num1,
        @ToolParam(description = "Second number") double num2
    ) {
        switch (operation) {
            case "add":
                return num1 + num2;
            case "subtract":
                return num1 - num2;
            case "multiply":
                return num1 * num2;
            case "divide":
                return num1 / num2;
            case "mode":
                return num1 % num2;
            case "power":
                return Math.pow(num1, num2);
            default:
                throw new IllegalArgumentException("Invalid operation");
        }
    }
}