package org.example;

import java.util.HashMap;

public class SymbolTable {
    private HashMap<String, Integer> symbolTable = new HashMap<>();

    // Создание матрицы символов
    public SymbolTable() {
        for(int i = 0; i < 16; ++i) {
            symbolTable.put(String.format("R%s", i), i);
        }
        symbolTable.put("SP", 0);
        symbolTable.put("LCL", 1);
        symbolTable.put("ARG", 2);
        symbolTable.put("THIS", 3);
        symbolTable.put("THAT", 4);
        symbolTable.put("SCREEN", 16384);
        symbolTable.put("KBD", 24576);
    }

    // Добавление новой метки в таблицу символов
    public void addEntry(String symbol, int address) {
        symbolTable.put(symbol, address);
    }

    // Проверка наличия метки в таблице
    public boolean contains(String symbol) {
        return symbolTable.containsKey(symbol);
    }

    // Получение адреса символа по имени метки
    public int getAddress(String symbol) {
        return symbolTable.get(symbol);
    }
}
