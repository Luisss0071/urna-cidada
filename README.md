# Urna Cidadã

Simulador educativo interativo da urna eletrônica brasileira desenvolvido em **Java 21**, **Java Swing** e **Google Cloud Firestore**. O projeto integra as atividades de **Extensão Curricular do Curso de Engenharia de Software (4º Semestre)** do **Centro Universitário Jorge Amado (UNIJORGE)**.

---

## Propósito Extensionista e Alinhamento à Agenda 2030 (ONU)

A **Urna Cidadã** promove a educação para a cidadania e a participação democrática ao ensinar, de forma prática e acessível, como funcionam as eleições brasileiras, quais são as atribuições dos cargos eletivos em disputa e como exercer o voto de forma consciente e informada:

* **ODS 4 – Educação de Qualidade (Meta 4.7):** Estimula a leitura crítica dos planos de ação dos candidatos antes da votação e familiariza estudantes, idosos e eleitores de primeira viagem com a interface visual e sonora da urna oficial.
* **ODS 16 – Paz, Justiça e Instituições Eficazes (Meta 16.7):** Desmistifica o processo de totalização eletrônica por meio do **Boletim de Urna** auditável em tempo real, incentivando a tomada de decisão participativa e informada.

---

## Funcionalidades Principais

* **Catálogo de Candidatos (`PainelCatalogo`):** Consulta interativa com fotografia oficial, número, legenda partidária, cargo pleiteado e plano de ação detalhado de cada candidato.
* **Cabine de Votação Simulada (`PainelUrna`):** Reprodução fiel do visor LCD, caixas de dígitos, teclado numérico e teclas de ação (`BRANCO`, `CORRIGE`, `CONFIRMA`), contemplando o fluxo oficial (**Deputado Federal** → **Presidente** → **FIM**) e todas as modalidades de voto (**nominal**, **legenda**, **branco** e **nulo**).
* **Feedback Sonoro Oficial (`SomUrna`):** Bipes instantâneos pré-carregados em memória para as teclas numéricas e áudios oficiais (`.wav`) para confirmação intermediária, alerta de erro e encerramento da votação.
* **Boletim de Urna em Tempo Real (`PainelApuracao`):** Consolidação automática dos votos persistidos no **Cloud Firestore**, exibindo totais por candidato, votos de legenda por partido, votos em branco e votos nulos.
* **Layout Responsivo (`JanelaPrincipal`):** Adaptação automática de escalas, fontes e dimensões de imagem entre o modo janela e o modo tela cheia (maximizado).

---

## Tecnologias Utilizadas

* **Linguagem:** Java 21 (JDK 21)
* **Interface Gráfica & Áudio:** Java Swing / AWT / Java Sound API
* **Banco de Dados em Nuvem:** Google Cloud Firestore (Firebase Admin SDK)
* **Gerenciador de Dependências:** Apache Maven (`pom.xml`)

---

## Estrutura de Pacotes (`br.unijorge.urnacidada`)

* `dominio` — Entidades centrais do domínio eleitoral (`Candidato`, `Partido`, `Cargo`, `Voto` e `SessaoEleitoral`).
* `aplicacao` — Regras de negócio, orquestração da sessão de votação e validação de votos.
* `infra` — Conexão com o Google Cloud Firestore, repositórios de persistência e carga inicial automatizada (`CargaInicialFirestore`).
* `ui` — Telas em Java Swing (`JanelaPrincipal`, `PainelCatalogo`, `PainelUrna`, `PainelApuracao`), identidade visual (`TemaUrna`) e sistema sonoro (`SomUrna`).

---

## Como Executar o Projeto

### 1. Pré-requisitos
* **JDK 21** instalado e configurado no `PATH`.
* **Apache Maven** (ou IDE com suporte nativo a Maven, como IntelliJ IDEA).
* Uma conta no **Firebase** com o **Cloud Firestore** ativado.

### 2. Configuração do Firebase (Credenciais)
Por motivos de segurança, o arquivo de chave privada da conta de serviço do Firebase não é versionado neste repositório (`.gitignore`). Para executar localmente:

1. Acesse o [Console do Firebase](https://console.firebase.google.com/) e abra seu projeto.
2. Vá em **Configurações do Projeto** → **Contas de serviço** → **Gerar nova chave privada**.
3. Salve o arquivo `.json` baixado na pasta de recursos/configuração esperada pela classe de conexão com o Firestore (ou configure a variável de ambiente `GOOGLE_APPLICATION_CREDENTIALS` apontando para o caminho do arquivo).

### 3. Execução via IDE ou Terminal
* **Pelo IntelliJ IDEA:** Abra o projeto como projeto Maven, aguarde o download das dependências do `pom.xml` e execute a classe `br.unijorge.urnacidada.Main`.
* **Pelo Terminal (Maven):**
  ```bash
  mvn clean compile exec:java -Dexec.mainClass="br.unijorge.urnacidada.Main"

### Equipe de Desenvolvimento

* André Gomes Costa
* André Gustavo
* André Silva Carvalho
* Breno Pimentel Cardoso
* Luís Eduardo dos Santos Brandão

> Projeto desenvolvido pela equipe com o apoio de Inteligência Artificial Generativa para revisão de código, refinamento da interface Swing e apoio na documentação.

* Orientação: Profª. Taijara Loiola Oliveira de Santana
* Instituição: Centro Universitário Jorge Amado (UNIJORGE) – Salvador/BA, 2026.

### Licença
Este projeto é distribuído sob a licença MIT. Consulte o arquivo LICENSE para mais detalhes.