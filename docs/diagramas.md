# Diagramas

## 1. Domínio

```mermaid
classDiagram
    direction LR

    class TipoEleicao {
        <<enumeration>>
        MAJORITARIA
        PROPORCIONAL
    }
    class Cargo {
        <<abstract>>
        -String id
        -String nome
        +getId() String
        +getNome() String
        +quantidadeDigitos()* int
        +tipoEleicao()* TipoEleicao
        +permiteVotoLegenda() boolean
    }
    class Presidente {
        +quantidadeDigitos() int
        +tipoEleicao() TipoEleicao
    }
    class DeputadoFederal {
        +quantidadeDigitos() int
        +tipoEleicao() TipoEleicao
    }
    Cargo <|-- Presidente
    Cargo <|-- DeputadoFederal
    Cargo ..> TipoEleicao : usa

    class Partido {
        -String numero
        -String sigla
        -String nome
    }
    class Candidato {
        -String numero
        -String nome
        -String cargoId
        -String fotoCaminho
    }
    class Proposta {
        -String titulo
        -String texto
    }
    Candidato "*" --> "1" Partido : pertence a
    Candidato "1" --> "*" Proposta : defende
    Candidato ..> Cargo : referencia por cargoId

    class TipoVoto {
        <<enumeration>>
        VALIDO
        BRANCO
        NULO
        LEGENDA
        +contaComoValido() boolean
    }
    class Voto {
        -TipoVoto tipo
        -String cargoId
        -String sessaoId
        -Instant momento
        -String numeroCandidato
        -String numeroPartido
        +valido(String cargoId, String sessaoId, String numero)$ Voto
        +legenda(String cargoId, String sessaoId, String numeroPartido)$ Voto
        +branco(String cargoId, String sessaoId)$ Voto
        +nulo(String cargoId, String sessaoId)$ Voto
    }
    Voto --> TipoVoto
```

## 2. Camadas e contrato

```mermaid
classDiagram
    direction TB

    class TelaUrna
    class TelaCandidatos
    class TelaApuracao

    class UrnaFacade {
        <<interface>>
        +digitar(int digito) void
        +corrigir() void
        +branco() void
        +confirmar() void
        +estadoAtual() EstadoUrna
    }
    class CatalogoFacade {
        <<interface>>
        +listarCandidatos(String cargoId) List~CandidatoDetalhe~
        +consultarCandidato(String cargoId, String numero) CandidatoDetalhe
    }
    class ApuracaoFacade {
        <<interface>>
        +apurar(String sessaoId, String cargoId) ResultadoApuracao
    }

    class SituacaoUrna {
        <<enumeration>>
        DIGITANDO
        EM_PREVIA
        EM_CONFIRMACAO
        FINALIZADA
    }
    class Aviso {
        <<enumeration>>
        NENHUM
        NUMERO_ERRADO
        CANDIDATO_INEXISTENTE
    }
    class EstadoUrna {
        <<record>>
        nomesCargos List~String~
        indiceCargoAtual int
        quantidadeDigitos int
        digitos String
        situacao SituacaoUrna
        tipoPrevisto TipoVoto
        aviso Aviso
        candidato CandidatoDetalhe
        partido PartidoDetalhe
        confirmaHabilitado boolean
        brancoHabilitado boolean
    }
    class CandidatoDetalhe {
        <<record>>
        nome String
        numero String
        cargo String
        nomePartido String
        siglaPartido String
        fotoCaminho String
        propostas List~String~
    }
    class PartidoDetalhe {
        <<record>>
        numero String
        sigla String
        nome String
    }
    class ResultadoApuracao {
        <<record>>
        cargo String
        totalValidos int
        brancos int
        nulos int
        porCandidato List~ContagemCandidato~
        porPartido List~ContagemPartido~
    }

    class Urna
    class UrnaFalsa
    class CatalogoService
    class ApuracaoService

    class CandidatoRepository {
        <<interface>>
        +buscarPorNumero(String cargoId, String numero) Optional~Candidato~
        +listarPorCargo(String cargoId) List~Candidato~
    }
    class PartidoRepository {
        <<interface>>
        +buscarPorNumero(String numero) Optional~Partido~
    }
    class VotoRepository {
        <<interface>>
        +salvarTodos(List~Voto~ votos) void
        +listarPorSessao(String sessaoId) List~Voto~
    }

    TelaUrna --> UrnaFacade : usa
    TelaCandidatos --> CatalogoFacade : usa
    TelaApuracao --> ApuracaoFacade : usa

    UrnaFacade <|.. Urna
    UrnaFacade <|.. UrnaFalsa
    CatalogoFacade <|.. CatalogoService
    ApuracaoFacade <|.. ApuracaoService

    UrnaFacade ..> EstadoUrna : devolve
    CatalogoFacade ..> CandidatoDetalhe : devolve
    ApuracaoFacade ..> ResultadoApuracao : devolve
    EstadoUrna --> SituacaoUrna
    EstadoUrna --> Aviso

    Urna --> CandidatoRepository
    Urna --> PartidoRepository
    Urna --> VotoRepository
    CatalogoService --> CandidatoRepository
    CatalogoService --> PartidoRepository
    ApuracaoService --> VotoRepository
    ApuracaoService --> CandidatoRepository
    ApuracaoService --> PartidoRepository
```

Cada repositório tem uma implementação `Firestore*` (produção) e uma `Memoria*` (testes).

## 3. Estados da urna (um cargo)

```mermaid
stateDiagram-v2
    direction LR
    state Avanca <<choice>>

    [*] --> Digitando
    Digitando --> Digitando : digitar (0 a 1 dígito) ou corrigir
    Digitando --> EmPrevia : digitar (2 a 3 dígitos, cargo com legenda)
    Digitando --> EmConfirmacao : digitar (número completo)
    Digitando --> EmConfirmacao : branco (só sem dígitos)

    EmPrevia --> EmPrevia : digitar (3º dígito)
    EmPrevia --> EmConfirmacao : digitar (número completo)
    EmPrevia --> EmConfirmacao : confirmar
    EmPrevia --> Digitando : corrigir

    EmConfirmacao --> Avanca : confirmar (registra o voto)
    EmConfirmacao --> Digitando : corrigir

    Avanca --> Digitando : há próximo cargo
    Avanca --> Finalizada : era o último cargo
    Finalizada --> [*]
```