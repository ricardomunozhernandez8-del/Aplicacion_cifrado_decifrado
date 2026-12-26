package com.mycompany.examredes2; // Declaración del paquete al que pertenece esta clase

import java.security.MessageDigest; // Importación para generar hashes (usado en SHA-256)
import java.security.NoSuchAlgorithmException; // Excepción en caso de que no se encuentre el algoritmo de hash
import java.util.Random; // Importación para generar valores aleatorios

public class CifradoTexto {

    // DEFINIR ALFABETO: conjunto de caracteres válidos para cifrar
    private static final String ALFABETO = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!@#$%^&*()-_=+[]{}|;:'\",.<>?/\\~";

    // Longitud del alfabeto definido
    private static final int LONGITUD_ALFABETO = ALFABETO.length();

    // Método principal para cifrar un texto con una clave
    public static String cifrarTexto(String texto, String clave) {
        String salt = generarSalt(8); // Genera un salt (cadena aleatoria) de 8 caracteres
        int claveNumerica = generarClaveNumerica(clave, salt); // Genera una clave numérica combinando clave + salt
        String alfabetoPermutado = generarPermutacion(claveNumerica); // Genera una versión permutada del alfabeto

        StringBuilder textoCifrado = new StringBuilder(salt); // Comienza el texto cifrado incluyendo el salt

        // Recorre cada carácter del texto original
        for (int i = 0; i < texto.length(); i++) {
            char caracter = texto.charAt(i); // Obtiene el carácter actual
            int pos = ALFABETO.indexOf(caracter); // Busca la posición del carácter en el alfabeto original

            if (pos != -1) {
                // Si el carácter está en el alfabeto, aplica desplazamiento determinista
                int desplazamiento = (claveNumerica + i) % LONGITUD_ALFABETO; // Desplazamiento variable por posición
                int nuevaPos = (pos + desplazamiento) % LONGITUD_ALFABETO; // Nueva posición en el alfabeto
                textoCifrado.append(alfabetoPermutado.charAt(nuevaPos)); // Agrega el carácter cifrado
            } else {
                // Si el carácter no está en el alfabeto, se agrega tal cual
                textoCifrado.append(caracter);
            }
        }

        return textoCifrado.toString(); // Retorna el texto cifrado completo (incluyendo el salt)
    }

    // Método para generar un salt aleatorio de cierta longitud
    private static String generarSalt(int longitud) {
        Random rand = new Random(); // Generador de números aleatorios
        StringBuilder salt = new StringBuilder();

        for (int i = 0; i < longitud; i++) {
            // Agrega un carácter aleatorio del alfabeto a la cadena salt
            salt.append(ALFABETO.charAt(rand.nextInt(LONGITUD_ALFABETO)));
        }

        return salt.toString(); // Retorna el salt generado
    }

    // Método para convertir la clave (y salt) en un número entero
    private static int generarClaveNumerica(String clave, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256"); // Obtiene una instancia de SHA-256
            md.update((clave + salt).getBytes()); // Aplica el hash a la combinación clave+salt
            byte[] hash = md.digest(); // Obtiene el hash resultante en bytes

            int claveNumerica = 0;
            for (byte b : hash) {
                // Suma los valores byte por byte (convertidos a enteros sin signo)
                claveNumerica += b & 0xFF;
            }

            // Retorna la clave numérica normalizada dentro del rango del alfabeto
            return claveNumerica % LONGITUD_ALFABETO;

        } catch (NoSuchAlgorithmException e) {
            // Si ocurre un error al obtener SHA-256, se lanza una excepción en tiempo de ejecución
            throw new RuntimeException("Error al generar la clave", e);
        }
    }

    // Método para generar una permutación del alfabeto basada en la clave
    private static String generarPermutacion(int clave) {
        StringBuilder permutacion = new StringBuilder(ALFABETO); // Copia del alfabeto original

        // Rota el alfabeto tantas veces como indique la clave
        for (int i = 0; i < clave % LONGITUD_ALFABETO; i++) {
            // Toma el primer carácter y lo mueve al final
            permutacion.append(permutacion.charAt(0)).deleteCharAt(0);
        }

        return permutacion.toString(); // Retorna el alfabeto permutado
    }
}
