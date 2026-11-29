package util;

/**
 * Autenticação simples por senha única (sem usuário e sem criptografia).
 * A mesma senha é usada pela interface Swing e pela interface web
 * (esta valida via POST /api/login).
 */
public class Autenticacao {

    private static final String SENHA = "admin123";

    private Autenticacao() {
    }

    public static boolean validar(String senha) {
        return SENHA.equals(senha);
    }
}
