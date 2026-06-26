import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final long JANELA_MINUTOS = 5;

    public static void main(String[] args) {
        List<Pedido> pedidos = List.of(
                new Pedido("1", "123", 100.0, "2024-06-01T10:00:00"),
                new Pedido("2", "123", 100.0, "2024-06-01T10:03:00"), // duplicado  (3 min após o #1)
                new Pedido("3", "123", 100.0, "2024-06-01T10:10:00"), // único      (10 min após o #1)
                new Pedido("4", "456", 200.0, "2024-06-01T10:00:00")  // único      (cliente diferente)
        );

        List<Pedido> unicos = deduplicatePedido(pedidos);

        System.out.println("Pedidos únicos (" + unicos.size() + "):");
        unicos.forEach(p -> System.out.printf(
                "  id=%-3s | cliente=%-4s | valor=%-7.1f | data=%s%n",
                p.idPedido(), p.idCliente(), p.valorPedido(), p.dataPedido()
        ));
    }

    /**
     * Complexidade:
     *   Tempo  → O(n)  — percorre a lista uma única vez; HashMap.get/put são O(1) amortizado
     *   Espaço → O(k)  — k = pares únicos (idCliente, valorPedido) armazenados no mapa
     *
     * Antes (nested loops):
     *   Tempo  → O(n²) — cada elemento comparado com todos os seguintes
     */
    public static List<Pedido> deduplicatePedido(List<Pedido> pedidos) {
        // chave: "idCliente_valorPedido"  →  timestamp do último pedido aceito para essa chave
        Map<String, LocalDateTime> ultimoAceito = new HashMap<>();
        List<Pedido> unicos = new ArrayList<>();

        for (Pedido pedido : pedidos) {                                      // O(n)
            String chave = pedido.idCliente() + "_" + pedido.valorPedido();  // O(1)
            LocalDateTime dataAtual = LocalDateTime.parse(pedido.dataPedido(), FORMATTER); // O(1)

            LocalDateTime ultimaData = ultimoAceito.get(chave);              // O(1) amortizado

            boolean isDuplicado = ultimaData != null
                    && Duration.between(ultimaData, dataAtual).abs().toMinutes() < JANELA_MINUTOS;

            if (!isDuplicado) {
                unicos.add(pedido);
                ultimoAceito.put(chave, dataAtual);                          // O(1) amortizado
            }
        }

        return unicos;
    }
}




