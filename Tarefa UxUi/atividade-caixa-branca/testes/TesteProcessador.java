import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * Programa de testes repetivel (sem dependencias externas) para ProcessadorPedidos.
 * O MESMO arquivo e compilado contra original/ e contra revisado/.
 * Expectativas = comportamento CORRETO segundo as regras de negocio do README
 * (secao 2); por isso o legado pode falhar em alguns testes - isso e intencional.
 *
 * Uso: java TesteProcessador [arquivo_saida.csv]
 */
public class TesteProcessador {

    static int total = 0, falhas = 0;
    static final List<String> linhas = new ArrayList<>();

    // ---------- test double: especializacao que controla o acrescimo ----------
    static class AcrescimoFixo extends ProcessadorPedidos {
        double valor;
        AcrescimoFixo(double valor) { this.valor = valor; }
        @Override public double calcularAcrescimo(String p, double s, int n) { return valor; }
    }

    // ---------- helpers ----------
    static String d(double v) { return String.format(Locale.ROOT, "%.4f", v); }

    static String acr(String pg, double st, int parc) {
        try {
            return "val=" + d(new ProcessadorPedidos().calcularAcrescimo(pg, st, parc));
        } catch (RuntimeException e) {
            return "EXC:" + e.getClass().getSimpleName();
        }
    }

    static String proc(ProcessadorPedidos p, double[] precos, String pg, boolean vip, int parc, boolean exato) {
        String r;
        try {
            r = "ret=" + p.processar(precos, pg, vip, parc);
        } catch (RuntimeException e) {
            r = "EXC:" + e.getClass().getSimpleName();
        }
        return r + ";ultimo=" + (exato ? Double.toString(p.getUltimoTotal()) : d(p.getUltimoTotal()));
    }

    static String proc(double[] precos, String pg, boolean vip, int parc) {
        return proc(new ProcessadorPedidos(), precos, pg, vip, parc, false);
    }

    static void t(String id, String metodo, String caminho, String entrada, String pre,
                  String esperado, Supplier<String> acao) {
        String obs;
        try { obs = acao.get(); } catch (Throwable e) { obs = "ERRO_NO_TESTE:" + e; }
        boolean ok = esperado.equals(obs);
        total++;
        if (!ok) falhas++;
        String sit = ok ? "PASSOU" : "FALHOU";
        System.out.printf("%-6s %-7s %-8s esperado=[%s] observado=[%s] -> %s%n", id, metodo, caminho, esperado, obs, sit);
        linhas.add(String.join("|", id, metodo, caminho, entrada, pre, esperado, obs, sit));
    }

