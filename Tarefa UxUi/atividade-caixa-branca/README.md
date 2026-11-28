# Atividade de Caixa Branca - Cenário 3: Processamento de Pedidos

> **Aluno:** Luan Gomes Marques · **RA:** 251501 · **Disciplina:** UX/UI e Testes de Software
> **Modalidade:** individual · **Linguagem:** Java · **Classe analisada:** `ProcessadorPedidos`

## 1. Introdução e identificação do cenário

O cenário atribuído é o **Cenário 3 (processamento de pedidos)**. A classe `ProcessadorPedidos` possui dois métodos principais, que são o objeto dos grafos de fluxo de controle, conforme o item 3.2 do enunciado:

- `calcularAcrescimo(String pagamento, double subtotal, int parcelas)`: acréscimo conforme a forma de pagamento (PIX, CREDITO);
- `processar(double[] precos, String pagamento, boolean vip, int parcelas)`: soma os preços, aplica desconto VIP, chama `calcularAcrescimo`, registra o total e retorna a aprovação.

O método `getUltimoTotal()` não recebe grafo (item 3.2).

**Interação entre os métodos:** `processar` chama `calcularAcrescimo` na linha 36 (nó 10 do grafo de `processar`). Uma exceção lançada por `calcularAcrescimo` (ex.: `pagamento == null`) propaga até o `catch` de `processar` (aresta excepcional 10→13). A interação foi estudada no fluxo, nos caminhos CP-6 e CP-8 e nos testes CT-15, CT-17, CT-21 e CT-22.

**Transcrição do código-base.** O código foi transcrito da imagem do enunciado, com a numeração de linhas preservada. A linha 1 não aparece na imagem e foi preenchida com um comentário em `original/ProcessadorPedidos.java`, sem alterar nenhuma outra linha. Todas as referências `l.N` deste relatório usam essa numeração.

### Estrutura do repositório

```
atividade-caixa-branca/
├── original/ProcessadorPedidos.java   # código-base sem alterações
├── revisado/ProcessadorPedidos.java   # versão corrigida e documentada
├── testes/
│   ├── TesteProcessador.java          # programa de testes repetível (24 casos)
│   └── executar_testes.sh             # compila e executa contra original e revisado
├── diagramas/                         # grafos (.dot fonte, .png, .svg) e verificacao_caminhos.py
├── evidencias/                        # saídas de terminal, CSVs, medição de complexidade
├── PLANO_DE_TESTE.xlsx                # modelo da disciplina; somente a aba CAIXA BRANCA (ESTÁTICO) preenchida
└── README.md                          # este relatório
```

## 2. Instruções de execução

**Requisito:** JDK 11 ou superior (`javac` e `java`). Não há dependências externas (sem JUnit/Maven).

**Executar tudo (original e revisado), a partir da raiz do repositório:**

```bash
sh testes/executar_testes.sh
```

**Executar somente a versão corrigida e seus testes:**

```bash
mkdir -p build/revisado
javac -encoding UTF-8 -d build/revisado revisado/ProcessadorPedidos.java testes/TesteProcessador.java
java -Dfile.encoding=UTF-8 -cp build/revisado TesteProcessador
```

**Executar o legado (as falhas esperadas):** troque `revisado` por `original` nos comandos acima.

**Verificar V(G) e independência dos caminhos:** `python3 diagramas/verificar_caminhos.py` (requer `numpy`).

O mesmo arquivo de teste é compilado contra as duas versões, porque as duas expõem a mesma API pública. Cada linha impressa traz `esperado`, `observado` e `PASSOU/FALHOU`, e o programa também grava um CSV.

### Regras de negócio assumidas (base dos resultados esperados)

O enunciado não traz especificação funcional. As regras abaixo foram **extraídas do próprio código legado** e dos seus valores explícitos, e todo "resultado esperado" da matriz se apoia nelas:

| Regra | Origem |
|---|---|
| PIX: acréscimo 0 | l.9-11 |
| CREDITO com `parcelas > 1`: 8% sobre o subtotal; caso contrário (à vista): 3% | l.13-17 |
| VIP com `subtotal > 100` (estrito): 10% de desconto, antes do acréscimo | l.33-36 |
| Total aprovado é registrado em `ultimoTotal` | l.37-39 |

**Decisões de projeto minhas** (não existem no legado e são justificadas na seção 8): preço negativo, `NaN`/`Infinity`, parâmetro nulo, forma de pagamento desconhecida e `parcelas < 1` são entradas inválidas e lançam `IllegalArgumentException`. Pedido sem itens é rejeitado (`false`). O retorno `true` significa que **este** pedido foi aprovado.

## 3. Análise estática (Etapa 1)

