# Regras da urna

Comportamento observado no **simulador oficial do TSE**, testado manualmente pela equipe.

| # | Regra |
|---|---|
| R1 | O voto só é registrado ao confirmar na Tela_Confirmação |
| R2 | Com o número completo, a urna vai sozinha à Tela_Confirmação |
| R3 | Deputado, 2 ou 3 dígitos: o 1º CONFIRMA abre a Tela_Confirmação (de legenda ou de nulo) |
| R4 | Deputado, 4 dígitos, partido existe e candidato não: Tela_Confirmação de legenda, com aviso "candidato inexistente" |
| R5 | Número sem partido nem candidato: voto nulo, com aviso "número errado" |
| R6 | CONFIRMA travado com 0 ou 1 dígito |
| R7 | BRANCO só habilitado sem nenhum dígito |
| R8 | A Tela_Confirmação trava CONFIRMA e CORRIGE por 1 segundo |
| R9 | Presidente, 2 dígitos: vai direto à Tela_Confirmação (sem legenda) |
| R10 | Ao confirmar, toca um som e a urna passa ao próximo cargo |
| R11 | O voto em candidato a deputado conta também para o seu partido |

## Deputado Federal (proporcional, 4 dígitos)

| Digitado | Resultado |
|---|---|
| 4 dígitos, candidato existe | VALIDO (mostra nome e partido) |
| 4 dígitos, partido existe e candidato não | LEGENDA, aviso "candidato inexistente" |
| 4 dígitos, partido não existe | NULO, aviso "número errado" |
| 2 ou 3 dígitos, partido existe | Prévia de LEGENDA, depois 1 CONFIRMA abre a Tela_Confirmação |
| 2 ou 3 dígitos, partido não existe | Prévia de NULO, depois 1 CONFIRMA abre a Tela_Confirmação |
| 0 ou 1 dígito | CONFIRMA travado |
| BRANCO (sem dígitos) | Tela_Confirmação de BRANCO |

## Presidente (majoritário, 2 dígitos)

| Digitado | Resultado |
|---|---|
| 2 dígitos, candidato existe | VALIDO |
| 2 dígitos, candidato não existe | NULO |
| 0 ou 1 dígito | CONFIRMA travado |
| BRANCO (sem dígitos) | Tela_Confirmação de BRANCO |

Majoritário não tem voto de legenda.

## Apuração
O voto é gravado uma única vez. Para cargos proporcionais, o total do partido é calculado na apuração: votos nominais dos candidatos do partido + votos de legenda.