    public static void main(String[] args) throws Exception {
        final String SEM = "instancia nova (ultimoTotal=0)";

        // ===== calcularAcrescimo (caminhos CA-C1..CA-C4) =====
        t("CT-01", "calcAcr", "CA-C1", "(\"PIX\", 100.0, 1)", SEM, "val=0.0000", () -> acr("PIX", 100.0, 1));
        t("CT-02", "calcAcr", "CA-C3", "(\"CREDITO\", 200.0, 3)", SEM, "val=16.0000", () -> acr("CREDITO", 200.0, 3));
        t("CT-03", "calcAcr", "CA-C4", "(\"CREDITO\", 200.0, 1)", SEM, "val=6.0000", () -> acr("CREDITO", 200.0, 1));
        t("CT-04", "calcAcr", "CA-C3", "(\"CREDITO\", 100.0, 2) limite parcelas>1", SEM, "val=8.0000", () -> acr("CREDITO", 100.0, 2));
        t("CT-05", "calcAcr", "CA-C2", "(\"DEBITO\", 100.0, 1) forma desconhecida", SEM, "EXC:IllegalArgumentException", () -> acr("DEBITO", 100.0, 1));
        t("CT-06", "calcAcr", "CA-C4", "(\"CREDITO\", 100.0, 0) parcelas invalidas", SEM, "EXC:IllegalArgumentException", () -> acr("CREDITO", 100.0, 0));
        t("CT-07", "calcAcr", "excecao no no 2", "(null, 100.0, 1)", SEM, "EXC:IllegalArgumentException", () -> acr(null, 100.0, 1));
        t("CT-08", "calcAcr", "CA-C2 (legado)", "(\"credito\", 100.0, 1) minusculas", SEM, "val=3.0000", () -> acr("credito", 100.0, 1));
        t("CT-09", "calcAcr", "CA-C3", "(\"CREDITO\", -100.0, 2) subtotal negativo", SEM, "EXC:IllegalArgumentException", () -> acr("CREDITO", -100.0, 2));

        // ===== processar (caminhos CP-1..CP-8) =====
        t("CT-10", "processar", "CP-1", "({150}, \"PIX\", vip=true, 1)", SEM,
            "ret=true;ultimo=135.0000", () -> proc(new double[]{150}, "PIX", true, 1));
        t("CT-11", "processar", "CP-2", "({}, \"PIX\", vip=false, 1) pedido vazio", SEM,
            "ret=false;ultimo=0.0000", () -> proc(new double[]{}, "PIX", false, 1));
        t("CT-12", "processar", "CP-3", "({-10}, \"PIX\", vip=false, 1) preco negativo", SEM,
            "EXC:IllegalArgumentException;ultimo=0.0000", () -> proc(new double[]{-10}, "PIX", false, 1));
        t("CT-13", "processar", "CP-4", "({50}, \"CREDITO\", vip=true, 3) VIP abaixo do limite", SEM,
            "ret=true;ultimo=54.0000", () -> proc(new double[]{50}, "CREDITO", true, 3));
        t("CT-14", "processar", "CP-5", "({80,70}, \"CREDITO\", vip=false, 1) 2 iteracoes", SEM,
            "ret=true;ultimo=154.5000", () -> proc(new double[]{80, 70}, "CREDITO", false, 1));
        t("CT-15", "processar", "CP-6", "({50}, null, vip=false, 1) pagamento nulo", SEM,
            "EXC:IllegalArgumentException;ultimo=0.0000", () -> proc(new double[]{50}, null, false, 1));
        t("CT-16", "processar", "CP-7", "(null, \"PIX\", vip=false, 1) precos nulo", SEM,
            "EXC:IllegalArgumentException;ultimo=0.0000", () -> proc(null, "PIX", false, 1));
        t("CT-17", "processar", "CP-8", "({10}, ...) com test double acrescimo=-50", "subclasse AcrescimoFixo(-50)",
            "ret=false;ultimo=0.0000", () -> proc(new AcrescimoFixo(-50), new double[]{10}, "PIX", false, 1, false));

        // ===== limites, precisao e estado =====
        t("CT-18", "processar", "CP-4", "({100}, \"PIX\", vip=true, 1) limite VIP (=100)", SEM,
            "ret=true;ultimo=100.0000", () -> proc(new double[]{100}, "PIX", true, 1));
        t("CT-19", "processar", "CP-1", "({101}, \"PIX\", vip=true, 1) logo acima do limite", SEM,
            "ret=true;ultimo=90.9000", () -> proc(new double[]{101}, "PIX", true, 1));
        t("CT-20", "processar", "CP-5", "({0.1,0.2}, \"PIX\", vip=false, 1) precisao (exato)", SEM,
            "ret=true;ultimo=0.3", () -> proc(new ProcessadorPedidos(), new double[]{0.1, 0.2}, "PIX", false, 1, true));
        t("CT-21", "processar", "CP-1 e CP-6", "1o {150},PIX,vip; 2o {50},null,false,1", "1o pedido aprovado (135,00)",
            "EXC:IllegalArgumentException;ultimo=135.0000", () -> {
                ProcessadorPedidos p = new ProcessadorPedidos();
                proc(p, new double[]{150}, "PIX", true, 1, false);
                return proc(p, new double[]{50}, null, false, 1, false);
            });
        t("CT-22", "processar", "derivado e CP-8", "1o {10} acrescimo 0; 2o {10} acrescimo -50 (stub)", "1o pedido aprovado (10,00)",
            "ret=false;ultimo=10.0000", () -> {
                AcrescimoFixo p = new AcrescimoFixo(0);
                proc(p, new double[]{10}, "PIX", false, 1, false);
                p.valor = -50;
                return proc(p, new double[]{10}, "PIX", false, 1, false);
            });
        t("CT-23", "processar", "CP-3", "({NaN}, \"PIX\", vip=false, 1)", SEM,
            "EXC:IllegalArgumentException;ultimo=0.0000", () -> proc(new double[]{Double.NaN}, "PIX", false, 1));
        t("CT-24", "processar", "derivado", "({+Infinity}, \"PIX\", vip=false, 1)", SEM,
            "EXC:IllegalArgumentException;ultimo=0.0000", () -> proc(new double[]{Double.POSITIVE_INFINITY}, "PIX", false, 1));

        System.out.printf("%nTOTAL=%d  PASSOU=%d  FALHOU=%d%n", total, total - falhas, falhas);
        if (args.length > 0) {
            try (PrintWriter w = new PrintWriter(args[0], StandardCharsets.UTF_8)) {
                for (String l : linhas) w.println(l);
            }
        }
        System.exit(falhas == 0 ? 0 : 1);
    }
}