A análise está registrada na planilha **[`PLANO_DE_TESTE.xlsx`](PLANO_DE_TESTE.xlsx)**, aba *CAIXA BRANCA (ESTÁTICO)* (única aba preenchida; as demais abas do modelo foram mantidas intactas). A aba segue o **modelo da disciplina**: checklist com os 8 itens-padrão e status SIM/NÃO (SIM = conforme, azul; NÃO = não conforme, vermelho), com *artefato com erro* e *correções*, acrescido de 10 itens adicionais no mesmo formato. Como o enunciado exige também categoria, severidade **com justificativa** e risco, acrescentei as colunas **CATEGORIA, SEVERIDADE E JUSTIFICATIVA, RISCO/CONSEQUÊNCIA e REF. README**, sem alterar as colunas originais. A coluna REF. README liga cada linha às ocorrências **EST-xx** abaixo. Foram registradas **23 ocorrências** (EST-01 a EST-23): 2 críticas, 5 altas, 9 médias e 7 baixas. Resumo:

| ID | Local | Categoria | Severidade | Ocorrência (resumo) |
|---|---|---|---|---|
| EST-01 | processar, l.41-43 | Tratamento de exceções | Crítica | catch genérico vazio engole qualquer RuntimeException |
| EST-02 | processar, l.4, l.39, l.44 | Falha lógica / estado dos atributos | Crítica | `aprovado` obsoleto: pedido inválido retorna true após um aprovado |
| EST-03 | processar, l.28 | Validação de entrada | Alta | `precos` nulo gera NPE engolido |
| EST-04 | calcularAcrescimo, l.8 | Validação de entrada | Alta | `pagamento` nulo gera NPE no switch |
| EST-05 | processar, l.29-31 | Falha lógica / validação de entrada | Alta | preços negativos são ignorados silenciosamente |
| EST-06 | processar, l.25-44 (laço l.28 com 0 iterações) | Condições de borda / retorno | Alta | pedido vazio é aprovado (total 0) |
| EST-07 | calcularAcrescimo, l.19-20 | Falha lógica | Alta | forma desconhecida → acréscimo 0 sem erro |
| EST-08 | processar, l.29-30 | Condições de borda | Média | NaN ignorado; Infinity aprovado |
| EST-09 | processar, l.37 | Redundância / código morto | Média | `total >= 0` sempre verdadeiro (ramo morto) |
| EST-10 | calcularAcrescimo, l.9 e l.12 | Boas práticas / falha lógica | Média | comparação case-sensitive e strings mágicas |
| EST-11 | calcularAcrescimo, l.13 | Validação de entrada / borda | Média | parcelas ≤ 0 aceitas |
| EST-12 | calcularAcrescimo, l.6-23 | Validação de entrada | Média | subtotal negativo gera acréscimo negativo |
| EST-13 | processar/calcularAcrescimo, tipo double (l.6, l.25, l.34-36) | Boas práticas (precisão numérica) | Média | double para dinheiro (0.1+0.2) |
| EST-14 | Classe, l.3-4, l.38-39, l.47-49 | Concorrência / estado | Média | estado mutável sem sincronização |
| EST-15 | processar, l.42 | Documentação | Média | comentário contradiz o comportamento real |
| EST-16 | Classe (visão geral); processar, l.25-44 | Segurança | Média | confiança total em dados do chamador (preço, vip) |
| EST-17 | calcularAcrescimo l.14, l.16; processar l.33-34 | Legibilidade / manutenção | Baixa | números mágicos 0.08/0.03/0.90/100 |
| EST-18 | calcularAcrescimo, l.7, l.10, l.20 | Redundância | Baixa | atribuições redundantes acrescimo = 0 |
| EST-19 | processar, l.25-44 | Organização / responsabilidades | Baixa | processar mistura soma, desconto, acréscimo e estado |
| EST-20 | processar, l.33 | Documentação / regra de negócio | Baixa | regra VIP/limite estrito implícita |
| EST-21 | Classe (l.2) e métodos (l.6, l.25, l.47) | Documentação | Baixa | sem documentação de contrato |
| EST-22 | processar, l.28-32 | Legibilidade | Baixa | for indexado desnecessário |
| EST-23 | getUltimoTotal, l.47-49 | Retornos / estado | Baixa | semântica ambígua de getUltimoTotal |

### Discussão por tópico exigido (com o trecho que sustenta cada conclusão)

- **Documentação, nomenclatura, organização, legibilidade e responsabilidades.** Os nomes são razoáveis (`calcularAcrescimo`, `ultimoTotal`), porém não há nenhum Javadoc nem contrato (EST-21). O comentário da l.42, `// Exceção ignorada; o estado anterior é preservado.`, é **enganoso**: o estado é preservado, mas `return aprovado;` (l.44) devolve o `aprovado` antigo (EST-15). `processar` mistura soma, desconto, acréscimo, mutação de estado e tratamento de erro (EST-19). Há números mágicos `0.08`, `0.03`, `0.90` e `100` (EST-17), atribuições redundantes `acrescimo = 0` nas l.7, l.10 e l.20 (EST-18) e `for` indexado desnecessário (EST-22).
- **Validação de entrada, estado dos atributos, condições de borda e retornos.** Não há validação alguma: `precos.length` (l.28) e `switch (pagamento)` (l.8) falham com `null` (EST-03, EST-04). Preços negativos são descartados em silêncio por `if (precos[i] >= 0)` (l.29; EST-05). Array vazio resulta em total 0 **aprovado** (EST-06). `NaN` é ignorado e `Infinity` é aprovado (EST-08). `parcelas <= 0` e `subtotal < 0` são aceitos (EST-11, EST-12). No estado, `aprovado` (l.4) nunca volta a `false`, e `return aprovado` (l.44) responde sobre um pedido anterior (EST-02). A condição `total >= 0` (l.37) é sempre verdadeira (EST-09).
- **Recursos externos e tratamento de exceções.** O código não abre arquivos, conexões nem sockets, então o fechamento de recursos **não se aplica**. O tratamento de exceções é o pior ponto: `catch (RuntimeException e) { }` (l.41-43) engole qualquer erro (EST-01).
- **Segurança, falhas lógicas, redundâncias e boas práticas.** Segurança: o cálculo confia em `precos`, `vip` e `pagamento` do chamador, sem fronteira de confiança (EST-16). Falhas lógicas: `default: acrescimo = 0;` (l.19-20) isenta de taxa qualquer forma desconhecida, e `"credito"` em minúsculas também (EST-07, EST-10). Boas práticas: `double` para dinheiro (EST-13) e estado mutável sem sincronização (EST-14).

