package project;

import java.util.Locale;

/**
 * Classe Counter
 * 
 * @author fc61874 Simão Alexandre
 */

public class Counter {
    private final int counterId;
    private int currentTime;
    private double salesAmount;
    private int totalProcessingDuration;
    private Queue<Client> clientQueue;
    private StringBuilder log;

    public static final String EOL = System.lineSeparator();

    /**
     * Construtor da classe Counter. Recebe o código do balcão, o tempo atual e o
     * StringBuilder sb no qual deverão ser armazenadas as mensagens de registo das
     * operações. Este construtor inicializa o salesAmount e o totalProcessingDuration a 0.
     * 
     * @param counterId     - código do balcão
     * @param currentTime   - tempo atual deste balcão
     * @param StringBuilder sb - registo das operações
     */
    public Counter(int counterId, int currentTime, StringBuilder sb) {
        this.counterId = counterId;
        this.currentTime = currentTime;
        log = sb;
        salesAmount = 0;
        totalProcessingDuration = 0;
        this.clientQueue = new ArrayQueue<Client>();
        sb.append("[TS " + currentTime + "] Counter " + counterId + " open." + EOL);
    }

    /**
     * Adiciona o cliente client a este balcão, colocando-o no fim da fila de
     * clientes deste balcão. Atualiza também o totalProcessingDuration.
     * 
     * @param client - Cliente a ser adicionado ao balcão
     */
    public void addClient(Client client) {
        clientQueue.enqueue(client);

        totalProcessingDuration += client.getClientProcessingDuration();

        log.append("[TS " + client.getArrivalTime() + "] Client " + client.getClientCode() + " assigned to counter "
                + counterId + "," + " processing will take " + client.getClientProcessingDuration() + "." + EOL);
    }
    
    /**
     * Devolve o cliente no início da fila deste balcão
     * 
     * @requires !isEmpty()
     * @return cliente no início da fila deste balcão
     */
    public Client currentClient() {
        return clientQueue.front();
    }

    /**
     * Retira o cliente do balcão, removendo-o do início da fila, mal o seu
     * processamento tenha terminado. Atualiza também o salesAmount.
     */
    public void removeClient() {
        Client client = currentClient();

        salesAmount += clientSales(currentClient());
        int tempoDeEspera = currentTime - client.getArrivalTime();

        log.append("[TS " + currentTime + "] Client " + client.getClientCode()
                + " has finished processing. Total wait time: " + tempoDeEspera + ". Payment: "
                + String.format(Locale.US, "%.2f€.", clientSales(client)) + EOL);

        clientQueue.dequeue();

    }

    /**
     * Informa se a fila está vazia
     * 
     * @return true caso clientQueue esteja vazia, false caso contrario
     */
    public boolean isEmpty() {
        return clientQueue.isEmpty();
    }

    /**
     * Processa a fila durante um período de tempo
     * dado por duration. Todos os clientes que conseguirem ser processados nesse tempo serão
     * removidos da fila; os que não conseguirem, terão o seu tempo de espera ajustado.
     * 
     * @param duration - período de tempo que o balcão será processado
     */
    public void processQueueForDuration(int duration) {
        currentTime += duration;

        while (!isEmpty() && duration > 0) {

            Client client = currentClient();
            int clientTime = client.getClientProcessingDuration();

            if (clientTime <= duration) {
                duration -= clientTime;
                totalProcessingDuration -= clientTime;
                removeClient();
            } 
            else {
                totalProcessingDuration -= duration;
                client.setClientProcessingDuration(clientTime - duration);
                duration = 0;
            }
        }
    }

    /**
     * Calcula o preço dos produtos no carrinho do cliente
     * 
     * @param client - cliente cujo 
     * @return preço total dos produtos no carrinho do cliente
     */
    private static double clientSales(Client client) {
        double clientAmount = 0;
        for (Product product : client.getShoppingCart()) {
            clientAmount += product.getProdPrice();
        }
        return clientAmount;
    }

    /**
     * Processa a fila até ao momento time. Utiliza o metodo processQueueForDuration(int duration).
     * 
     * @param time - tempot até quando o balcao será processado
     */
    public void processQueueUntilTime(int time) {
        processQueueForDuration(time - currentTime);
    }

    /**
     * @return o código deste balcão
     */
    public int getCounterId() {
        return counterId;
    }

    /**
     * @return devolve o tempo atual deste balcão
     */
    public int getCurrentTime() {
        return currentTime;
    }
    
    /**
     * @return  o valor total de vendas deste balcão
     */
        public double getSalesAmount() {
        return salesAmount;
    }

    /**
     * @return a duração do processamento total deste balcão, ou
     * seja, a duração até todos os clientes do balcão estarem processados.
     */
    public int getTotalProcessingDuration() {
        return totalProcessingDuration;
    }
}