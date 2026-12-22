package br.edu.iff.adunaic.ast;

import br.edu.iff.adunaic.AdunaicParser;
import br.edu.iff.adunaic.AdunaicParserBaseVisitor;
import br.edu.iff.adunaic.ast.AST.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

public class ASTBuilder extends AdunaicParserBaseVisitor<No> {

    // Ajudantes: visitam um contexto e garantem a categoria do objeto devolvido
    private <T> T no(ParseTree ctx, Class<T> classe) {
        return classe.cast(visit(ctx));
    }

    private Expressao expr(ParseTree ctx) {
        return no(ctx, Expressao.class);
    }

    private Bloco bloco(ParseTree ctx) {
        return no(ctx, Bloco.class);
    }

    private Tipo tipo(ParseTree ctx) {
        return no(ctx, Tipo.class);
    }

    private List<Expressao> expressoes(List<AdunaicParser.ExpressaoContext> itens) {
        List<Expressao> resultados = new ArrayList<>();
        for (var item : itens) {
            resultados.add(expr(item));
        }
        return resultados;
    }

    private List<Expressao> argumentos(AdunaicParser.ListaArgumentosContext ctx) {
        if (ctx == null) {
            return List.of();
        }
        return expressoes(ctx.expressao());
    }

    private List<Parametro> parametros(AdunaicParser.ListaParametrosContext ctx) {
        List<Parametro> resultados = new ArrayList<>();
        if (ctx != null) {
            for (var p : ctx.parametro()) {
                resultados.add(no(p, Parametro.class));
            }
        }
        return resultados;
    }

    private Literal literal(Token token) {
        String categoria = AdunaicParser.VOCABULARY.getSymbolicName(token.getType());
        return new Literal(categoria, token.getText());
    }

    // Programa e declarações
    @Override
    public No visitProgram(AdunaicParser.ProgramContext ctx) {
        List<Declaracao> declaracoes = new ArrayList<>();
        for (var d : ctx.declaracao()) {
            declaracoes.add(no(d, Declaracao.class));
        }
        return new Programa(ctx.declaracaoModulo().ID().getText(), declaracoes,
                bloco(ctx.blocoMain().bloco()));
    }

    @Override
    public No visitDeclaracao(AdunaicParser.DeclaracaoContext ctx) {
        return visit(ctx.getChild(0));
    }

    @Override
    public No visitDeclaracaoConstante(AdunaicParser.DeclaracaoConstanteContext ctx) {
        return new Constante(ctx.ID().getText(), tipo(ctx.tipo()), expr(ctx.expressao()));
    }

    @Override
    public No visitDeclaracaoVariavel(AdunaicParser.DeclaracaoVariavelContext ctx) {
        Optional<Expressao> inicializador = Optional.empty();
        if (ctx.expressao() != null) {
            inicializador = Optional.of(expr(ctx.expressao()));
        }
        return new Variavel(ctx.ID().getText(), tipo(ctx.tipo()), inicializador);
    }

    @Override
    public No visitDeclaracaoStruct(AdunaicParser.DeclaracaoStructContext ctx) {
        List<Campo> campos = new ArrayList<>();
        for (var c : ctx.campoStruct()) {
            campos.add(no(c, Campo.class));
        }
        return new Estrutura(ctx.ID().getText(), campos);
    }

    @Override
    public No visitCampoStruct(AdunaicParser.CampoStructContext ctx) {
        return new Campo(ctx.ID().getText(), tipo(ctx.tipo()));
    }

    @Override
    public No visitDeclaracaoFuncao(AdunaicParser.DeclaracaoFuncaoContext ctx) {
        return new Funcao(ctx.ID().getText(), parametros(ctx.listaParametros()),
                tipo(ctx.tipo()), bloco(ctx.bloco()));
    }

    @Override
    public No visitDeclaracaoProcedimento(AdunaicParser.DeclaracaoProcedimentoContext ctx) {
        return new Procedimento(ctx.ID().getText(), parametros(ctx.listaParametros()),
                bloco(ctx.bloco()));
    }

