package app;
import java.io.*;
import java.util.*;

public class BenchmarkRunner {

    static class RunResult {
        String graphFile;
        int n, m;
        double dist;
        int edges;
        int pathLen;
        double timeMs;
        double usedMB;
        boolean reachable;
    }

    public static void main(String[] args) throws Exception {
        /*
         * Uso:
         *   java BenchmarkRunner <lista_de_arquivos.txt> <saida.csv>
         *
         * Onde <lista_de_arquivos.txt> contém caminhos (um por linha) para os grafos.
         */
        if (args.length < 2) {
            System.err.println("Uso: java BenchmarkRunner <lista_de_arquivos.txt> <saida.csv>");
            System.exit(1);
        }
        List<String> files = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(args[0]))) {
            for (String ln; (ln = br.readLine()) != null; ) {
                ln = ln.trim();
                if (ln.isEmpty() || ln.startsWith("#")) continue;
                files.add(ln);
            }
        }
        List<RunResult> results = new ArrayList<>();
        for (String path : files) {
            ShortestPath.ParserOut in = ShortestPath.loadGraph(new File(path));
            int n = in.g.n;
            int m = in.g.adj.stream().mapToInt(List::size).sum();

            System.gc();
            long memBefore = usedMem();

            long t0 = System.nanoTime();
            ShortestPath.Result r = ShortestPath.dijkstraFewestEdgesTie(in.g, in.s, in.t);
            long t1 = System.nanoTime();

            long memAfter = usedMem();

            RunResult rr = new RunResult();
            rr.graphFile = path;
            rr.n = n;
            rr.m = m;
            rr.reachable = r.reachable;
            if (r.reachable) {
                rr.dist = r.dist;
                rr.edges = r.edges;
                rr.pathLen = r.path.size();
            } else {
                rr.dist = Double.POSITIVE_INFINITY;
                rr.edges = -1;
                rr.pathLen = 0;
            }
            rr.timeMs = (t1 - t0) / 1e6;
            rr.usedMB = (memAfter - memBefore) / (1024.0 * 1024.0);

            results.add(rr);
            System.out.println("OK: " + path);
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(args[1]))) {
            pw.println("graph_file,n,m,reachable,dist,edges,path_len,time_ms,delta_mem_mb");
            for (RunResult rr : results) {
                pw.printf(Locale.ROOT, "%s,%d,%d,%s,%.6f,%d,%d,%.3f,%.3f%n",
                        rr.graphFile, rr.n, rr.m, rr.reachable, rr.dist,
                        rr.edges, rr.pathLen, rr.timeMs, rr.usedMB);
            }
        }
        System.out.println("CSV salvo em: " + args[1]);
    }

    static long usedMem() {
        Runtime rt = Runtime.getRuntime();
        return rt.totalMemory() - rt.freeMemory();
    }
}
