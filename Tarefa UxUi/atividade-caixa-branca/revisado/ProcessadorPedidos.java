import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Processa pedidos: soma os precos, aplica desconto VIP, calcula o acrescimo da
 * forma de pagamento e registra o total do ultimo pedido APROVADO.
 *
 * <p>Regras de negocio (extraidas do codigo legado e explicitadas aqui):
 * <ul>
 *   <li>PIX: sem acrescimo.</li>
 *   <li>CREDITO a vista (1 parcela): acrescimo de 3% sobre o subtotal.</li>
 *   <li>CREDITO parcelado (2 ou mais parcelas): acrescimo de 8% sobre o subtotal.</li>
 *   <li>Cliente VIP com subtotal estritamente maior que 100,00: desconto de 10%,
 *       aplicado ANTES do acrescimo.</li>
 *   <li>Valores monetarios sao calculados com {@link BigDecimal} e arredondados
 *       para 2 casas (HALF_UP).</li>
 * </ul>
 *
 * <p>Contrato de erros: entradas invalidas lancam {@link IllegalArgumentException};
 * nenhuma excecao e engolida. Um pedido valido, porem nao aprovavel (sem itens ou
 * total negativo), retorna {@code false}. Em qualquer falha o estado da instancia
 * nao e alterado.
 *
 * <p>Thread-safety: os metodos publicos que leem/gravam estado sao
 * {@code synchronized}.
 */
public class ProcessadorPedidos {

    /** Desconto VIP so se aplica a subtotais estritamente maiores que este valor. */
    static final BigDecimal LIMITE_DESCONTO_VIP = new BigDecimal("100");
    /** Fator do desconto VIP (10% de desconto = paga 90%). */
    static final BigDecimal FATOR_DESCONTO_VIP = new BigDecimal("0.90");
    /** Taxa do credito a vista (1 parcela). */
    static final BigDecimal TAXA_CREDITO_A_VISTA = new BigDecimal("0.03");
    /** Taxa do credito parcelado (2 ou mais parcelas). */
    static final BigDecimal TAXA_CREDITO_PARCELADO = new BigDecimal("0.08");
    private static final int CASAS = 2;

    /** Total do ultimo pedido aprovado (0 se nenhum foi aprovado ainda). */
    private double ultimoTotal = 0;

    /**
     * Calcula o acrescimo da forma de pagamento sobre o subtotal.
     *
     * @param pagamento forma de pagamento: "PIX" ou "CREDITO" (sem diferenciar
     *                  maiusculas/minusculas e ignorando espacos nas pontas)
     * @param subtotal  valor base; deve ser finito e &gt;= 0
     * @param parcelas  numero de parcelas; deve ser &gt;= 1
     * @return acrescimo arredondado para 2 casas
     * @throws IllegalArgumentException se pagamento for nulo/desconhecido,
     *                                  subtotal for invalido ou parcelas &lt; 1
     */
    public double calcularAcrescimo(String pagamento, double subtotal, int parcelas) {
        validarValor(subtotal, "subtotal");
        if (parcelas < 1) {
            throw new IllegalArgumentException("parcelas deve ser >= 1: " + parcelas);
        }
        BigDecimal taxa;
        switch (normalizar(pagamento)) {
            case "PIX":
                taxa = BigDecimal.ZERO;
                break;
            case "CREDITO":
                taxa = parcelas > 1 ? TAXA_CREDITO_PARCELADO : TAXA_CREDITO_A_VISTA;
                break;
            default:
                throw new IllegalArgumentException("forma de pagamento desconhecida: " + pagamento);
        }
        return BigDecimal.valueOf(subtotal).multiply(taxa)
                .setScale(CASAS, RoundingMode.HALF_UP).doubleValue();
    }

    /**
     * Processa um pedido.
     *
     * @param precos   precos dos itens; nao nulo, cada preco finito e &gt;= 0
     * @param pagamento forma de pagamento (ver {@link #calcularAcrescimo})
     * @param vip      se o cliente e VIP
     * @param parcelas numero de parcelas (&gt;= 1)
     * @return {@code true} se ESTE pedido foi aprovado; {@code false} se nao
     *         pode ser aprovado (sem itens ou total negativo)
     * @throws IllegalArgumentException se alguma entrada for invalida
     */
    public synchronized boolean processar(double[] precos, String pagamento, boolean vip, int parcelas) {
        if (precos == null) {
            throw new IllegalArgumentException("precos nao pode ser nulo");
        }
        if (precos.length == 0) {
            return false; // pedido sem itens nunca e aprovado
        }
        BigDecimal subtotal = somarPrecos(precos);
        if (vip && subtotal.compareTo(LIMITE_DESCONTO_VIP) > 0) {
            subtotal = subtotal.multiply(FATOR_DESCONTO_VIP).setScale(CASAS, RoundingMode.HALF_UP);
        }
        BigDecimal acrescimo = BigDecimal.valueOf(calcularAcrescimo(pagamento, subtotal.doubleValue(), parcelas));
        BigDecimal total = subtotal.add(acrescimo);
        if (total.signum() < 0) {
            return false; // defesa: especializacoes que devolvam acrescimo negativo
        }
        ultimoTotal = total.setScale(CASAS, RoundingMode.HALF_UP).doubleValue();
        return true;
    }

    /** @return total do ultimo pedido aprovado (0 se nenhum). */
    public synchronized double getUltimoTotal() {
        return ultimoTotal;
    }

    private static BigDecimal somarPrecos(double[] precos) {
        BigDecimal soma = BigDecimal.ZERO;
        for (double preco : precos) {
            validarValor(preco, "preco");
            soma = soma.add(BigDecimal.valueOf(preco));
        }
        return soma;
    }

    private static void validarValor(double valor, String nome) {
        if (Double.isNaN(valor) || Double.isInfinite(valor) || valor < 0) {
            throw new IllegalArgumentException(nome + " invalido (deve ser finito e >= 0): " + valor);
        }
    }

    private static String normalizar(String pagamento) {
        if (pagamento == null) {
            throw new IllegalArgumentException("pagamento nao pode ser nulo");
        }
        return pagamento.trim().toUpperCase(Locale.ROOT);
    }
}
