package br.edu.iff.adunaic.semantica;

import java.util.HashMap;
import java.util.Map;

public class Escopo {

    private final Escopo pai;
    private final Map<String, Simbolo> simbolos = new HashMap<>();

    public Escopo(Escopo pai) {
        this.pai = pai;
    }

    public Escopo pai() {
        return pai;
    }

    public boolean declarar(Simbolo simbolo) {
        if (simbolos.containsKey(simbolo.nome())) {
            return false;
        }
        simbolos.put(simbolo.nome(), simbolo);
        return true;
    }

    public Simbolo resolver(String nome) {
        Simbolo simbolo = simbolos.get(nome);
        if (simbolo == null && pai != null) {
            return pai.resolver(nome);
        }
        return simbolo;
    }
}
