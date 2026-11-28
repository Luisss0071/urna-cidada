package br.unijorge.urnacidada.infra;

import br.unijorge.urnacidada.dominio.Candidato;
import br.unijorge.urnacidada.dominio.Partido;
import br.unijorge.urnacidada.dominio.Proposta;
import br.unijorge.urnacidada.repositorio.FirestoreCandidatoRepository;
import br.unijorge.urnacidada.repositorio.FirestorePartidoRepository;
import com.google.cloud.firestore.Firestore;

import java.util.List;

public final class CargaInicialFirestore {

    private CargaInicialFirestore() {
    }

    public static void main(String[] args) {
        System.out.println("Conectando ao Firebase Cloud Firestore...");
        Firestore db = FirebaseConfig.inicializar();

        FirestorePartidoRepository partidoRepo = new FirestorePartidoRepository(db);
        FirestoreCandidatoRepository candidatoRepo = new FirestoreCandidatoRepository(db);

        // 1. Partidos
        Partido rp = new Partido("18", "RP", "República Política");
        Partido lp = new Partido("77", "LP", "Liga da Política");
        Partido bp = new Partido("33", "BP", "Bonde da Política");
        Partido fp = new Partido("99", "FP", "Frente da Política");

        partidoRepo.salvarTodos(List.of(rp, lp, bp, fp));
        System.out.println("Partidos salvos com sucesso!");

        // 2. Candidatos
        List<Candidato> candidatos = List.of(
                // Partido 18 - RP
                new Candidato(
                        "18", "João Alfredo", "PRESIDENTE", rp,
                        "/imagens/candidatos/18.png",
                        List.of(
                                new Proposta(
                                        "Segurança Pública",
                                        "Ampliar a segurança pública, trazendo mais frotas policiais, treinamentos mais intensos para que nossos profissionais fiquem mais capacitados e tenham mais desenvoltura em suas ações do dia a dia, além de investir na infraestrutura de presídios e equipamentos para as forças armadas."
                                ),
                                new Proposta(
                                        "Saneamento Básico",
                                        "Melhorar o saneamento básico para todos, tratando áreas com esgoto a céu aberto para tornar os locais mais limpos e conservados, e reduzir a porcentagem da taxa de esgoto para 5% sobre o valor do consumo de água."
                                )
                        )
                ),
                new Candidato(
                        "1899", "Nina Monteiro", "DEPUTADO_FEDERAL", rp,
                        "/imagens/candidatos/1899.png",
                        List.of(
                                new Proposta(
                                        "Segurança para Mulheres",
                                        "Mais segurança para mulheres, endurecendo leis para que o indivíduo que infringir cumpra sua pena em regime totalmente fechado e prestando serviço público gratuito para o Estado de forma pesada, com punição máxima prevista em lei para crimes hediondos."
                                ),
                                new Proposta(
                                        "Defesa Pessoal Regulada",
                                        "Liberação de meios de defesa pessoal mediante regulação e laudo, permitindo que a mulher aprovada em exames psicológicos e que assine termo de responsabilidade porte equipamento exclusivamente para defesa pessoal, sob pena de perda definitiva da posse e prisão em regime fechado em caso de uso fora de legítima defesa."
                                )
                        )
                ),
                new Candidato(
                        "1895", "Roberto Jerry", "DEPUTADO_FEDERAL", rp,
                        "/imagens/candidatos/1895.png",
                        List.of(
                                new Proposta(
                                        "Corte de Supersalários",
                                        "Corte de supersalários na área política para direcionar os recursos públicos ao povo que realmente precisa."
                                ),
                                new Proposta(
                                        "Enxugamento da Máquina Pública",
                                        "Redução do número de cargos políticos comissionados para otimizar os gastos do Estado."
                                )
                        )
                ),

                // Partido 77 - LP
                new Candidato(
                        "77", "Bruce Mauro", "PRESIDENTE", lp,
                        "/imagens/candidatos/77.png",
                        List.of(
                                new Proposta(
                                        "Educação Acessível",
                                        "Redução de impostos e tarifas sobre a educação, garantindo que o povo possa estudar e arcar com os custos sem ter que se endividar."
                                ),
                                new Proposta(
                                        "Primeiro Emprego para Formandos",
                                        "Incentivo à conclusão dos estudos por meio de parcerias com instituições de ensino, garantindo que o aluno formado com boas notas e bom comportamento possa atuar em órgão governamental por 1 a 2 anos para adquirir experiência profissional."
                                )
                        )
                ),
                new Candidato(
                        "7780", "Tânia Inês", "DEPUTADO_FEDERAL", lp,
                        "/imagens/candidatos/7780.png",
                        List.of(
                                new Proposta(
                                        "Controle da Inflação e Cesta Básica",
                                        "Reduzir a inflação e diminuir o imposto sobre compras em mercados para até 0,5%."
                                ),
                                new Proposta(
                                        "Empregabilidade e Apoio ao MEI",
                                        "Aumento da empregabilidade com diminuição de impostos para empresas e MEIs, permitindo que cresçam seus estabelecimentos, contratem mais pessoas e gerem novos empregos."
                                )
                        )
                ),

                // Partido 33 - BP
                new Candidato(
                        "33", "Laila Azevedo", "PRESIDENTE", bp,
                        "/imagens/candidatos/33.png",
                        List.of(
                                new Proposta(
                                        "Pré-Atendimento Virtual no SUS",
                                        "Melhoria do sistema de saúde brasileiro, realizando o pré-atendimento de forma virtual para direcionar o paciente diretamente à unidade específica adequada ao tratamento de sua condição."
                                ),
                                new Proposta(
                                        "Expansão de Postos e Prevenção",
                                        "Abertura de mais postos de saúde em locais estratégicos e realização de campanhas mensais nas comunidades para divulgar informações sobre saúde e estilo de vida."
                                )
                        )
                ),
                new Candidato(
                        "3333", "Mateus Couto", "DEPUTADO_FEDERAL", bp,
                        "/imagens/candidatos/3333.png",
                        List.of(
                                new Proposta(
                                        "Fim do IPVA e IPTU",
                                        "Eliminação do IPVA e do IPTU, defendendo que quem já pagou para adquirir o bem não deve pagar imposto recorrente apenas para mantê-lo."
                                ),
                                new Proposta(
                                        "Ampliação do Transporte Público",
                                        "Garantir maior frota de ônibus e outros meios de transporte, além da melhoria e construção de novas vias para que a população se desloque sem superlotação."
                                )
                        )
                )
        );

        candidatoRepo.salvarTodos(candidatos);
        System.out.println("Candidatos salvos com sucesso! Verifique no console do Firebase.");
    }
}