## 4. Grafos de fluxo de controle (Etapa 2)

Os grafos foram calculados sobre o **código original**, antes das correções (item 3.1). Fontes: `diagramas/*.dot` (Graphviz); geração do desenho de `processar`: `diagramas/gerar_grafo_processar.py`.

### 4.1 Convenções adotadas

- **Nós:** um nó por instrução sequencial relevante ou por decisão. Nó de **entrada** em verde, nó de **saída** em vermelho, nó do **catch** em lilás, decisões em losango.
- **Decisões:** `if`, `for` (nó de condição `i < precos.length`, com nós separados para inicialização e incremento) e `switch`. O término do laço é a aresta F do nó 3.
- **Condição composta `vip && subtotal > 100`** (l.33): por **curto-circuito**, foi decomposta em **dois nós de decisão** (7: `vip`; 8: `subtotal > 100`). Se fosse modelada como um só predicado, V(G) de `processar` cairia em 1.
- **`switch`:** o nó 2 tem três saídas (`"PIX"`, `"CREDITO"`, `default`), ou seja, **n-1 = 2 predicados binários equivalentes**. Cada `break` (l.11 e l.18) é uma aresta direta ao nó de saída (9), e o `default`, último rótulo, sai naturalmente para o nó 9. `break` e `return` entram na topologia.
- **Exceções modeladas** (aresta tracejada vermelha): em `processar`, apenas as duas **NullPointerException** possíveis, ambas capturadas pelo `catch (RuntimeException)` e ambas fazendo `processar` retornar `aprovado` sem sinalizar o erro:
  - **3→13**: `precos == null` ao avaliar `precos.length` (l.28);
  - **10→13**: `pagamento == null` dentro de `calcularAcrescimo` (l.36, `switch (pagamento)` da l.8).

  Outras exceções não foram modeladas porque não podem ocorrer: acesso `precos[i]` (índice sempre válido, `i < length`) e aritmética `double` (não lança exceção).
- **`calcularAcrescimo` não tem try/catch:** o NPE por `pagamento == null` **propaga** ao chamador e **não é aresta do seu grafo**. É coberto pelo teste CT-07 e, em `processar`, pela aresta 10→13.
- **P = 1** em ambos (um único componente conexo).

### 4.2 Grafo de `calcularAcrescimo`

![Grafo de calcularAcrescimo](diagramas/grafo_calcularAcrescimo.png)

| Nó | Linhas | Conteúdo |
|---|---|---|
| 1 | 6-7 | Entrada; `acrescimo = 0` |
| 2 | 8 | `switch (pagamento)` (decisão com 3 saídas) |
| 3 | 9-11 | `case "PIX": acrescimo = 0; break` |
| 4 | 12-13 | `case "CREDITO":` `if (parcelas > 1)` (decisão) |
| 5 | 14 | `acrescimo = subtotal * 0.08` |
| 6 | 16 | `acrescimo = subtotal * 0.03` |
| 7 | 18 | `break` (junção dos ramos 5 e 6) |
| 8 | 19-20 | `default: acrescimo = 0` |
| 9 | 22 | Saída: `return acrescimo` |

Arestas (E = 11): 1→2, 2→3, 2→4, 2→8, 4→5, 4→6, 5→7, 6→7, 3→9, 7→9, 8→9.

### 4.3 Grafo de `processar`

![Grafo de processar](diagramas/grafo_processar.png)

| Nó | Linhas | Conteúdo |
|---|---|---|
| 1 | 26-27 | Entrada; `subtotal = 0; try {` |
| 2 | 28 | `int i = 0` |
| 3 | 28 | `i < precos.length` (decisão; pode lançar NPE) |
| 4 | 29 | `if (precos[i] >= 0)` (decisão) |
| 5 | 30 | `subtotal += precos[i]` |
| 6 | 28 | `i++` |
| 7 | 33 | `vip` (1º termo da condição, decisão) |
| 8 | 33 | `subtotal > 100` (2º termo, decisão) |
| 9 | 34 | `subtotal = subtotal * 0.90` |
| 10 | 36 | `total = subtotal + calcularAcrescimo(...)` (pode lançar NPE) |
| 11 | 37 | `if (total >= 0)` (decisão) |
| 12 | 38-39 | `ultimoTotal = total; aprovado = true` |
| 13 | 41-43 | `catch (RuntimeException e)`, corpo ignorado |
| 14 | 44 | Saída: `return aprovado` |

