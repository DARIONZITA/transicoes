/*
 * Análise de Algoritmos - Mini-Projecto #02
 * Global Bank - Auditoria Digital
 */
package main;

import entidades.Data;
import entidades.Transacao;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.management.ManagementFactory;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class Main {

    public static void main(String[] args) {
        // --- 1. DADOS ESTÁTICOS E INFORMAÇÕES DE HARDWARE ---
        System.out.println("==================================================");
        System.out.println("   GLOBAL BANK - RELATÓRIO DE PERFORMANCE DO SISTEMA");
        System.out.println("==================================================");
        
        // Captura dados do Sistema Operativo e Hardware (JVM)
        Runtime runtime = Runtime.getRuntime();
        com.sun.management.OperatingSystemMXBean osBean = (com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
        
        long memoriaTotalJVM = runtime.maxMemory();
        int nucleosCPU = runtime.availableProcessors();
        String sistemaOperativo = System.getProperty("os.name") + " " + System.getProperty("os.arch");
        long ramTotalSistema = osBean.getTotalPhysicalMemorySize(); // Requer JDK compatível com com.sun.management

        System.out.println("[AMBIENTE DE EXECUÇÃO]");
        System.out.println("Sistema Operativo : " + sistemaOperativo);
        System.out.println("Núcleos de CPU    : " + nucleosCPU);
        System.out.println("RAM Total Sistema : " + formatarBytes(ramTotalSistema));
        System.out.println("Memória Max JVM   : " + formatarBytes(memoriaTotalJVM));
        System.out.println("Versão do Java    : " + System.getProperty("java.version"));
        System.out.println("==================================================\n");

        // Variáveis de métricas
        long inicioGeral = System.currentTimeMillis();
        long inicioFase;
        long fimFase;
        long memoriaAntes, memoriaDepois;
        
        List<Transacao> lista = new ArrayList<>(2500000); // Pre-aloca para evitar resize custoso
        
        // --- 2. FASE DE LEITURA (IO + PARSING) ---
        System.out.println(">> INICIANDO FASE 1: LEITURA E PARSING...");
        inicioFase = System.currentTimeMillis();
        memoriaAntes = runtime.totalMemory() - runtime.freeMemory();
        
        try (BufferedReader br = new BufferedReader(new FileReader("usuarios2.csv"))) {
            String linha = br.readLine(); // Pular cabeçalho
            while ((linha = br.readLine()) != null) {
                String[] dados = linha.split(","); // Split é mais rápido que StringTokenizer para CSV simples
                if (dados.length >= 7) {
                    // Assume-se indices baseados no seu CSV: ID=1, Amount=4, Data=6
                    long epoch = Data.toEpoch(dados[6]);
                    // Adiciona sem ordenar (O(1)) para velocidade máxima nesta fase
                    lista.add(new Transacao(dados[1], dados[4], dados[6], epoch));
                }
            }
        } catch (Exception e) {
            System.err.println("Erro na leitura: " + e.getMessage());
            return;
        }
        
        fimFase = System.currentTimeMillis();
        memoriaDepois = runtime.totalMemory() - runtime.freeMemory();
        long tempoLeitura = fimFase - inicioFase;
        long memoriaUsadaDados = memoriaDepois - memoriaAntes;
        
        System.out.println("   Leitura concluída.");
        System.out.println("   Registos carregados: " + String.format("%,d", lista.size()));
        System.out.println("   Tempo de Leitura   : " + tempoLeitura + " ms");
        System.out.println("   Aumento de Memória : " + formatarBytes(memoriaUsadaDados));
        System.out.println("--------------------------------------------------");

        // --- 3. FASE DE ORDENAÇÃO (CPU INTENSIVE) ---
        System.out.println(">> INICIANDO FASE 2: ORDENAÇÃO (TimSort)...");
        inicioFase = System.currentTimeMillis();
        
        // TimSort (Nativo do Java) é O(N log N) - Ideal para grandes volumes
        lista.sort(Comparator.comparingLong(Transacao::getEpoch));
        
        fimFase = System.currentTimeMillis();
        long tempoOrdenacao = fimFase - inicioFase;
        
        System.out.println("   Ordenação concluída.");
        System.out.println("   Tempo de Ordenação : " + tempoOrdenacao + " ms");
        System.out.println("--------------------------------------------------");

        // --- 4. FASE DE ESCRITA (IO INTENSIVE) ---
        System.out.println(">> INICIANDO FASE 3: GRAVAÇÃO EM DISCO...");
        inicioFase = System.currentTimeMillis();
        
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("transacoesOrdenadas.csv"))) {
            bw.write("clienteID,Montante,Data");
            bw.newLine();
            for (Transacao t : lista) {
                bw.write(t.getClientId() + "," + t.getAmount() + "," + t.getTimestamp());
                bw.newLine();
            }
        } catch (Exception e) {
            System.err.println("Erro na gravação: " + e.getMessage());
        }
        
        fimFase = System.currentTimeMillis();
        long tempoEscrita = fimFase - inicioFase;
        
        System.out.println("   Gravação concluída.");
        System.out.println("   Tempo de Escrita   : " + tempoEscrita + " ms");
        System.out.println("==================================================\n");

        // --- 5. RELATÓRIO FINAL PARA ANÁLISE ---
        long tempoTotal = System.currentTimeMillis() - inicioGeral;
        
        System.out.println("RESUMO DA AUDITORIA (Métricas Finais):");
        System.out.printf("1. Tempo Total de Execução : %d ms (%.2f segundos)%n", tempoTotal, tempoTotal / 1000.0);
        System.out.printf("2. Gargalo Principal       : %s%n", identificarGargalo(tempoLeitura, tempoOrdenacao, tempoEscrita));
        System.out.printf("3. Throughput (ops/seg)    : %.0f registos/s%n", (double) lista.size() / (tempoTotal / 1000.0));
        System.out.println("4. Ficheiro gerado         : transacoesOrdenadas.csv");
        
        // Dica para o aluno incluir no relatório
        System.out.println("\n[NOTA PARA RELATÓRIO]:");
        System.out.println("Se o 'Tempo de Escrita' for alto, o disco (HDD/SSD) é o gargalo.");
        System.out.println("Se o 'Tempo de Ordenação' for alto, a CPU ou RAM é o gargalo.");
    }

    // --- Métodos Auxiliares ---

    // Formata bytes para MB/GB
    private static String formatarBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp - 1) + "";
        return String.format("%.2f %sB", bytes / Math.pow(1024, exp), pre);
    }

    // Identifica qual fase demorou mais
    private static String identificarGargalo(long leitura, long ordenacao, long escrita) {
        if (leitura > ordenacao && leitura > escrita) return "Leitura de Disco/Parsing (I/O & CPU)";
        if (ordenacao > leitura && ordenacao > escrita) return "Processamento/Ordenação (CPU & RAM)";
        return "Escrita em Disco (I/O)";
    }
}