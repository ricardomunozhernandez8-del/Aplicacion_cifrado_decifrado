package com.mycompany.examredes2; // Define el paquete donde se encuentra esta clase

import java.security.MessageDigest; // Importa la clase para realizar operaciones hash (SHA-256)
import java.security.NoSuchAlgorithmException; // Maneja errores si el algoritmo de hash no existe
import java.util.Random; // Importa utilidades para generar valores aleatorios (aunque no se usa aquí)

public class DescifradoTexto {

    // Define el alfabeto base utilizado para cifrado/descifrado
    private static final String ALFABETO = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!@#$%^&*()-_=+[]{}|;:'\",.<>?/\\~";

    // Longitud total del alfabeto
    private static final int LONGITUD_ALFABETO = ALFABETO.length();

    /**
     * Método principal para descifrar un texto previamente cifrado.
     * 
     * @param textoCifrado El texto cifrado, que incluye un "salt" inicial.
     * @param clave Clave secreta utilizada originalmente en el cifrado.
     * @return Devuelve el texto descifrado (texto original).
     */
    public static String descifrarTexto(String textoCifrado, String clave) {
        // Verifica que el texto cifrado tenga al menos 8 caracteres (mínimo para el salt)
        if (textoCifrado.length() < 8) {
            throw new IllegalArgumentException("Texto cifrado inválido.");
        }

        // Extrae los primeros 8 caracteres como el "salt"
        String salt = textoCifrado.substring(0, 8);

        // El resto del texto es el texto realmente cifrado
        String textoEncriptado = textoCifrado.substring(8);

        // Genera una clave numérica a partir de la clave ingresada y el salt
        int claveNumerica = generarClaveNumerica(clave, salt);

        // Genera el alfabeto permutado en base a la clave numérica
        String alfabetoPermutado = generarPermutacion(claveNumerica);

        // StringBuilder para ir construyendo el texto descifrado
        StringBuilder textoDescifrado = new StringBuilder();

        // Recorre cada carácter del texto encriptado
        for (int i = 0; i < textoEncriptado.length(); i++) {
            char caracter = textoEncriptado.charAt(i);
            int pos = alfabetoPermutado.indexOf(caracter); // Busca la posición del carácter en el alfabeto permutado

            if (pos != -1) {
                // Calcula el desplazamiento aplicado durante el cifrado
                int desplazamiento = (claveNumerica + i) % LONGITUD_ALFABETO;

                // Recalcula la posición original en el alfabeto base
                int nuevaPos = (pos - desplazamiento + LONGITUD_ALFABETO) % LONGITUD_ALFABETO;

                // Agrega el carácter descifrado
                textoDescifrado.append(ALFABETO.charAt(nuevaPos));
            } else {
                // Si el carácter no está en el alfabeto, se agrega sin cambios
                textoDescifrado.append(caracter);
            }
        }

        // Devuelve el texto descifrado completo
        return textoDescifrado.toString();
    }

    /**
     * Método auxiliar para generar una clave numérica utilizando SHA-256.
     * Combina la clave ingresada con el salt y genera un hash, sumando los valores
     * de los bytes del hash para obtener un número que se ajusta a la longitud del alfabeto.
     */
    private static int generarClaveNumerica(String clave, String salt) {
        try {
            // Instancia SHA-256
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            // Aplica SHA-256 a la combinación de clave + salt
            md.update((clave + salt).getBytes());
            byte[] hash = md.digest(); // Obtiene el hash en bytes

            int claveNumerica = 0;

            // Suma todos los bytes del hash (como enteros sin signo)
            for (byte b : hash) {
                claveNumerica += b & 0xFF;
            }

            // Se asegura de que el resultado esté dentro del rango del alfabeto
            return claveNumerica % LONGITUD_ALFABETO;
        } catch (NoSuchAlgorithmException e) {
            // Lanza excepción si no se puede generar la clave
            throw new RuntimeException("Error al generar la clave", e);
        }
    }

    /**
     * Método auxiliar para generar una permutación del alfabeto.
     * Realiza una rotación del alfabeto original basada en la clave numérica.
     */
    private static String generarPermutacion(int clave) {
        StringBuilder permutacion = new StringBuilder(ALFABETO);

        // Rota el alfabeto clave % LONGITUD_ALFABETO veces
        for (int i = 0; i < clave % LONGITUD_ALFABETO; i++) {
            // Mueve el primer carácter al final y lo elimina del inicio
            permutacion.append(permutacion.charAt(0)).deleteCharAt(0);
        }

        // Devuelve el alfabeto permutado
        return permutacion.toString();
    }
}