Arestas (E = 20): 1→2, 2→3, 3→4, 3→7, 3→13*, 4→5, 4→6, 5→6, 6→3, 7→8, 7→10, 8→9, 8→10, 9→10, 10→11, 10→13*, 11→12, 11→14, 12→14, 13→14. (* = excepcional)

## 5. Cálculo de V(G) por método

Fórmula: **V(G) = E - N + 2P**, com P = 1.

| Método | N | E | P | V(G) = E-N+2P | Por decisões (predicados + 1) | Por regiões |
|---|---|---|---|---|---|---|
| `calcularAcrescimo` | 9 | 11 | 1 | 11 - 9 + 2 = **4** | switch (3 saídas = 2) + if (1) = 3 → 3 + 1 = **4** | **4** |
| `processar` | 14 | 20 | 1 | 20 - 14 + 2 = **8** | ver abaixo = 7 → 7 + 1 = **8** | **8** |

**Verificação por regiões (grafo planar, regiões = V(G)):**

- `calcularAcrescimo`: R1 = {4,5,7,6} (if/else); R2 = {2,3,9,7,5,4} (entre PIX e CREDITO); R3 = {2,4,6,7,9,8} (entre CREDITO e default); R4 = região externa. Total **4**.
- `processar`: R1 = {4,5,6} (if do laço); R2 = {3,4,6} (laço); R3 = {7,8,10} (`vip` verdadeiro, `>100` falso); R4 = {8,9,10} (desconto); R5 = {11,12,14} (`total >= 0`); R6 = {3,7,10,13} (aresta excepcional 3→13); R7 = {10,11,14,13} (aresta excepcional 10→13); R8 = região externa. Total **8**.

**Verificação por decisões em `processar`:** nós 4, 7, 8, 11 valem 1 predicado cada (4); o nó 3 tem **3 saídas** (V, F e a excepcional), ou seja, 2 predicados; o nó 10 tem 2 saídas (normal e excepcional), ou seja, 1 predicado. Total = 4 + 2 + 1 = 7 → V(G) = 7 + 1 = **8**.

**Convenções e sensibilidade (para comparar com ferramentas):**

| Convenção | V(G) de `processar` |
|---|---|
| Sem fluxos excepcionais (só normal) | 6 |
| **Adotada:** duas arestas excepcionais (3→13 e 10→13) | **8** |
| Ferramenta lizard (conta o `catch` uma vez, `&&` como +1) | 7 (ver `evidencias/complexidade_lizard.txt`) |

Para `calcularAcrescimo`, o lizard também retorna **4**, concordando com o cálculo manual. `E`, `N` e `V(G)` dos dois grafos foram conferidos por `diagramas/verificar_caminhos.py` (`evidencias/verificacao_caminhos.txt`).

## 6. Conjunto de caminhos básicos independentes

Um conjunto de **V(G) caminhos linearmente independentes** por método (e não todos os caminhos possíveis). A independência foi **verificada por cálculo de posto** da matriz caminho × aresta: posto 4 e posto 8, iguais a V(G), com todas as arestas cobertas.

### 6.1 `calcularAcrescimo` (V(G) = 4)

| Caminho | Nós percorridos | Condição de execução | Testes |
|---|---|---|---|
| CA-C1 | 1-2-3-9 | `pagamento == "PIX"` | CT-01 |
| CA-C2 | 1-2-8-9 | `pagamento` não nulo, diferente de `"PIX"` e `"CREDITO"` (default) | CT-05, CT-08 |
| CA-C3 | 1-2-4-5-7-9 | `"CREDITO"` e `parcelas > 1` | CT-02, CT-04, CT-09 |
| CA-C4 | 1-2-4-6-7-9 | `"CREDITO"` e `parcelas <= 1` | CT-03, CT-06 |

Exceção (fora do conjunto, não faz parte do grafo): `pagamento == null` → NPE no nó 2 → CT-07.

### 6.2 `processar` (V(G) = 8)

| Caminho | Nós percorridos | Decisões / iterações / exceção | Condição de execução | Testes |
|---|---|---|---|---|
| CP-1 | 1-2-3-4-5-6-3-7-8-9-10-11-12-14 | laço 1×, preço ≥ 0, VIP e > 100 | `{150}`, vip, `"PIX"` | CT-10, CT-19 |
| CP-2 | 1-2-3-7-10-11-12-14 | laço 0×, sem VIP | `precos` vazio | CT-11 |
| CP-3 | 1-2-3-4-6-3-7-10-11-12-14 | laço 1×, preço rejeitado por 4→6 | preço negativo ou `NaN` | CT-12, CT-23 |
| CP-4 | 1-2-3-4-5-6-3-7-8-10-11-12-14 | VIP verdadeiro, `> 100` falso | VIP com subtotal ≤ 100 | CT-13, CT-18 |
| CP-5 | 1-2-3-4-5-6-3-4-5-6-3-7-10-11-12-14 | laço 2×, sem VIP | dois preços, não VIP | CT-14, CT-20 |
| CP-6 | 1-2-3-4-5-6-3-7-10-13-14 | **exceção** em 10 (NPE) | `pagamento == null` | CT-15, CT-21 |
| CP-7 | 1-2-3-13-14 | **exceção** em 3 (NPE) | `precos == null` | CT-16 |
| CP-8 | 1-2-3-4-5-6-3-7-10-11-14 | `total >= 0` falso | **somente via test double** (ver 7.1) | CT-17, CT-22 |

