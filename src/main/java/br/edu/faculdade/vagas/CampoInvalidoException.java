package br.edu.faculdade.vagas;

/**
 * Um campo do corpo aponta para algo que não existe (a empresa do slug, uma
 * tecnologia, uma vaga). É erro de quem chamou: 400, no campo certo, e não um
 * 500 vindo da chave estrangeira.
 */
public class CampoInvalidoException extends RuntimeException {

    private final String campo;

    public CampoInvalidoException(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
