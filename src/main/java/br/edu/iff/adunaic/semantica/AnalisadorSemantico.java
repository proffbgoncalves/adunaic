package br.edu.iff.adunaic.semantica;

import br.edu.iff.adunaic.ast.AST.*;
import br.edu.iff.adunaic.semantica.Simbolo.Categoria;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AnalisadorSemantico {

    //Definição
    private static final String INT = "nûm";
    private static final String FLOAT = "nûm-phaz";
    private static final String BOOL = "bân";
    private static final String CHAR = "tî";
    private static final String STRING = "phel";
    private static final String VAZIO = "vazio";
    private static final String ERRO = "erro";

    private final List<String> erros = new ArrayList<>();
    private final Map<String, Estrutura> estruturas = new HashMap<>();

    private Escopo escopo = new Escopo(null);
    private String contexto = "programa";
    private String retornoEsperado = VAZIO;
    private boolean achouRetorno = false;
    private int nivelLaco = 0;
    private final Anotacoes anotacoes = new Anotacoes();

    public Anotacoes anotacoes() {
        return anotacoes;
    }

    public List<String> analisar(Programa programa) {

        for (Declaracao d : programa.declaracoes()) {
            if (d instanceof Estrutura e) {
                registrarEstrutura(e);
            }
        }


        for (Declaracao d : programa.declaracoes()) {
            if (d instanceof Estrutura e) {
                verificarCampos(e);
            } else if (d instanceof Funcao f) {
                registrarFuncao(f);
            } else if (d instanceof Procedimento p) {
                registrarProcedimento(p);
            }
        }


        for (Declaracao d : programa.declaracoes()) {
            if (d instanceof Constante c) {
                constante(c);
            } else if (d instanceof Variavel v) {
                variavel(v);
            } else if (d instanceof Funcao f) {
                corpoFuncao(f);
            } else if (d instanceof Procedimento p) {
                corpoProcedimento(p);
            }
        }

        contexto = "ôr";
        retornoEsperado = VAZIO;
        bloco(programa.principal());
        return erros;
    }

    // Errinho
    private String erro(String mensagem) {
        erros.add("Erro semântico (" + contexto + "): " + mensagem);
        return ERRO;
    }



    
    private boolean numerico(String tipo) {
        return tipo.equals(INT) || tipo.equals(FLOAT);
    }

    private boolean primitivo(String tipo) {
        return numerico(tipo) || tipo.equals(BOOL) || tipo.equals(CHAR) || tipo.equals(STRING);
    }


    private boolean compativel(String destino, String origem) {
        if (destino.equals(ERRO) || origem.equals(ERRO)) {
            return true;
        }
        return destino.equals(origem) || (destino.equals(FLOAT) && origem.equals(INT));
    }

    private void exigir(String esperado, String recebido, String onde) {
        if (!compativel(esperado, recebido)) {
            erro(onde + ": esperado " + esperado + " mas veio " + recebido);
        }
    }

    private void exigirCondicao(String tipo, String comando) {
        if (!tipo.equals(BOOL) && !tipo.equals(ERRO)) {
            erro("a condição do " + comando + " deve ser bân, mas é " + tipo);
        }
    }

    private String tipoDe(Tipo tipo) {
        String base = tipo.nome();
        if (!primitivo(base) && !estruturas.containsKey(base)) {
            erro("o tipo '" + base + "' não existe");
            return ERRO;
        }
        return base + "[]".repeat(tipo.tamanhos().size());
    }

    private String tipoBase(String tipo) {
        return tipo.replace("[]", "");
    }

    private int dimensoes(String tipo) {
        return (tipo.length() - tipoBase(tipo).length()) / 2;
    }


    // Declarações
    private void declarar(No no, String nome, Categoria categoria, String tipo, List<String> parametros) {
        Simbolo simbolo = new Simbolo(nome, categoria, tipo, parametros);
        anotacoes.definirSimbolo(no, simbolo);
        if (!escopo.declarar(simbolo)) {
            erro("'" + nome + "' já foi declarado neste escopo");
        }
    }

    private void registrarEstrutura(Estrutura e) {
        if (estruturas.containsKey(e.nome())) {
            erro("a estrutura '" + e.nome() + "' já foi declarada");
        } else {
            estruturas.put(e.nome(), e);
        }
    }

    private void verificarCampos(Estrutura e) {
        contexto = "estrutura " + e.nome();
        Set<String> nomes = new HashSet<>();
        for (Campo c : e.campos()) {
            if (!nomes.add(c.nome())) {
                erro("o campo '" + c.nome() + "' está repetido");
            }
            tipoDe(c.tipo());
        }
    }

    private List<String> tiposDosParametros(List<Parametro> parametros) {
        List<String> tipos = new ArrayList<>();
        for (Parametro p : parametros) {
            tipos.add(tipoDe(p.tipo()));
        }
        return tipos;
    }

    private void registrarFuncao(Funcao f) {
        contexto = "função " + f.nome();
        declarar(f, f.nome(), Categoria.FUNCAO, tipoDe(f.retorno()), tiposDosParametros(f.parametros()));
    }

    private void registrarProcedimento(Procedimento p) {
        contexto = "procedimento " + p.nome();
        declarar(p, p.nome(), Categoria.PROCEDIMENTO, VAZIO, tiposDosParametros(p.parametros()));
    }

    private void constante(Constante c) {
        contexto = "constante " + c.nome();
        String tipo = tipoDe(c.tipo());
        exigir(tipo, expressao(c.valor()), "valor da constante");
        declarar(c, c.nome(), Categoria.CONSTANTE, tipo, List.of());
    }

    private void variavel(Variavel v) {
        String tipo = tipoDe(v.tipo());
        if (v.inicializador().isPresent()) {
            exigir(tipo, expressao(v.inicializador().get()), "valor inicial de '" + v.nome() + "'");
        }
        declarar(v, v.nome(), Categoria.VARIAVEL, tipo, List.of());
    }

    // Chegou a ajuda:
    // Funções e procedimentos: parâmetros e corpo dividem o mesmo escopo
    private void corpoFuncao(Funcao f) {
        contexto = "função " + f.nome();
        retornoEsperado = tipoDe(f.retorno());
        achouRetorno = false;
        corpoComParametros(f.parametros(), f.corpo());
        if (!achouRetorno) {
            erro("a função não tem nenhum akhô com valor");
        }
    }

    private void corpoProcedimento(Procedimento p) {
        contexto = "procedimento " + p.nome();
        retornoEsperado = VAZIO;
        corpoComParametros(p.parametros(), p.corpo());
    }

    private void corpoComParametros(List<Parametro> parametros, Bloco corpo) {
        Escopo anterior = escopo;
        escopo = new Escopo(anterior);
        for (Parametro p : parametros) {
            declarar(p, p.nome(), Categoria.PARAMETRO, tipoDe(p.tipo()), List.of());
        }
        for (Comando c : corpo.comandos()) {
            comando(c);
        }
        escopo = anterior;
    }



    
    private void bloco(Bloco b) {
        Escopo anterior = escopo;
        escopo = new Escopo(anterior);
        for (Comando c : b.comandos()) {
            comando(c);
        }
        escopo = anterior;
    }

    private void comando(Comando c) {
        if (c instanceof Variavel v) {
            variavel(v);
        } else if (c instanceof Atribuicao a) {
            atribuicao(a);
        } else if (c instanceof ChamadaComando cc) {
            chamada(cc.chamada(), true);
        } else if (c instanceof Leitura l) {
            leitura(l);
        } else if (c instanceof Impressao i) {
            for (Expressao e : i.valores()) {
                if (expressao(e).equals(VAZIO)) {
                    erro("phazâ não imprime procedimentos");
                }
            }
        } else if (c instanceof Se s) {
            exigirCondicao(expressao(s.condicao()), "kî");
            bloco(s.entao());
            if (s.senao().isPresent()) {
                comando(s.senao().get());
            }
        } else if (c instanceof Selecao s) {
            selecao(s);
        } else if (c instanceof Enquanto e) {
            exigirCondicao(expressao(e.condicao()), "lô");
            nivelLaco++;
            bloco(e.corpo());
            nivelLaco--;
        } else if (c instanceof Para p) {
            para(p);
        } else if (c instanceof Repita r) {
            nivelLaco++;
            bloco(r.corpo());
            nivelLaco--;
            exigirCondicao(expressao(r.condicao()), "adar");
        } else if (c instanceof Pare) {
            if (nivelLaco == 0) {
                erro("bâl só é usado dentro de um laço");
            }
        } else if (c instanceof Continue) {
            if (nivelLaco == 0) {
                erro("êphal só é usado dentro de um laço");
            }
        } else if (c instanceof Retorno r) {
            retorno(r);
        } else if (c instanceof Bloco b) {
            bloco(b);
        }
    }

    private void atribuicao(Atribuicao a) {
        String alvo = referencia(a.alvo(), true);
        anotacoes.definirTipo(a.alvo(), alvo);
        exigir(alvo, expressao(a.valor()), "atribuição a '" + a.alvo().nome() + "'");
    }

    private void leitura(Leitura l) {
        String tipo = referencia(l.alvo(), true);
        anotacoes.definirTipo(l.alvo(), tipo);
        if (!tipo.equals(ERRO) && !primitivo(tipo)) {
            erro("katha só lê tipos simples, mas '" + l.alvo().nome() + "' é " + tipo);
        }
    }

    private void selecao(Selecao s) {
        String tipo = expressao(s.valor());
        Set<String> vistos = new HashSet<>();
        for (Caso c : s.casos()) {
            exigir(tipo, expressao(c.valor()), "caso do sath");
            if (!vistos.add(c.valor().lexema())) {
                erro("o caso " + c.valor().lexema() + " está repetido");
            }
            bloco(c.corpo());
        }
        if (s.padrao().isPresent()) {
            bloco(s.padrao().get());
        }
    }

    //mais ajuda:
    // A variável do laço é criada no escopo do laço, se ainda não existir
    private void para(Para p) {
        Escopo anterior = escopo;
        escopo = new Escopo(anterior);

        Simbolo existente = anterior.resolver(p.variavel());
        if (existente == null) {
            declarar(p, p.variavel(), Categoria.VARIAVEL, INT, List.of());
        } else if (existente.categoria() == Categoria.CONSTANTE || !existente.tipo().equals(INT)) {
            erro("a variável do laço '" + p.variavel() + "' deve ser uma variável nûm");
        }

        anotacoes.definirSimbolo(p, escopo.resolver(p.variavel()));
        exigir(INT, expressao(p.inicio()), "início do laço an");
        exigir(INT, expressao(p.fim()), "fim do laço an");
        if (p.passo().isPresent()) {
            exigir(INT, expressao(p.passo().get()), "passo do laço an");
        }

        nivelLaco++;
        bloco(p.corpo());
        nivelLaco--;
        escopo = anterior;
    }

    private void retorno(Retorno r) {
        if (retornoEsperado.equals(VAZIO)) {
            if (r.valor().isPresent()) {
                expressao(r.valor().get());
                erro("akhô não pode devolver valor aqui");
            }
        } else if (r.valor().isEmpty()) {
            erro("akhô precisa devolver um valor do tipo " + retornoEsperado);
        } else {
            achouRetorno = true;
            exigir(retornoEsperado, expressao(r.valor().get()), "akhô");
        }
    }

    // Expressão
    private String expressao(Expressao e) {
        String tipo = calcularTipo(e);
        anotacoes.definirTipo(e, tipo);
        return tipo;
    }

    private String calcularTipo(Expressao e) {
        if (e instanceof Literal l) {
            return tipoLiteral(l);
        }
        if (e instanceof Referencia r) {
            return referencia(r, false);
        }
        if (e instanceof Unaria u) {
            return unaria(u);
        }
        if (e instanceof Binaria b) {
            return binaria(b);
        }
        if (e instanceof Chamada c) {
            return chamada(c, false);
        }
        return ERRO;
    }

    private String tipoLiteral(Literal l) {
        switch (l.categoria()) {
            case "INT_LITERAL": return INT;
            case "FLOAT_LITERAL": return FLOAT;
            case "CHAR_LITERAL": return CHAR;
            case "STRING_LITERAL": return STRING;
            default: return BOOL;
        }
    }

    private String unaria(Unaria u) {
        String tipo = expressao(u.operando());
        if (tipo.equals(ERRO)) {
            return ERRO;
        }
        if (u.operador().equals("ul")) {
            if (!tipo.equals(BOOL)) {
                return erro("ul exige bân, mas veio " + tipo);
            }
            return BOOL;
        }
        if (!numerico(tipo)) {
            return erro("o sinal - exige número, mas veio " + tipo);
        }
        return tipo;
    }

    private String binaria(Binaria b) {
        String esquerda = expressao(b.esquerda());
        String direita = expressao(b.direita());
        if (esquerda.equals(ERRO) || direita.equals(ERRO)) {
            return ERRO;
        }
        String op = b.operador();

        if (op.equals("ag") || op.equals("ud")) {
            if (!esquerda.equals(BOOL) || !direita.equals(BOOL)) {
                return erro("'" + op + "' exige dois bân, mas veio " + esquerda + " e " + direita);
            }
            return BOOL;
        }
        if (op.equals("==") || op.equals("!=")) {
            if (!compativel(esquerda, direita) && !compativel(direita, esquerda)) {
                return erro("não dá para comparar " + esquerda + " com " + direita);
            }
            return BOOL;
        }

        if (!numerico(esquerda) || !numerico(direita)) {
            return erro("o operador '" + op + "' exige números, mas veio " + esquerda + " e " + direita);
        }
        if (op.equals("<") || op.equals("<=") || op.equals(">") || op.equals(">=")) {
            return BOOL;
        }
        if (op.equals("%")) {
            if (!esquerda.equals(INT) || !direita.equals(INT)) {
                return erro("o operador % exige dois nûm");
            }
            return INT;
        }
        if (esquerda.equals(FLOAT) || direita.equals(FLOAT)) {
            return FLOAT;
        }
        return INT;
    }


    private String referencia(Referencia r, boolean paraEscrita) {
        Simbolo s = escopo.resolver(r.nome());
        if (s == null) {
            return erro("'" + r.nome() + "' não foi declarado");
        }
        if (s.chamavel()) {
            return erro("'" + r.nome() + "' é uma função ou procedimento, não uma variável");
        }
        if (paraEscrita && s.categoria() == Categoria.CONSTANTE) {
            erro("'" + r.nome() + "' é constante e não pode receber valor");
        }

        anotacoes.definirSimbolo(r, s);
        String tipo = s.tipo();
        if (!r.indices().isEmpty()) {
            tipo = indexar(r, tipo);
        }
        for (String campo : r.campos()) {
            tipo = acessarCampo(tipo, campo);
        }
        return tipo;
    }

    private String indexar(Referencia r, String tipo) {
        for (Expressao indice : r.indices()) {
            exigir(INT, expressao(indice), "índice de '" + r.nome() + "'");
        }
        if (tipo.equals(ERRO)) {
            return ERRO;
        }
        if (dimensoes(tipo) != r.indices().size()) {
            return erro("'" + r.nome() + "' tem " + dimensoes(tipo) + " dimensão(ões), mas foi usado com "
                    + r.indices().size() + " índice(s)");
        }
        return tipoBase(tipo);
    }

    private String acessarCampo(String tipo, String campo) {
        if (tipo.equals(ERRO)) {
            return ERRO;
        }
        Estrutura e = estruturas.get(tipo);
        if (e == null) {
            return erro("o tipo " + tipo + " não tem campos");
        }
        for (Campo c : e.campos()) {
            if (c.nome().equals(campo)) {
                return tipoDe(c.tipo());
            }
        }
        return erro("a estrutura '" + e.nome() + "' não tem o campo '" + campo + "'");
    }

    // excelente ideia
    private String chamada(Chamada c, boolean comoComando) {
        List<String> tiposArgumentos = new ArrayList<>();
        for (Expressao a : c.argumentos()) {
            tiposArgumentos.add(expressao(a));
        }

        Simbolo s = escopo.resolver(c.nome());
        if (s == null) {
            return erro("'" + c.nome() + "' não foi declarado");
        }
        if (!s.chamavel()) {
            return erro("'" + c.nome() + "' não é função nem procedimento");
        }
        anotacoes.definirSimbolo(c, s);
        if (s.categoria() == Categoria.PROCEDIMENTO && !comoComando) {
            return erro("o procedimento '" + c.nome() + "' não devolve valor");
        }
        if (s.parametros().size() != tiposArgumentos.size()) {
            erro("'" + c.nome() + "' espera " + s.parametros().size() + " argumento(s), mas recebeu "
                    + tiposArgumentos.size());
            return s.tipo();
        }
        for (int i = 0; i < tiposArgumentos.size(); i++) {
            exigir(s.parametros().get(i), tiposArgumentos.get(i),
                    "argumento " + (i + 1) + " de '" + c.nome() + "'");
        }
        return s.tipo();
    }
}
