package com.controlstock.util;
 
/**
 * Utilidad simple para construir respuestas JSON a mano,
 * sin depender de librerías externas (Gson/Jackson).
 * Suficiente para las respuestas planas que expone la API REST de ControlStock.
 */
public class JsonUtil {
 
    /** Escapa comillas, barras invertidas y saltos de línea para que el JSON sea válido. */
    public static String escapar(String valor) {
        if (valor == null) return "";
        return valor
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");
    }
}
 