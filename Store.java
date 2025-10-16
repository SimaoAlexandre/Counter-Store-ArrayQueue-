package project;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Arrays;
import java.util.Locale;
import java.util.Scanner;

/**
 * Classe Store
 * 
 * @author fc61874 Simão Alexandre
 */
public class Store {

    private Counter[] counters;
    private final Product[] productCatalog;
    private double totalSalesAmount;
    private StringBuilder sb;

    public static final String EOL = System.lineSeparator();

    /**
     * Construtor da classe Store. Recebe o fileName, e o StringBuilder sb no qual
     * deverão ser armazenadas as mensagens de registo das operações. Este
     * construtor inicializa o totalSalesAmount a 0.
     * 
     * @param fileName      - nome do ficheiro
     * @param StringBuilder sb - registo das operações
     */
    public Store(String fileName, StringBuilder sb) throws FileNotFoundException {

        totalSalesAmount = 0;
        this.sb = sb;

        Scanner sc = new Scanner(new File(fileName));

        String primeiraLinha = sc.nextLine();
        String[] v = primeiraLinha.split(" ");

        int counterNumber = Integer.parseInt(v[0]);

        counters = new Counter[counterNumber];
        for (int i = 0; i < counterNumber; i++) {
            counters[i] = new Counter(i, 0, sb);
        }

        int numberOfProducts = Integer.parseInt(v[1]);
        productCatalog = new Product[numberOfProducts];

        for (int i = 0; i < numberOfProducts; i++) {
            String[] f = sc.nextLine().split(" ");
            productCatalog[i] = new Product(f[0], Double.valueOf(f[1]), Integer.parseInt(f[2]));
        }

        sc.close();
    }

    /**
     * Processa eventos descritos no ficheiro com o nome fileName recebido como
     * argumento, até todos os clientes terem sido processados
     * 
     * @param fileName - nome do ficheiro
     * @throws FileNotFoundException
     */
    public void processEvents(String fileName) throws FileNotFoundException {

        Scanner sc = new Scanner(new File(fileName));

        while (sc.hasNextLine()) {
            String[] lineInfo = sc.nextLine().split(" ");
            if (lineInfo[1].equals("COUNTER")) {

                Counter[] newCounters = Arrays.copyOf(counters, counters.length + 1);
                newCounters[counters.length] = new Counter(counters.length, Integer.parseInt(lineInfo[0]), sb);
                counters = newCounters;

            } 
            else { // lineInfo[1].equals("CLIENT")

                int clientDuration = 0;
                int l = 0;
                Product[] clientProducts = new Product[lineInfo.length - 3];
                for (int i = 3; i < lineInfo.length; i++) {
                    for (int j = 0; j < productCatalog.length; j++) {
                        if (lineInfo[i].equals(productCatalog[j].getProdCode())) {
                            clientProducts[l] = productCatalog[j];
                            clientDuration += clientProducts[l++].getProdProcessingDuration();
                            totalSalesAmount += productCatalog[j].getProdPrice();

                        }
                    }
                }
                Client client = new Client(Integer.parseInt(lineInfo[2]), clientProducts, Integer.parseInt(lineInfo[0]),
                        clientDuration);
                processClient(client);

            }
        }
        sb.append("All clients have been assigned to a counter!" + EOL);

        processRemaingClients();

        sb.append("All clients have been processed!" + EOL);
        sb.append("Total sales: " + String.format(Locale.US, "%.2f€.", totalSalesAmount));
        sc.close();
    }

    /**
     * Processa todos os clientes que nao foram processados durante a atribuição dos
     * clientes ao respetivo balcão
     */
    private void processRemaingClients() {
        while (!isProcessingFinished()) {
            Counter c = counters[firstCounterToFinishClient()];
            c.processQueueForDuration(c.currentClient().getClientProcessingDuration());
        }
    }

    public int processClient(Client client) {
        for (Counter c : counters) {
            c.processQueueUntilTime(client.getArrivalTime());
        }

        counters[firstCounterToFinish()].addClient(client);
        return client.getArrivalTime();
    }

    /**
     * Obtém o índice do primeiro balcão desta Store a terminar o processamento de
     * todos os clientes que lhe estão atribuídos.
     * 
     * @return índice do balcão mais "rápido"
     */
    public int firstCounterToFinish() {

        int minTime = counters[0].isEmpty() ? 0 : counters[0].getTotalProcessingDuration();
        int fastestCounter = 0;
        for (int i = 1; i < counters.length; i++) {
            int currentCounterTime = counters[i].isEmpty() ? 0 : counters[i].getTotalProcessingDuration();
            if (currentCounterTime < minTime) {
                fastestCounter = i;
                minTime = currentCounterTime;
            }
        }
        return fastestCounter;
    }

    /**
     * Obtém o primeiro balcão desta Store a terminar o processamento de um cliente
     * 
     * @return indice do balcao que termina o cliente autal mais rapidademente
     */
    public int firstCounterToFinishClient() {

        int fastestCounter = 0;

        // salta os balcoes que estao Empty(), e encontra o primeiro balcao !Empty()
        // para usar como comparação no ciclo seguinte
        for (int i = 0; i < counters.length; i++) {
            if (!counters[i].isEmpty()) {
                fastestCounter = i;
                break;
            }
        }
        // encontra o balcao !IsEmpty() com menor
        // .currentClient().getClientProcessingDuration()
        for (int i = 0; i < counters.length; i++) {
            if (!counters[i].isEmpty()
                    && counters[i].currentClient().getClientProcessingDuration() < counters[fastestCounter]
                            .currentClient().getClientProcessingDuration()) {
                fastestCounter = i;
            }
        }
        return fastestCounter;

    }

    /**
     * Informa se todos os balcões desta Store já terminaram de processar todos os
     * seus clientes.
     * 
     * @return true caso todos os balcões desta Store estejam Empty(), false caso
     *         contrario
     */
    public boolean isProcessingFinished() {
        for (Counter counter : counters) {
            if (!counter.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Devolve o valor total de vendas desta Store
     * 
     * @return valor total de vendas desta Store
     */
    public double getTotalSalesAmount() {
        return totalSalesAmount;
    }
}