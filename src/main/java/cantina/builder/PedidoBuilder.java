package cantina.builder;

import cantina.model.ItemPedido;
import cantina.model.Pedido;
import cantina.model.Pedido.TipoConsumo;
import cantina.model.Produto;

import cantina.model.Cupom;

import java.util.ArrayList;
import java.util.List;

/**
 * Pattern BUILDER.
 *
 * Monta um {@link Pedido} passo a passo. O pedido tem campos obrigatórios
 * (número, cliente, ao menos um item) e opcionais (tipo de consumo,
 * observação e agora o cupom). Em vez de um construtor com muitos parâmetros, cada passo
 * da montagem é um método encadeável, e o {@link #build()} valida tudo
 * antes de criar o objeto.
 *
 * Exemplo:
 * <pre>
 * Pedido pedido = new PedidoBuilder()
 *         .numero(1)
 *         .cliente("Ana")
 *         .paraViagem()
 *         .observacao("sem cebola")
 *         .adicionarItem(xisSalada, 1)
 *         .build();
 * </pre>
 */
public class PedidoBuilder {

    private Integer numero;
    private String cliente;
    private TipoConsumo tipoConsumo = TipoConsumo.LOCAL;
    private String observacao = "";
    private Integer mesa; 
    private final List<ItemPedido> itens = new ArrayList<>();

    private Cupom cupom;


    public PedidoBuilder numero(int numero) {
        this.numero = numero;
        return this;
    }

    public PedidoBuilder cliente(String cliente) {
        this.cliente = cliente;
        return this;
    }

    public PedidoBuilder paraConsumirNoLocal() {
        this.tipoConsumo = TipoConsumo.LOCAL;
        return this;
    }

    public PedidoBuilder paraViagem() {
        this.tipoConsumo = TipoConsumo.VIAGEM;
        return this;
    }

    public PedidoBuilder observacao(String observacao) {
        this.observacao = observacao == null ? "" : observacao.trim();
        return this;
    }

    public PedidoBuilder mesa(int mesa) {
        this.mesa = mesa;
        return this;
    }
    
    public void definirMesa(int mesa) {
        this.mesa = mesa;
    }

    public Integer getMesa() {
        return mesa;
    }

    public PedidoBuilder adicionarItem(Produto produto, int quantidade) {
        this.itens.add(new ItemPedido(produto, quantidade));
        return this;
    }

    // Passo opcional: o pedido ele já é montado com o cupom aplicado
    public PedidoBuilder cupom(Cupom cupom) {
        this.cupom = cupom;
        return this;
    }

    public Pedido build() {
        if (numero == null || numero <= 0) {
            throw new IllegalStateException("O pedido precisa de um número válido.");
        }
        if (cliente == null || cliente.isBlank()) {
            throw new IllegalStateException("O pedido precisa do nome do cliente.");
        }
        if (itens.isEmpty()) {
            throw new IllegalStateException("O pedido precisa de pelo menos um item.");
        }

        if (mesa != null && mesa <= 0) {
            throw new IllegalStateException("A mesa precisa ser um número válido.");
        }

         if (mesa != null && tipoConsumo == TipoConsumo.VIAGEM) {
            throw new IllegalStateException("Pedido para viagem não pode ter mesa.");
        }
        
        Pedido pedido = new Pedido(numero, cliente.trim(), tipoConsumo, observacao, itens);
         if (mesa != null) {
            pedido.definirMesa(mesa);
        }
        if (cupom != null) {
            pedido.aplicarCupom(cupom);
        }
        return pedido;
    }
}
