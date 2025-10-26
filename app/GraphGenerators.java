package app;
import java.io.*;
import java.util.*;

public class GraphGenerators {

    static Random rnd = new Random(42);

    // ---- Tipo A: Grade 2D (direita e baixo) ----
    public static void generateGrid2D(String outFile, int rows, int cols, boolean randomWeights) throws IOException {
        int n = rows * cols;
        List<String> edges = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int u = r * cols + c;
                if (c + 1 < cols) {
                    int v = r * cols + (c + 1);
                    double w = randomWeights ? (0.1 + rnd.nextDouble()) : 1.0;
                    edges.add(u + " " + v + " " + w);
                }
                if (r + 1 < rows) {
                    int v = (r + 1) * cols + c;
                    double w = randomWeights ? (0.1 + rnd.nextDouble()) : 1.0;
                    edges.add(u + " " + v + " " + w);
                }
            }
        }
        int m = edges.size();
        int s = 0;
        int t = n - 1;
        try (PrintWriter pw = new PrintWriter(new FileWriter(outFile))) {
            pw.println(n + " " + m);
            for (String e : edges) pw.println(e);
            pw.println(s + " " + t);
        }
    }

    // ---- Tipo B: Erdős–Rényi dirigido G(n, p) ----
    public static void generateER(String outFile, int n, double p) throws IOException {
        List<String> edges = new ArrayList<>();
        for (int u = 0; u < n; u++) {
            for (int v = 0; v < n; v++) {
                if (u == v) continue;
                if (rnd.nextDouble() < p) {
                    double w = 0.1 + rnd.nextDouble(); // (0.1, 1.1)
                    edges.add(u + " " + v + " " + w);
                }
            }
        }
        int m = edges.size();
        int s = 0;
        int t = n - 1;
        try (PrintWriter pw = new PrintWriter(new FileWriter(outFile))) {
            pw.println(n + " " + m);
            for (String e : edges) pw.println(e);
            pw.println(s + " " + t);
        }
    }

    // CLI para gerar rapidamente
    public static void main(String[] args) throws Exception {
        /*
         * Exemplos:
         *   java GraphGenerators grid out/grade_50x50.txt 50 50 random
         *   java GraphGenerators er out/er_5000_0.002.txt 5000 0.002
         */
        if (args.length < 1) {
            System.err.println("Uso:");
            System.err.println("  Grade: java GraphGenerators grid <outFile> <rows> <cols> <random|ones>");
            System.err.println("  ER:    java GraphGenerators er   <outFile> <n> <p>");
            System.exit(1);
        }
        switch (args[0]) {
           case "grid": {
    // precisa ser 5 argumentos no total: ["grid", outFile, rows, cols, random|ones]
    if (args.length < 5) {
        throw new IllegalArgumentException("grid <outFile> <rows> <cols> <random|ones>");
    }
    String out = args[1];
    int rows = Integer.parseInt(args[2]);
    int cols = Integer.parseInt(args[3]);
    boolean random = args[4].equalsIgnoreCase("random");
    generateGrid2D(out, rows, cols, random);
    break;
}

            case "er": {
                if (args.length < 4) throw new IllegalArgumentException("er <outFile> <n> <p>");
                String out = args[1];
                int n = Integer.parseInt(args[2]);
                double p = Double.parseDouble(args[3]);
                generateER(out, n, p);
                break;
            }
            default:
                throw new IllegalArgumentException("Modo inválido.");
        }
        System.out.println("Arquivo gerado com sucesso.");
    }
}
