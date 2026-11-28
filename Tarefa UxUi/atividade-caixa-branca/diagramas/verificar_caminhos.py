"""Verifica N, E, V(G) e a independencia linear dos caminhos basicos (rank da matriz de arestas)."""
import numpy as np

def analisar(nome, nos, arestas, caminhos):
    N, E = len(nos), len(arestas)
    print(f"\n== {nome} ==  N={N}  E={E}  P=1  V(G)=E-N+2P={E-N+2}")
    idx = {a: i for i, a in enumerate(arestas)}
    M = np.zeros((len(caminhos), E), dtype=int)
    for r, (cid, p) in enumerate(caminhos.items()):
        for a, b in zip(p, p[1:]):
            assert (a, b) in idx, f"{cid}: aresta {a}->{b} inexistente"
            M[r, idx[(a, b)]] += 1
    print("caminhos:", len(caminhos), " rank da matriz caminho x aresta =", np.linalg.matrix_rank(M))
    cobertas = {arestas[j] for j in range(E) if M[:, j].sum() > 0}
    print("arestas nao cobertas:", sorted(set(arestas) - cobertas))

# ---- calcularAcrescimo ----
ar_ca = [(1,2),(2,3),(2,4),(2,8),(4,5),(4,6),(5,7),(6,7),(3,9),(7,9),(8,9)]
cam_ca = {"CA-C1":[1,2,3,9], "CA-C2":[1,2,8,9], "CA-C3":[1,2,4,5,7,9], "CA-C4":[1,2,4,6,7,9]}
analisar("calcularAcrescimo", range(1,10), ar_ca, cam_ca)

# ---- processar ----
ar_pr = [(1,2),(2,3),(3,4),(3,7),(3,13),(4,5),(4,6),(5,6),(6,3),(7,8),(7,10),(8,9),(8,10),(9,10),
         (10,11),(10,13),(11,12),(11,14),(12,14),(13,14)]
cam_pr = {
 "CP-1":[1,2,3,4,5,6,3,7,8,9,10,11,12,14],
 "CP-2":[1,2,3,7,10,11,12,14],
 "CP-3":[1,2,3,4,6,3,7,10,11,12,14],
 "CP-4":[1,2,3,4,5,6,3,7,8,10,11,12,14],
 "CP-5":[1,2,3,4,5,6,3,4,5,6,3,7,10,11,12,14],
 "CP-6":[1,2,3,4,5,6,3,7,10,13,14],
 "CP-7":[1,2,3,13,14],
 "CP-8":[1,2,3,4,5,6,3,7,10,11,14],
}
analisar("processar", range(1,15), ar_pr, cam_pr)
