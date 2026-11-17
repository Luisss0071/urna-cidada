# Casos de uso

## Atores
- **Eleitor:** o estudante que vota. Não há cadastro, e o voto é anônimo.
- **Mediador:** conduz a oficina (equivale ao mesário).

## Lista

| ID | Caso de uso | Ator | Módulo | Prioridade |
|---|---|---|---|---|
| UC01 | Iniciar sessão (turma) e liberar a urna para o próximo eleitor | Mediador | Urna | Alta |
| UC02 | Votar em um cargo | Eleitor | Urna | Alta |
| UC03 | Finalizar votação | Eleitor | Urna | Alta |
| UC04 | Apurar resultados | Mediador | Urna | Alta |
| UC05 | Zerar votos da sessão | Mediador | Urna | Baixa |
| UC06 | Consultar candidatos e partidos | Eleitor | Candidatos | Média |
| UC07 | Consultar propostas de um candidato | Eleitor | Propostas | Média |

## UC02: Votar em um cargo
**Pré-condição:** a urna foi liberada e há um cargo pendente.
**Fluxo principal:** o eleitor digita o número, a urna classifica o voto, o eleitor confirma na Tela_Confirmação e o sistema registra e passa ao próximo cargo.
**Variações (voto válido, legenda, nulo, branco):** ver `regras-da-urna.md`.

## Decisões
- Não há cadastro de eleitor: o voto não carrega identificação de pessoa, apenas a sessão (turma).
- Cargos votáveis: Deputado Federal (proporcional, 4 dígitos) e Presidente (majoritário, 2 dígitos).
- Módulo "Aprender" (cargos e poderes): prioridade P4, só após urna, candidatos e propostas.