Nota: o caminho 1-2-3-4-5-6-3-7-10-11-12-14 (laço 1×, sem VIP) **não é um caminho básico**, e sim combinação linear: 2·(esse caminho) = CP-2 + CP-5 (zero iterações + duas iterações = dobro de uma). Ele aparece nos testes CT-22 (1ª chamada) e CT-24, rotulado "derivado".

## 7. Matriz de casos de teste e resultados

Resultado esperado = comportamento **correto** segundo as regras da seção 2. Um teste que **falha no legado** demonstra um defeito, e o motivo está na coluna *Observado (original)* e nas seções 3 e 8. Evidência reproduzível: `evidencias/saida_original.txt`, `evidencias/saida_revisado.txt` e os CSVs `evidencias/resultados_*.csv` (comando: `sh testes/executar_testes.sh`).

**Resumo:** original 10/24 passaram e **14 falharam**; revisado **24/24 passaram**.

Formato do esperado/observado: `val=` é o acréscimo devolvido; `ret=` é o booleano de `processar`; `ultimo=` é `getUltimoTotal()` após a chamada; `EXC:` é a exceção lançada. Pré-condição padrão: instância nova (`ultimoTotal = 0`).

| ID | Método | Caminho(s) | Entrada | Pré-condição | Resultado esperado | Observado (original) | Orig. | Observado (revisado) | Rev. | Evidência |
|---|---|---|---|---|---|---|---|---|---|---|
| CT-01 | calcularAcrescimo | CA-C1 | `("PIX", 100.0, 1)` | instancia nova (ultimoTotal=0) | `val=0.0000` | `val=0.0000` | ✅ | `val=0.0000` | ✅ | `evidencias/saida_*.txt` (linha CT-01) |
| CT-02 | calcularAcrescimo | CA-C3 | `("CREDITO", 200.0, 3)` | instancia nova (ultimoTotal=0) | `val=16.0000` | `val=16.0000` | ✅ | `val=16.0000` | ✅ | `evidencias/saida_*.txt` (linha CT-02) |
| CT-03 | calcularAcrescimo | CA-C4 | `("CREDITO", 200.0, 1)` | instancia nova (ultimoTotal=0) | `val=6.0000` | `val=6.0000` | ✅ | `val=6.0000` | ✅ | `evidencias/saida_*.txt` (linha CT-03) |
| CT-04 | calcularAcrescimo | CA-C3 | `("CREDITO", 100.0, 2) limite parcelas>1` | instancia nova (ultimoTotal=0) | `val=8.0000` | `val=8.0000` | ✅ | `val=8.0000` | ✅ | `evidencias/saida_*.txt` (linha CT-04) |
| CT-05 | calcularAcrescimo | CA-C2 | `("DEBITO", 100.0, 1) forma desconhecida` | instancia nova (ultimoTotal=0) | `EXC:IllegalArgumentException` | `val=0.0000` | ❌ | `EXC:IllegalArgumentException` | ✅ | `evidencias/saida_*.txt` (linha CT-05) |
| CT-06 | calcularAcrescimo | CA-C4 | `("CREDITO", 100.0, 0) parcelas invalidas` | instancia nova (ultimoTotal=0) | `EXC:IllegalArgumentException` | `val=3.0000` | ❌ | `EXC:IllegalArgumentException` | ✅ | `evidencias/saida_*.txt` (linha CT-06) |
| CT-07 | calcularAcrescimo | excecao no no 2 | `(null, 100.0, 1)` | instancia nova (ultimoTotal=0) | `EXC:IllegalArgumentException` | `EXC:NullPointerException` | ❌ | `EXC:IllegalArgumentException` | ✅ | `evidencias/saida_*.txt` (linha CT-07) |
| CT-08 | calcularAcrescimo | CA-C2 (legado) | `("credito", 100.0, 1) minusculas` | instancia nova (ultimoTotal=0) | `val=3.0000` | `val=0.0000` | ❌ | `val=3.0000` | ✅ | `evidencias/saida_*.txt` (linha CT-08) |
| CT-09 | calcularAcrescimo | CA-C3 | `("CREDITO", -100.0, 2) subtotal negativo` | instancia nova (ultimoTotal=0) | `EXC:IllegalArgumentException` | `val=-8.0000` | ❌ | `EXC:IllegalArgumentException` | ✅ | `evidencias/saida_*.txt` (linha CT-09) |
| CT-10 | processar | CP-1 | `({150}, "PIX", vip=true, 1)` | instancia nova (ultimoTotal=0) | `ret=true;ultimo=135.0000` | `ret=true;ultimo=135.0000` | ✅ | `ret=true;ultimo=135.0000` | ✅ | `evidencias/saida_*.txt` (linha CT-10) |
| CT-11 | processar | CP-2 | `({}, "PIX", vip=false, 1) pedido vazio` | instancia nova (ultimoTotal=0) | `ret=false;ultimo=0.0000` | `ret=true;ultimo=0.0000` | ❌ | `ret=false;ultimo=0.0000` | ✅ | `evidencias/saida_*.txt` (linha CT-11) |
| CT-12 | processar | CP-3 | `({-10}, "PIX", vip=false, 1) preco negativo` | instancia nova (ultimoTotal=0) | `EXC:IllegalArgumentException;ultimo=0.0000` | `ret=true;ultimo=0.0000` | ❌ | `EXC:IllegalArgumentException;ultimo=0.0000` | ✅ | `evidencias/saida_*.txt` (linha CT-12) |
| CT-13 | processar | CP-4 | `({50}, "CREDITO", vip=true, 3) VIP abaixo do limite` | instancia nova (ultimoTotal=0) | `ret=true;ultimo=54.0000` | `ret=true;ultimo=54.0000` | ✅ | `ret=true;ultimo=54.0000` | ✅ | `evidencias/saida_*.txt` (linha CT-13) |
| CT-14 | processar | CP-5 | `({80,70}, "CREDITO", vip=false, 1) 2 iteracoes` | instancia nova (ultimoTotal=0) | `ret=true;ultimo=154.5000` | `ret=true;ultimo=154.5000` | ✅ | `ret=true;ultimo=154.5000` | ✅ | `evidencias/saida_*.txt` (linha CT-14) |
| CT-15 | processar | CP-6 | `({50}, null, vip=false, 1) pagamento nulo` | instancia nova (ultimoTotal=0) | `EXC:IllegalArgumentException;ultimo=0.0000` | `ret=false;ultimo=0.0000` | ❌ | `EXC:IllegalArgumentException;ultimo=0.0000` | ✅ | `evidencias/saida_*.txt` (linha CT-15) |
| CT-16 | processar | CP-7 | `(null, "PIX", vip=false, 1) precos nulo` | instancia nova (ultimoTotal=0) | `EXC:IllegalArgumentException;ultimo=0.0000` | `ret=false;ultimo=0.0000` | ❌ | `EXC:IllegalArgumentException;ultimo=0.0000` | ✅ | `evidencias/saida_*.txt` (linha CT-16) |
| CT-17 | processar | CP-8 | `({10}, ...) com test double acrescimo=-50` | subclasse AcrescimoFixo(-50) | `ret=false;ultimo=0.0000` | `ret=false;ultimo=0.0000` | ✅ | `ret=false;ultimo=0.0000` | ✅ | `evidencias/saida_*.txt` (linha CT-17) |
| CT-18 | processar | CP-4 | `({100}, "PIX", vip=true, 1) limite VIP (=100)` | instancia nova (ultimoTotal=0) | `ret=true;ultimo=100.0000` | `ret=true;ultimo=100.0000` | ✅ | `ret=true;ultimo=100.0000` | ✅ | `evidencias/saida_*.txt` (linha CT-18) |
| CT-19 | processar | CP-1 | `({101}, "PIX", vip=true, 1) logo acima do limite` | instancia nova (ultimoTotal=0) | `ret=true;ultimo=90.9000` | `ret=true;ultimo=90.9000` | ✅ | `ret=true;ultimo=90.9000` | ✅ | `evidencias/saida_*.txt` (linha CT-19) |
| CT-20 | processar | CP-5 | `({0.1,0.2}, "PIX", vip=false, 1) precisao (exato)` | instancia nova (ultimoTotal=0) | `ret=true;ultimo=0.3` | `ret=true;ultimo=0.30000000000000004` | ❌ | `ret=true;ultimo=0.3` | ✅ | `evidencias/saida_*.txt` (linha CT-20) |
| CT-21 | processar | CP-1 e CP-6 | `1o {150},PIX,vip; 2o {50},null,false,1` | 1o pedido aprovado (135,00) | `EXC:IllegalArgumentException;ultimo=135.0000` | `ret=true;ultimo=135.0000` | ❌ | `EXC:IllegalArgumentException;ultimo=135.0000` | ✅ | `evidencias/saida_*.txt` (linha CT-21) |
| CT-22 | processar | derivado e CP-8 | `1o {10} acrescimo 0; 2o {10} acrescimo -50 (stub)` | 1o pedido aprovado (10,00) | `ret=false;ultimo=10.0000` | `ret=true;ultimo=10.0000` | ❌ | `ret=false;ultimo=10.0000` | ✅ | `evidencias/saida_*.txt` (linha CT-22) |
| CT-23 | processar | CP-3 | `({NaN}, "PIX", vip=false, 1)` | instancia nova (ultimoTotal=0) | `EXC:IllegalArgumentException;ultimo=0.0000` | `ret=true;ultimo=0.0000` | ❌ | `EXC:IllegalArgumentException;ultimo=0.0000` | ✅ | `evidencias/saida_*.txt` (linha CT-23) |
| CT-24 | processar | derivado | `({+Infinity}, "PIX", vip=false, 1)` | instancia nova (ultimoTotal=0) | `EXC:IllegalArgumentException;ultimo=0.0000` | `ret=true;ultimo=Infinity` | ❌ | `EXC:IllegalArgumentException;ultimo=0.0000` | ✅ | `evidencias/saida_*.txt` (linha CT-24) |

