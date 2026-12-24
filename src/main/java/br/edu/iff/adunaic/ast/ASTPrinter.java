package br.edu.iff.adunaic.ast;

import br.edu.iff.adunaic.semantica.Anotacoes;
import br.edu.iff.adunaic.semantica.Simbolo;
import java.lang.reflect.RecordComponent;
import java.util.List;
import java.util.Optional;

public class ASTPrinter {

    public static void imprimir(AST.No no) {
        imprimir(no, null);
    }

    // CntrlC ContrlV
    public static void imprimir(AST.No no, Anotacoes anotacoes) {
        imprimir(no, "", "", anotacoes);
    }

    private static void imprimir(Object valor, String rotulo, String recuo, Anotacoes anotacoes) {
        if (valor instanceof Optional<?> opcional) {
            if (opcional.isPresent()) {
                imprimir(opcional.get(), rotulo, recuo, anotacoes);
            }
        } else if (valor instanceof List<?> lista) {
            for (Object item : lista) {
                imprimir(item, rotulo, recuo, anotacoes);
            }
        } else if (valor instanceof AST.No no) {
            System.out.println(recuo + rotulo + no.getClass().getSimpleName() + notas(no, anotacoes));
            for (RecordComponent campo : no.getClass().getRecordComponents()) {
                imprimir(ler(campo, no), campo.getName() + ": ", recuo + "  ", anotacoes);
            }
        } else if (valor != null) {
            System.out.println(recuo + rotulo + valor);
        }
    }

    private static String notas(AST.No no, Anotacoes anotacoes) {
        if (anotacoes == null) {
            return "";
        }
        String texto = "";
        if (no instanceof AST.Expressao e && anotacoes.tipo(e) != null) {
            texto += "  : " + anotacoes.tipo(e);
        }
        Simbolo simbolo = anotacoes.simbolo(no);
        if (simbolo != null) {
            texto += "  -> " + simbolo.categoria().name().toLowerCase();
        }
        return texto;
    }

    private static Object ler(RecordComponent campo, Object alvo) {
        try {
            return campo.getAccessor().invoke(alvo);
        } catch (ReflectiveOperationException erro) {
            throw new IllegalStateException(erro);
        }
    }
}
