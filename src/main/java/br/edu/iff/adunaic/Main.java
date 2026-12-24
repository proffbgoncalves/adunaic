package br.edu.iff.adunaic;

//teve ajuda nesses imports
import br.edu.iff.adunaic.ast.AST;
import br.edu.iff.adunaic.ast.ASTBuilder;
import br.edu.iff.adunaic.ast.ASTPrinter;
import br.edu.iff.adunaic.semantica.AnalisadorSemantico;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.List;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

public final class Main {

    private Main() {}

    public static void main(String[] args) throws IOException {
        String fonte;
        if (args.length > 0) {
            fonte = Files.readString(Path.of(args[0]), StandardCharsets.UTF_8);
        } else {
            try (InputStream stream = Main.class.getResourceAsStream("/avaliacao_aluno.adn")) {
                if (stream == null) {
                    throw new IllegalStateException("Arquivo de exemplo não encontrado.");
                }
                fonte = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            }
        }

        String nfc = Normalizer.normalize(fonte, Normalizer.Form.NFC);
        AdunaicLexer lexer = new AdunaicLexer(CharStreams.fromString(nfc));
        AdunaicParser parser = new AdunaicParser(new CommonTokenStream(lexer));
        AdunaicParser.ProgramContext arvore = parser.program();

        if (parser.getNumberOfSyntaxErrors() > 0) {
            return;
        }

        AST.Programa programa = (AST.Programa) new ASTBuilder().visit(arvore);

        AnalisadorSemantico analisador = new AnalisadorSemantico();
        List<String> erros = analisador.analisar(programa);
        if (!erros.isEmpty()) {
            erros.forEach(System.out::println);
            return;
        }

        ASTPrinter.imprimir(programa, analisador.anotacoes());
    }
}