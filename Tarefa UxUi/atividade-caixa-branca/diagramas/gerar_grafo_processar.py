"""Gera grafo_processar.dot com posicoes fixas (desenho planar) e renderiza com neato."""
import subprocess
SX, SY = 1.75, 1.25
pos = {1:(300,900),2:(300,830),3:(300,740),4:(110,640),5:(40,540),6:(110,440),
       7:(420,640),8:(480,540),9:(540,440),10:(420,330),11:(420,230),12:(330,130),
       13:(760,330),14:(420,40)}
lab = {
 1:('1  ENTRADA\\nsubtotal = 0; try {\\n(l.26-27)','box','#D5E8D4'),
 2:('2\\nint i = 0\\n(l.28)','box','#F4F6F8'),
 3:('3\\ni < precos.length\\n(l.28)','diamond','#FFF2CC'),
 4:('4\\nif (precos[i] >= 0)\\n(l.29)','diamond','#FFF2CC'),
 5:('5\\nsubtotal += precos[i]\\n(l.30)','box','#F4F6F8'),
 6:('6\\ni++\\n(l.28)','box','#F4F6F8'),
 7:('7\\nif (vip ...\\n(l.33)','diamond','#FFF2CC'),
 8:('8\\n... && subtotal > 100)\\n(l.33)','diamond','#FFF2CC'),
 9:('9\\nsubtotal = subtotal * 0.90\\n(l.34)','box','#F4F6F8'),
 10:('10\\ntotal = subtotal +\\ncalcularAcrescimo(...)\\n(l.36)','box','#F4F6F8'),
 11:('11\\nif (total >= 0)\\n(l.37)','diamond','#FFF2CC'),
 12:('12\\nultimoTotal = total;\\naprovado = true\\n(l.38-39)','box','#F4F6F8'),
 13:('13\\ncatch (RuntimeException e)\\n{ /* ignorada */ }\\n(l.41-43)','box','#E1D5E7'),
 14:('14  SAIDA\\nreturn aprovado\\n(l.44)','box','#F8CECC'),
}
edges = [(1,2,''),(2,3,''),(3,4,'V'),(3,7,'F (fim do laco)'),(4,5,'V'),(4,6,'F'),(5,6,''),(6,3,'volta ao laco'),
         (7,8,'V (vip)'),(7,10,'F'),(8,9,'V'),(8,10,'F'),(9,10,''),(10,11,''),(11,12,'V'),(11,14,'F'),(12,14,''),(13,14,'')]
exc = [(3,'W','NPE (precos == null)'),(10,13,'NPE (pagamento == null)')]
o = ['digraph G {','  splines=true; overlap=false;',
 '  label="Grafo de fluxo de controle - processar (N=14, E=20, V(G)=8)\\nlinhas tracejadas vermelhas = arestas excepcionais modeladas (RuntimeException -> catch)";',
 '  labelloc=t; fontname="Helvetica"; fontsize=15;',
 '  node [fontname="Helvetica", fontsize=11, style="rounded,filled", color="#444444"];',
 '  edge [fontname="Helvetica", fontsize=10, color="#333333"];']
for n,(t,shape,c) in lab.items():
    x,y = pos[n]; st = 'filled' if shape=='diamond' else 'rounded,filled'
    o.append(f'  {n} [label="{t}", shape={shape}, style="{st}", fillcolor="{c}", pos="{x*SX},{y*SY}!"];')
o.append(f'  W [shape=point, width=0.03, label="", pos="{760*SX},{740*SY}!"];')
for a,b,l in edges:
    o.append(f'  {a} -> {b} [label=" {l}"];' if l else f'  {a} -> {b};')
o.append('  3 -> W [style=dashed, color="#B85450", fontcolor="#B85450", arrowhead=none, label=" NPE (precos == null)"];')
o.append('  W -> 13 [style=dashed, color="#B85450"];')
o.append('  10 -> 13 [style=dashed, color="#B85450", fontcolor="#B85450", label=" NPE (pagamento == null)"];')
o.append('}')
open('grafo_processar.dot','w').write('\n'.join(o))
subprocess.run(['neato','-n2','-Tpng','-Gdpi=100','grafo_processar.dot','-o','grafo_processar.png'],check=True)
subprocess.run(['neato','-n2','-Tsvg','grafo_processar.dot','-o','grafo_processar.svg'],check=True)
