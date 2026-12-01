package cantina.command;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Pattern COMMAND: invocador.
 *
 * Executa os comandos e controla o histórico para desfazer ou refazer ações.
 * O atendente não sabe o que cada comando faz: ele só chama executar() e desfazer().
 */
public class Atendente {

    private final Deque<Comando> historico = new ArrayDeque<>();
    private final Deque<Comando> desfeitos = new ArrayDeque<>();

    /** Executa o comando; só entra no histórico se não lançar erro. */
    public void executar(Comando comando) {
        comando.executar();
        historico.push(comando);
        desfeitos.clear();
    }

    /** Desfaz o último comando executado. Retorna o comando desfeito. */
    public Comando desfazerUltimo() {
        if (historico.isEmpty()) {
            throw new IllegalStateException("Não há ações para desfazer.");
        }
        Comando comando = historico.peek();
        comando.desfazer();
        historico.pop();
        desfeitos.push(comando);
        return comando;
    }

    /** Refaz a última ação desfeita. Retorna o comando refeito. */
    public Comando refazerUltimo() {
        if (desfeitos.isEmpty()) {
            throw new IllegalStateException("Não há ações para refazer");
        }
        Comando comando = desfeitos.peek();
        comando.executar();
        desfeitos.pop();
        historico.push(comando);
        return comando;
    }

    /** Histórico do mais antigo para o mais recente. */
    public List<String> historico() {
        List<String> descricoes = new ArrayList<>();
        historico.descendingIterator().forEachRemaining(c -> descricoes.add(c.descricao()));
        return descricoes;
    }
}
