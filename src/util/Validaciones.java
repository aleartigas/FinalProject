package util;

import java.time.DateTimeException;
import java.time.LocalDate;

public final class Validaciones {
    public static final int MAX_NOMBRE = 40;
    public static final int MAX_DIRECCION = 80;
    public static final int MAX_NOMBRE_MEDICAMENTO = 50;
    public static final int MAX_PRESENTACION = 30;
    public static final int MAX_PATOLOGIA = 60;
    public static final int MAX_CODIGO = 12;
    public static final int MAX_DIGITOS_ENTEROS = 7;
    public static final int MAX_DECIMALES = 2;

    private Validaciones() {
    }

    //Texto obligatorio, recortado y con longitud máxima.
    public static String requerido(String valor, String campo, int maximo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " no puede quedar vacío.");
        }
        String texto = valor.trim();
        if (texto.length() > maximo) {
            throw new IllegalArgumentException(campo + " no puede tener más de "  + maximo + " caracteres (tiene " + texto.length() + ").");
        }
        return texto;
    }

    
     //Nombre de persona: solo letras acepta acentos y la abreviatura Dr o Dra y como máximo un espacio entre nombre y apellido.
    public static String nombre(String valor, String campo) {
        String texto = requerido(valor, campo, MAX_NOMBRE);
        if (texto.matches(".*\\d.*")) {
            throw new IllegalArgumentException(campo + " no debe contener números. Ejemplo: Juan Pérez");
        }
        String[] partes = texto.split(" ");
        if (partes.length > 2) {
            throw new IllegalArgumentException(campo  + " debe tener como máximo un espacio entre nombre y apellido. Ejemplo: Juan Pérez");
        }
        for (String parte : partes) {
            if (parte.isEmpty()) {
                continue;
            }
            if ("Dr.".equals(parte) || "Dra.".equals(parte)) {
                continue;
            }
            for (int i = 0; i < parte.length(); i++) {
                if (!Character.isLetter(parte.charAt(i))) {
                    throw new IllegalArgumentException(campo + " solo debe contener letras (y el punto de Dr./Dra.). " + "No se permiten números ni símbolos.");
                }
            }
        }
        return texto;
    }

    //Nombres de medicamento: letras, espacios y guion; sin números. 
    public static String nombreMedicamento(String valor, String campo) {
        String texto = requerido(valor, campo, MAX_NOMBRE_MEDICAMENTO);
        if (texto.matches(".*\\d.*")) {
            throw new IllegalArgumentException(campo + " no debe contener números. Ejemplo: Ácido ibuprofeno");
        }
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (!Character.isLetter(c) && c != ' ' && c != '-') {
                throw new IllegalArgumentException(campo + " solo debe contener letras, espacios o guion. No se permiten números ni símbolos.");
            }
        }
        return texto;
    }

    //Presentación farmacéutica: letras, espacios y guion. 
    public static String presentacion(String valor) {
        String texto = nombreMedicamento(valor, "La presentación");
        if (texto.length() > MAX_PRESENTACION) {
            throw new IllegalArgumentException("La presentación no puede tener más de " + MAX_PRESENTACION + " caracteres.");
        }
        return texto;
    }

    //Patología: letras, espacios y guion. 
    public static String patologia(String valor) {
        String texto = nombreMedicamento(valor, "La patología");
        if (texto.length() > MAX_PATOLOGIA) {
            throw new IllegalArgumentException("La patología no puede tener más de " + MAX_PATOLOGIA + " caracteres.");
        }
        return texto;
    }

    //Dirección: letras, números y separadores habituales; máximo 80 caracteres. 
    public static String direccion(String valor, String campo) {
        String texto = requerido(valor, campo, MAX_DIRECCION);
        boolean tieneLetra = false;
        boolean tieneDigito = false;
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (Character.isLetter(c)) {
                tieneLetra = true;
            } else if (Character.isDigit(c)) {
                tieneDigito = true;
            } else if (c != ' ' && c != '#' && c != '.' && c != ',' && c != '-' && c != '/') {
                throw new IllegalArgumentException(campo + " contiene caracteres no permitidos. Use letras, números, espacios, #, ., ,, - o /.");
            }
        }
        if (!tieneLetra || !tieneDigito) {
            throw new IllegalArgumentException(campo + " debe contener letras y un número. Ejemplo: Calle 10 #100");
        }
        return texto;
    }

    
     //Carné de identidad 11 dígitos AAMMDDNNNNN
    public static String carnet(String valor) {
        String texto = requerido(valor, "El carné de identidad", 11);
        if (!texto.matches("\\d{11}")) {
            throw new IllegalArgumentException("Carné incorrecto. Debe ser: 11 dígitos sin espacios "+ "ni guiones, con formato AAMMDDNNNNN. Ejemplo: 85010112345");
        }
        int anioCorto = Integer.parseInt(texto.substring(0, 2));
        int mes = Integer.parseInt(texto.substring(2, 4));
        int dia = Integer.parseInt(texto.substring(4, 6));
        int anio = anioCorto <= 30 ? 2000 + anioCorto : 1900 + anioCorto;
        try {
            LocalDate.of(anio, mes, dia);
        } catch (DateTimeException ex) {
            throw new IllegalArgumentException("Carné incorrecto. Debe ser: los 6 primeros dígitos "+ "deben formar una fecha válida AAMMDD (mes 01-12 y día correcto). " + "Ejemplo: 85010112345");
        }
        return texto;
    }

    //Códigos
    public static String codigo(String valor, String prefijo, String campo) {
        String texto = requerido(valor, campo, MAX_CODIGO);
        String esperado = prefijo + "-001";
        if (!texto.matches("^" + prefijo + "-\\d{1,5}$")) {
            throw new IllegalArgumentException(campo + " incorrecto. Debe ser: " + esperado + " (letras, guion y hasta 5 dígitos, sin espacios).");
        }
        return texto;
    }

    //Entero sin espacios ni letras, de hasta 7 dígitos. 
    public static int entero(String valor, String campo) {
        String texto = requerido(valor, campo, Integer.MAX_VALUE);
        if (texto.length() > MAX_DIGITOS_ENTEROS) {
            throw new IllegalArgumentException(campo + " no puede tener más de "+ MAX_DIGITOS_ENTEROS + " dígitos (tiene " + texto.length() + ").");
        }
        if (!texto.matches("\\d{1," + MAX_DIGITOS_ENTEROS + "}")) {
            throw new IllegalArgumentException(campo + " incorrecto: debe ser un número entero "+ "sin espacios ni letras (máximo " + MAX_DIGITOS_ENTEROS + " dígitos).");
        }
        return Integer.parseInt(texto);
    }

    public static int enteroPositivo(String valor, String campo) {
        int numero = entero(valor, campo);
        if (numero <= 0) {
            throw new IllegalArgumentException(campo + " debe ser mayor que cero.");
        }
        return numero;
    }

    //Decimal sin espacios ni letras: hasta 7 enteros y 2 decimales. 
    public static double decimal(String valor, String campo) {
        String texto = requerido(valor, campo, MAX_DIGITOS_ENTEROS + MAX_DECIMALES + 1);
        String patron = "\\d{1," + MAX_DIGITOS_ENTEROS + "}(\\.\\d{1," + MAX_DECIMALES + "})?";
        if (!texto.matches(patron)) {
            throw new IllegalArgumentException(campo + " incorrecto: debe ser un número decimal "+ "sin espacios ni letras (máximo " + MAX_DIGITOS_ENTEROS+ " dígitos enteros y " + MAX_DECIMALES + " decimales). Ejemplo: 12.50");
        }
        return Double.parseDouble(texto);
    }

    public static double decimalPositivo(String valor, String campo) {
        double numero = decimal(valor, campo);
        if (numero <= 0) {
            throw new IllegalArgumentException(campo + " debe ser mayor que cero.");
        }
        return numero;
    }

    //Fecha estricta en formato aaaa-mm-dd.
    public static LocalDate fecha(String valor, String campo) {
        String texto = requerido(valor, campo, 10);
        if (!texto.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException(campo + " incorrecto. Debe ser: aaaa-mm-dd (ejemplo: 2026-11-24).");
        }
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeException ex) {
            throw new IllegalArgumentException(campo + " incorrecto: la fecha no existe. Use aaaa-mm-dd (ejemplo: 2026-02-28).");
        }
    }
}