    @Override
    public No visitParametro(AdunaicParser.ParametroContext ctx) {
        return new Parametro(ctx.ID().getText(), tipo(ctx.tipo()));
    }

    @Override
    public No visitTipo(AdunaicParser.TipoContext ctx) {
        List<String> tamanhos = new ArrayList<>();
        if (ctx.tipoVetor() != null) {
            tamanhos.add(ctx.tipoVetor().INT_LITERAL().getText());
            return new Tipo(ctx.tipoVetor().tipoBase().getText(), tamanhos);
        }
        if (ctx.tipoMatriz() != null) {
            for (TerminalNode n : ctx.tipoMatriz().INT_LITERAL()) {
                tamanhos.add(n.getText());
            }
            return new Tipo(ctx.tipoMatriz().tipoBase().getText(), tamanhos);
        }
        return new Tipo(ctx.tipoBase().getText(), tamanhos);
    }

    // Comandos
    @Override
    public No visitBlocoMain(AdunaicParser.BlocoMainContext ctx) {
        return visit(ctx.bloco());
    }

    @Override
    public No visitBloco(AdunaicParser.BlocoContext ctx) {
        List<Comando> comandos = new ArrayList<>();
        for (var c : ctx.comando()) {
            comandos.add(no(c, Comando.class));
        }
        return new Bloco(comandos);
    }

    @Override
    public No visitComando(AdunaicParser.ComandoContext ctx) {
        return visit(ctx.getChild(0));
    }

    @Override
    public No visitComandoAtribuicao(AdunaicParser.ComandoAtribuicaoContext ctx) {
        return new Atribuicao(no(ctx.referencia(), Referencia.class), expr(ctx.expressao()));
    }

    @Override
    public No visitComandoChamada(AdunaicParser.ComandoChamadaContext ctx) {
        return new ChamadaComando(no(ctx.chamadaFuncao(), Chamada.class));
    }

    @Override
    public No visitComandoRead(AdunaicParser.ComandoReadContext ctx) {
        return new Leitura(no(ctx.referencia(), Referencia.class));
    }

    @Override
    public No visitComandoPrint(AdunaicParser.ComandoPrintContext ctx) {
        return new Impressao(argumentos(ctx.listaArgumentos()));
    }

    @Override
    public No visitComandoIF(AdunaicParser.ComandoIFContext ctx) {
        Optional<Comando> senao = Optional.empty();
        if (ctx.comandoIF() != null) {
            senao = Optional.of(no(ctx.comandoIF(), Comando.class));
        } else if (ctx.bloco().size() == 2) {
            senao = Optional.of(bloco(ctx.bloco(1)));
        }
        return new Se(expr(ctx.expressao()), bloco(ctx.bloco(0)), senao);
    }

    @Override
    public No visitComandoSwitch(AdunaicParser.ComandoSwitchContext ctx) {
        List<Caso> casos = new ArrayList<>();
        for (var c : ctx.switchCase()) {
            casos.add(no(c, Caso.class));
        }
        Optional<Bloco> padrao = Optional.empty();
        if (ctx.switchDefault() != null) {
            padrao = Optional.of(bloco(ctx.switchDefault().bloco()));
        }
        return new Selecao(expr(ctx.expressao()), casos, padrao);
    }

    @Override
    public No visitSwitchCase(AdunaicParser.SwitchCaseContext ctx) {
        return new Caso(literal(ctx.literalCase().getStart()), bloco(ctx.bloco()));
    }

    @Override
    public No visitComandoWhile(AdunaicParser.ComandoWhileContext ctx) {
        return new Enquanto(expr(ctx.expressao()), bloco(ctx.bloco()));
    }

    @Override
    public No visitComandoFor(AdunaicParser.ComandoForContext ctx) {
        Optional<Expressao> passo = Optional.empty();
        if (ctx.expressao().size() == 3) {
            passo = Optional.of(expr(ctx.expressao(2)));
        }
        return new Para(ctx.ID().getText(), expr(ctx.expressao(0)), expr(ctx.expressao(1)),
                passo, bloco(ctx.bloco()));
    }