✅ passou · ❌ falhou. As falhas do original não são erros dos testes, e sim o comportamento defeituoso do legado, explicado a seguir:

| Teste que falha no legado | Explicação técnica |
|---|---|
| CT-05, CT-08 | `default: acrescimo = 0` (l.19-20): forma desconhecida ou em minúsculas não paga taxa (EST-07, EST-10) |
| CT-06 | `parcelas = 0` é aceito e tratado como à vista (EST-11) |
| CT-07 | `switch (null)` lança NPE (EST-04) em vez de erro de validação |
| CT-09 | acréscimo negativo (-8,0) para subtotal negativo (EST-12) |
| CT-11 | pedido vazio aprovado (EST-06) |
| CT-12 | preço negativo ignorado silenciosamente, linha 29 (EST-05) |
| CT-15, CT-16 | NPE engolido pelo `catch` vazio (l.41-43): `processar` não sinaliza erro (EST-01, EST-03) |
| CT-20 | `0.1 + 0.2 = 0.30000000000000004` com `double` (EST-13) |
| CT-21, CT-22 | **`aprovado` obsoleto**: após um pedido aprovado, um pedido inválido/rejeitado ainda retorna `true` (EST-02) |
| CT-23, CT-24 | `NaN` ignorado e `Infinity` aprovado (EST-08) |

