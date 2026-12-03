
package br.escola.bibliotec.bibliotec_.Samuelm_Evaldo.model;

public enum StatusEmprestimo {

    ATIVO("Ativo"),
    DEVOLVIDO("Devolvido");

    private final String rotulo;

    StatusEmprestimo(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
