package br.edu.iff.adunaic.ast;

import java.lang.reflect.RecordComponent;
import java.util.List;
import java.util.Optional;

public class ASTPrinter {

    public static void imprimir(AST.No no) {
        imprimir(no, "", "");
    }

    // Percorre os campos de cada record, entrando em listas e Optional
    private static void imprimir(Object valor, String rotulo, String recuo) {
        if (valor instanceof Optional<?> opcional) {
            if (opcional.isPresent()) {
                imprimir(opcional.get(), rotulo, recuo);
            }
        } else if (valor instanceof List<?> lista) {
            for (Object item : lista) {
                imprimir(item, rotulo, recuo);
            }
        } else if (valor instanceof AST.No no) {
            System.out.println(recuo + rotulo + no.getClass().getSimpleName());
            for (RecordComponent campo : no.getClass().getRecordComponents()) {
                imprimir(ler(campo, no), campo.getName() + ": ", recuo + "  ");
            }
        } else if (valor != null) {
            System.out.println(recuo + rotulo + valor);
        }
    }

    private static Object ler(RecordComponent campo, Object alvo) {
        try {
            return campo.getAccessor().invoke(alvo);
        } catch (ReflectiveOperationException erro) {
            throw new IllegalStateException(erro);
        }
    }
}
