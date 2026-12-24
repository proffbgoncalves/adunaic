package br.edu.iff.adunaic.semantica;

import br.edu.iff.adunaic.ast.AST.Expressao;
import br.edu.iff.adunaic.ast.AST.No;
import java.util.IdentityHashMap;
import java.util.Map;

public class Anotacoes {

   //meus textos estão bugando as cores, mas não ta dando erro, então é sucesso
    private final Map < No, String> tipos = new IdentityHashMap<>();
    private final Map < No, Simbolo> simbolos = new IdentityHashMap<>();

    public void definirTipo(Expressao expressao, String tipo) {
        tipos.put(expressao, tipo);
    }

    public String tipo(Expressao expressao) {
        return tipos.get(expressao);
    }

    public void definirSimbolo(No no, Simbolo simbolo) {
        simbolos.put(no, simbolo);
    }

    //simbolo final
    public Simbolo simbolo(No no) {
        return simbolos.get(no);
    }
}