    @Override
    public No visitComandoRepeat(AdunaicParser.ComandoRepeatContext ctx) {
        return new Repita(bloco(ctx.bloco()), expr(ctx.expressao()));
    }

    @Override
    public No visitComandoBreak(AdunaicParser.ComandoBreakContext ctx) {
        return new Pare();
    }

    @Override
    public No visitComandoContinue(AdunaicParser.ComandoContinueContext ctx) {
        return new AST.Continue();
    }

    @Override
    public No visitComandoReturn(AdunaicParser.ComandoReturnContext ctx) {
        Optional<Expressao> valor = Optional.empty();
        if (ctx.expressao() != null) {
            valor = Optional.of(expr(ctx.expressao()));
        }
        return new Retorno(valor);
    }

    // Expressões 

    // Essa parte aqui é complexa, pedi ajuda:
    // Cada nível da gramática alterna operando e operador: o operador
    // de índice i fica entre o filho i-1 e o filho i+1.
    private Expressao dobra(ParserRuleContext ctx) {
        Expressao acumulada = expr(ctx.getChild(0));
        for (int i = 1; i < ctx.getChildCount(); i += 2) {
            String operador = ctx.getChild(i).getText();
            acumulada = new Binaria(operador, acumulada, expr(ctx.getChild(i + 1)));
        }
        return acumulada;
    }

    @Override
    public No visitExpressao(AdunaicParser.ExpressaoContext ctx) {
        return visit(ctx.getChild(0));
    }

    @Override
    public No visitExpressaoOU(AdunaicParser.ExpressaoOUContext ctx) {
        return dobra(ctx);
    }

    @Override
    public No visitExpressaoE(AdunaicParser.ExpressaoEContext ctx) {
        return dobra(ctx);
    }

    @Override
    public No visitExpressaoIgualdade(AdunaicParser.ExpressaoIgualdadeContext ctx) {
        return dobra(ctx);
    }

    @Override
    public No visitExpressaoRelacional(AdunaicParser.ExpressaoRelacionalContext ctx) {
        return dobra(ctx);
    }

    @Override
    public No visitExpressaoAditiva(AdunaicParser.ExpressaoAditivaContext ctx) {
        return dobra(ctx);
    }

    @Override
    public No visitExpressaoMultiplicativa(AdunaicParser.ExpressaoMultiplicativaContext ctx) {
        return dobra(ctx);
    }

    @Override
    public No visitExpressaoUnaria(AdunaicParser.ExpressaoUnariaContext ctx) {
        if (ctx.expressaoPrimaria() != null) {
            return visit(ctx.expressaoPrimaria());
        }
        return new Unaria(ctx.getChild(0).getText(), expr(ctx.expressaoUnaria()));
    }

    @Override
    public No visitExpressaoPrimaria(AdunaicParser.ExpressaoPrimariaContext ctx) {
        if (ctx.literal() != null) {
            return visit(ctx.literal());
        }
        if (ctx.chamadaFuncao() != null) {
            return visit(ctx.chamadaFuncao());
        }
        if (ctx.referencia() != null) {
            return visit(ctx.referencia());
        }
        return visit(ctx.expressao());
    }

    @Override
    public No visitLiteral(AdunaicParser.LiteralContext ctx) {
        return literal(ctx.getStart());
    }

    @Override
    public No visitChamadaFuncao(AdunaicParser.ChamadaFuncaoContext ctx) {
        return new Chamada(ctx.ID().getText(), argumentos(ctx.listaArgumentos()));
    }

    @Override
    public No visitReferencia(AdunaicParser.ReferenciaContext ctx) {
        List<String> campos = new ArrayList<>();
        for (int i = 1; i < ctx.ID().size(); i++) {
            campos.add(ctx.ID(i).getText());
        }
        return new Referencia(ctx.ID(0).getText(), campos, expressoes(ctx.expressao()));
    }
}
