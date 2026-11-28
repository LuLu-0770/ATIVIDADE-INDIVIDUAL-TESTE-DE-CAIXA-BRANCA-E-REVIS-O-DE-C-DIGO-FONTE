#!/bin/sh
# Uso: sh testes/executar_testes.sh   (a partir da raiz do repositorio)
# Requer JDK 11+ (javac/java). Gera evidencias/ com saida de terminal e CSV.
set -u
mkdir -p build/original build/revisado evidencias
for v in original revisado; do
  echo "=== Compilando e executando contra: $v ==="
  javac -encoding UTF-8 -d build/$v $v/ProcessadorPedidos.java testes/TesteProcessador.java || exit 2
  java -Dfile.encoding=UTF-8 -cp build/$v TesteProcessador evidencias/resultados_$v.csv | tee evidencias/saida_$v.txt
done