### 7.1 Caminhos que dependem de condições externas difíceis de induzir

- **CP-8** (`total >= 0` falso, nó 11→14): com a lógica atual `subtotal >= 0` e `acrescimo >= 0`, portanto **nenhuma entrada** de `processar` o alcança. Estratégia usada: **test double por especialização** (`AcrescimoFixo extends ProcessadorPedidos`, sobrescreve `calcularAcrescimo` e devolve -50). É um *stub* que controla a resposta do colaborador (CT-17 e CT-22). Alternativas: um *spy*/*mock* (Mockito) ou injetar a política de acréscimo (padrão Strategy) por construtor.
- **CP-6** (NPE no nó 10 por `pagamento == null`): é induzível diretamente com `null`, sem simulação. Caso se quisesse uma falha *interna* (ex.: `RuntimeException` arbitrária de `calcularAcrescimo`), o mesmo stub poderia lançá-la.
- **Concorrência** (EST-14): condições de corrida não podem ser induzidas de forma determinística. Exigiria testes de estresse com várias threads ou ferramentas de análise de concorrência, e **não foi executado** (ver seção 9).
- **Exceção de memória/overflow:** `StackOverflowError`/`OutOfMemoryError` não são `RuntimeException` e não são capturados nesse `catch`; não foram simulados.

## 8. Correções implementadas e comparação antes/depois

A versão corrigida está em [`revisado/ProcessadorPedidos.java`](revisado/ProcessadorPedidos.java), comentada com Javadoc. O original permanece intacto em `original/`.

### 8.1 Correções (maior risco primeiro)

| Problema (Etapa 1) | Correção no revisado | Teste que comprova |
|---|---|---|
| EST-01 `catch` vazio | removido; erros viram `IllegalArgumentException` com mensagem; **nenhuma exceção é engolida** | CT-12, CT-15, CT-16 |
| EST-02 `aprovado` obsoleto | campo **removido**; `processar` retorna `true` só se este pedido foi aprovado; `ultimoTotal` só muda na aprovação | CT-21, CT-22 |
| EST-03/04 nulos | validação explícita de `precos` e `pagamento` | CT-07, CT-15, CT-16 |
| EST-05 preço negativo | rejeitado (`somarPrecos` + `validarValor`) | CT-12 |
| EST-06 pedido vazio | retorna `false`, sem alterar estado | CT-11 |
| EST-07/10 forma desconhecida / caixa | `normalizar` (trim + `toUpperCase(Locale.ROOT)`); forma desconhecida lança `IllegalArgumentException` | CT-05, CT-08 |
| EST-08 NaN/Infinity | rejeitados | CT-23, CT-24 |
| EST-09 `total >= 0` | mantido como **defesa documentada** (especializações) e testado por test double | CT-17, CT-22 |
| EST-11/12 parcelas e subtotal | validados em `calcularAcrescimo` | CT-06, CT-09 |
| EST-13 `double` | cálculo em `BigDecimal`, 2 casas, `HALF_UP` | CT-20 |
| EST-14 concorrência | métodos de estado `synchronized` | sem teste automatizado |
| EST-15, 17-23 documentação/legibilidade | Javadoc de contrato, constantes nomeadas, métodos auxiliares, for-each | revisão de código |
| EST-16 segurança | validação de entrada na fronteira; autorização/origem dos dados **fora do escopo** (limitação) | n/a |

**Decisões de projeto a destacar:** (a) a **assinatura pública foi mantida** (`double[]`, `String`, `boolean`, `int`) para permitir o mesmo conjunto de testes nas duas versões; (b) forma de pagamento desconhecida **passou a ser rejeitada** em vez de isentar taxa (uma linha a mudar se o negócio decidir o contrário); (c) o contrato de erro agora é: entrada inválida lança exceção, pedido válido porém não aprovável retorna `false`.

### 8.2 Comparação

| Critério | Original | Revisado |
|---|---|---|
| **Segurança** | entradas inválidas (negativos, NaN, Infinity, null) aceitas ou ignoradas; forma desconhecida isenta de taxa | todas rejeitadas na fronteira com mensagem; sem `default` permissivo |
| **Confiabilidade** | retorno pode referir-se a **pedido anterior** (`aprovado` obsoleto); pedido vazio aprovado; erros ocultos | retorno sempre do pedido atual; estado só muda na aprovação; sem erros ocultos; `synchronized` |
| **Precisão numérica** | `double` (0,1+0,2 ≠ 0,3) | `BigDecimal`, 2 casas, `HALF_UP` |
| **Legibilidade** | sem documentação; números mágicos; comentário enganoso | Javadoc, constantes nomeadas, métodos auxiliares curtos |
| **Tratamento de erros** | `catch (RuntimeException)` vazio | sem `catch`; exceções específicas e informativas |
| **Testes** | 10/24 passam | **24/24 passam** |

### 8.3 Mudança de complexidade ciclomática

| Método | Original (modelo adotado) | Original (lizard) | Revisado (lizard) | Cálculo manual do revisado |
|---|---|---|---|---|
| `calcularAcrescimo` | 4 | 4 | **5** | `parcelas < 1` (1) + switch 3 saídas (2) + ternário (1) = 4 → **5** |
| `processar` | 8 | 7 | **6** | `null`, vazio, `vip`, `> 100`, `total < 0` = 5 → **6** |
| `somarPrecos` / `validarValor` / `normalizar` | (inexistentes) | n/a | 2 / 4 / 2 | `for` (1)+1; `NaN \|\| Infinity \|\| < 0` (3)+1; `null` (1)+1 |

`processar` **diminuiu** (8 → 6): o `try/catch`, o laço e as validações saíram dele. `calcularAcrescimo` **aumentou** (4 → 5) por causa da validação de `parcelas`. A **soma** da complexidade da classe subiu (cerca de 13 para 20), porque agora o código **trata os casos inválidos** que antes eram ignorados: aumentar V(G) para ganhar robustez é aceitável, e a melhoria **não dependeu** de reduzi-lo, como previsto no item 3.5 do enunciado. A estrutura de controle não foi mantida igual (item 3.6): o laço e a validação migraram para métodos auxiliares e o `try/catch` foi eliminado.

## 9. Limitações

- **Sem especificação funcional:** as regras de negócio foram inferidas do código (seção 2). Se a regra real for diferente (ex.: aceitar "DEBITO" sem taxa, ou aprovar pedido vazio), alguns esperados mudam.
- **Linha 1 do original** não estava visível na imagem do enunciado; foi substituída por um comentário.
- **Sem JUnit:** o ambiente em que os testes foram executados não alcança o Maven Central; por isso foi usado um programa de testes próprio, sem dependências. A saída é equivalente à de um runner (esperado × observado × situação).
- **Cobertura de caminhos verificada por análise e por entradas dirigidas**, sem ferramenta de cobertura (ex.: JaCoCo), que não estava disponível.
- **Concorrência (EST-14)** foi tratada por `synchronized`, mas não testada.
- **Autorização/origem dos dados (EST-16)** não é resolvível no escopo de uma única classe.
- **Planilha:** o modelo oficial é um checklist sem colunas de severidade/risco; essas informações (exigidas no enunciado) foram acrescentadas em colunas extras (F-I) ao lado das originais.

## 10. Conclusão e referências

O legado de `ProcessadorPedidos` apresenta dois defeitos críticos que se reforçam: o `catch` vazio (l.41-43) e o `aprovado` que nunca volta a `false` (l.4/l.44), que juntos fazem `processar` **aprovar pedidos inválidos**. A análise por caixa branca, com V(G) = 4 para `calcularAcrescimo` e V(G) = 8 para `processar` (7 caminhos executáveis por entradas e um, CP-8, só por test double), orientou casos de teste que expuseram defeitos comprováveis no original (**14 testes falham** nele, cada um evidenciando um defeito). Todos foram corrigidos na versão revisada, que passa em **24/24** testes. A revisão melhorou a robustez **sem depender de reduzir V(G)**.

**Referências**

- McCABE, T. J. A Complexity Measure. *IEEE Transactions on Software Engineering*, v. SE-2, n. 4, p. 308-320, 1976.
- MYERS, G. J.; SANDLER, C.; BADGETT, T. *The Art of Software Testing*. 3. ed. Wiley, 2011.
- PRESSMAN, R. S.; MAXIM, B. R. *Engenharia de Software: uma abordagem profissional*. 8. ed. AMGH, 2016 (teste de caminho básico).
- Documentação do Java SE: `java.math.BigDecimal`, `java.lang.IllegalArgumentException`.
- Ferramenta *lizard* 1.26.1 (complexidade ciclomática) e *Graphviz* (desenho dos grafos).
