package org.example;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class HackAssembler {
    static void main() {
        try {
            // Парсер первого прохода
            Parser firstPass = new Parser("src/main/java/org/example/file.asm");
            // Создание матрицы символов
            SymbolTable symbolTable = new SymbolTable();
            // Создание счетчика команд
            int romAddress = 0;
            // Первый проход
            while (firstPass.hasMoreLines()) {
                firstPass.advance();
                if (!firstPass.hasNextInstruction()) break;
                // Если А-инструкция или С-инструкция, то увеличиваем счетчик команд на 1
                if (firstPass.instructionType().equals(InstructionType.C_INSTRUCTION) || firstPass.instructionType().equals(InstructionType.A_INSTRUCTION)) {
                    romAddress++;
                }
                // Если L-инструкция, то добавляем метку в таблицу символов, счетчик команд не увеличиваем
                if (firstPass.instructionType().equals(InstructionType.L_INSTRUCTION))
                    symbolTable.addEntry(firstPass.symbol(), romAddress);
            }

            // Парсер второго прохода
            Parser secondPass = new Parser("src/main/java/org/example/file.asm");
            List<String> lines = new ArrayList<>();
            // Счетчик переменных
            int ramAddress = 16;
            // Второй проход
            while (secondPass.hasMoreLines()) {
                secondPass.advance();
                if (!secondPass.hasNextInstruction()) break;
                // Обработка L-инструкции
                if (secondPass.instructionType().equals(InstructionType.L_INSTRUCTION))
                    continue;
                // Обработка А-инструкции
                else if (secondPass.instructionType().equals(InstructionType.A_INSTRUCTION)) {
                    // Переменная для хранения адреса, на который указывает значение А-регистра
                    int address;
                    if (secondPass.symbol().matches("\\d+"))
                         address = Integer.parseInt(secondPass.symbol());
                    else {
                        if (!symbolTable.contains(secondPass.symbol())) {
                            symbolTable.addEntry(secondPass.symbol(), ramAddress++);
                        }
                        address = symbolTable.getAddress(secondPass.symbol());
                    }
                    String binary16 = String.format("%16s", Integer.toBinaryString(address)).replace(' ', '0');
                    lines.add(binary16);
                }
                // Обработка С-инструкции
                else {
                    // Выделяем мнемоники dest, comp, jump
                    String destMnem = secondPass.dest();
                    String compMnem = secondPass.comp();
                    String jumpMnem = secondPass.jump();

                    // Переводим мнемоники в набор битов
                    String destBits = Code.dest(destMnem);
                    String compBits = Code.comp(compMnem);
                    String jumpBits = Code.jump(jumpMnem);

                    // Перевод С-инструкции в двоичный вид
                    String binary16 = "111" + compBits + destBits + jumpBits;

                    // Добавляем инструкцию в общий список
                    lines.add(binary16);
                }
            }
            Files.write(Path.of("prog.hack"), lines);



        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}
