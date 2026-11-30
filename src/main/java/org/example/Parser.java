package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;


public class Parser {
    private final Iterator<String> lines;
    private String currentStr;

    // Конструктор
    public Parser(String dir) throws IOException {
        List<String> allLines = Files.readAllLines(Path.of(dir));
        this.lines = allLines.iterator();
    }

    // Проверка наличия строки
    public boolean hasMoreLines() {
        return lines.hasNext();
    }

    // Выбор строки
    public void advance() {
        while (hasMoreLines()) {
            String nextLine = lines.next().replaceAll("\\s+", "");
            if (nextLine.contains("//")) nextLine = nextLine.substring(0, nextLine.indexOf("//"));
            if (!nextLine.isEmpty())
            {
                currentStr = nextLine;
                return;
            }
        }
        currentStr = null;
    }

    // Определение типа инструкции
    public InstructionType instructionType() {
        // А-инструкция
        if (currentStr.startsWith("@"))
            return InstructionType.A_INSTRUCTION;
        // L-инструкция
        else if (currentStr.startsWith("(") && currentStr.endsWith(")"))
            return InstructionType.L_INSTRUCTION;
        // С-инструкция
        else return InstructionType.C_INSTRUCTION;

    }

    // Возврат символа инструкции
    public String symbol() {
        if (!instructionType().equals(InstructionType.L_INSTRUCTION) && !instructionType().equals(InstructionType.A_INSTRUCTION))
            throw new IllegalArgumentException("It is not L-instruction and not A-instruction.");
        if (currentStr.startsWith("@"))
            return currentStr.substring(1);
        else
            return currentStr.substring(1, currentStr.length() - 1);
    }

    // Возврат инструкции dest
    public String dest() {
        if (!instructionType().equals(InstructionType.C_INSTRUCTION))
            throw new IllegalArgumentException("It is not C-instruction.");
        if (currentStr.contains("="))
            return currentStr.substring(0, currentStr.indexOf("="));
        else return null;
    }

    // Возврат инструкции comp
    public String comp() {
        if (!instructionType().equals(InstructionType.C_INSTRUCTION))
            throw new IllegalArgumentException("It is not C-instruction.");
        if (currentStr.contains("=")){
            if (currentStr.contains(";"))
                return currentStr.substring(currentStr.indexOf("=") + 1, currentStr.indexOf(";"));
            else return currentStr.substring(currentStr.indexOf("=") + 1);
        }
        else
            if (currentStr.contains(";"))
                return currentStr.substring(0, currentStr.indexOf(";"));
            else return currentStr;
    }

    // Возврат инструкции jump
    public String jump() {
        if (!instructionType().equals(InstructionType.C_INSTRUCTION))
            throw new IllegalArgumentException("It is not C-instruction.");
        if (currentStr.contains(";"))
            return currentStr.substring(currentStr.indexOf(";") + 1);
        else
            return null;
    }

    // Проверка доступности следующей инструкции
    public boolean hasNextInstruction() {
        return currentStr != null;
    }
}
