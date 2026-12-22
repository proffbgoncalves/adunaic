package br.edu.iff.adunaic.ast;

import java.util.List;
import java.util.Optional;

public final class AST {

    private AST() {}

    // Categorias dos nós
    public interface No {}
    public interface Expressao extends No {}
    public interface Comando extends No {}
    public interface Declaracao extends No {}

    // Programa e declarações
    public record Programa(String modulo, List<Declaracao> declaracoes, Bloco principal)
            implements No {
        public Programa {
            declaracoes = List.copyOf(declaracoes);
        }
    }

    public record Constante(String nome, Tipo tipo, Expressao valor) implements Declaracao {}

    public record Variavel(String nome, Tipo tipo, Optional<Expressao> inicializador)
            implements Declaracao, Comando {}

    public record Estrutura(String nome, List<Campo> campos) implements Declaracao {
        public Estrutura {
            campos = List.copyOf(campos);
        }
    }

    public record Campo(String nome, Tipo tipo) implements No {}

    public record Funcao(String nome, List<Parametro> parametros, Tipo retorno, Bloco corpo)
            implements Declaracao {
        public Funcao {
            parametros = List.copyOf(parametros);
        }
    }

    public record Procedimento(String nome, List<Parametro> parametros, Bloco corpo)
            implements Declaracao {
        public Procedimento {
            parametros = List.copyOf(parametros);
        }
    }

    public record Parametro(String nome, Tipo tipo) implements No {}

    public record Tipo(String nome, List<String> tamanhos) implements No {
        public Tipo {
            tamanhos = List.copyOf(tamanhos);
        }
    }

    // Comandos
    public record Bloco(List<Comando> comandos) implements Comando {
        public Bloco {
            comandos = List.copyOf(comandos);
        }
    }

    public record Atribuicao(Referencia alvo, Expressao valor) implements Comando {}

    public record ChamadaComando(Chamada chamada) implements Comando {}

    public record Leitura(Referencia alvo) implements Comando {}

    public record Impressao(List<Expressao> valores) implements Comando {
        public Impressao {
            valores = List.copyOf(valores);
        }
    }

    public record Se(Expressao condicao, Bloco entao, Optional<Comando> senao)
            implements Comando {}

    public record Selecao(Expressao valor, List<Caso> casos, Optional<Bloco> padrao)
            implements Comando {
        public Selecao {
            casos = List.copyOf(casos);
        }
    }

    public record Caso(Literal valor, Bloco corpo) implements No {}

    public record Enquanto(Expressao condicao, Bloco corpo) implements Comando {}

    public record Para(String variavel, Expressao inicio, Expressao fim,
            Optional<Expressao> passo, Bloco corpo) implements Comando {}

    public record Repita(Bloco corpo, Expressao condicao) implements Comando {}

    public record Pare() implements Comando {}

    public record Continue() implements Comando {}

    public record Retorno(Optional<Expressao> valor) implements Comando {}

    // Expressões
    public record Literal(String categoria, String lexema) implements Expressao {}

    public record Referencia(String nome, List<String> campos, List<Expressao> indices)
            implements Expressao {
        public Referencia {
            campos = List.copyOf(campos);
            indices = List.copyOf(indices);
        }
    }

    public record Unaria(String operador, Expressao operando) implements Expressao {}

    public record Binaria(String operador, Expressao esquerda, Expressao direita)
            implements Expressao {}

    public record Chamada(String nome, List<Expressao> argumentos) implements Expressao {
        public Chamada {
            argumentos = List.copyOf(argumentos);
        }
    }
}
