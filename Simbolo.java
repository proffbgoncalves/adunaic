package br.edu.iff.adunaic.semantica;

import java.util.List;

public record Simbolo(String nome, Categoria categoria, String tipo, List<String> parametros) {

    public enum Categoria {
        VARIAVEL, CONSTANTE, PARAMETRO, FUNCAO, PROCEDIMENTO
    }

    public Simbolo {
        parametros = List.copyOf(parametros);
    }

    public boolean chamavel() {
        return categoria == Categoria.FUNCAO || categoria == Categoria.PROCEDIMENTO;
    }
}
