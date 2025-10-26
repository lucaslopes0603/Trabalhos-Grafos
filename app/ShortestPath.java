package app;
import java.io.*;
import java.util.*;

/**
 * CLI:
 *   javac ShortestPath.java
 *   java ShortestPath <arquivo_grafo>
 * O arquivo deve conter s e t na última linha.
 *
 * Saída:
 * - Distância mínima (double)
 * - Número de arestas
 * - Caminho (lista de vértices)
 */
public class ShortestPath {

    static class Edge {
        int to;
        double w;
        Edge(int to, double w) { this.to = to; this.w = w; }
    }

    static class State implements Comparable<State> {
        int v;
        double dist;
        int edges;
        State(int v, double dist, int edges) { this.v = v; this.dist = dist; this.edges = edges; }
        // Ordena por (dist, edges)
        public int compareTo(State o) {
            int c = Double.compare(this.dist, o.dist);
            if (c != 0) return c;
            return Integer.compare(this.edges, o.edges);
        }
    }

    static class Result {
        double dist;
        int edges;
        List<Integer> path;
        boolean reachable;
    }

    static class Graph {
        int n;
        List<List<Edge>> adj;
        Graph(int n) {
            this.n = n;
            this.adj = new ArrayList<>(n);
            for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        }
        void addEdge(int u, int v, double w) {
            if (w <= 0) throw new IllegalArgumentException("Peso deve ser positivo.");
            adj.get(u).add(new Edge(v, w));
        }
    }

    static class ParserOut {
        Graph g;
        int s, t;
    }

    static ParserOut loadGraph(File f) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            List<String> tokens = new ArrayList<>();
            List<String> lines = new ArrayList<>();
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                lines.add(line);
            }
            if (lines.isEmpty()) throw new IOException("Arquivo vazio.");

            String[] nm = lines.get(0).split("\\s+");
            if (nm.length < 2) throw new IOException("Primeira linha deve conter n e m.");
            int n = Integer.parseInt(nm[0]);
            int m = Integer.parseInt(nm[1]);

            if (lines.size() < 1 + m + 1) throw new IOException("Linhas insuficientes para m arestas + (s t).");

            Graph g = new Graph(n);
            for (int i = 1; i <= m; i++) {
                String[] a = lines.get(i).split("\\s+");
                if (a.length < 3) throw new IOException("Linha de aresta inválida: " + lines.get(i));
                int u = Integer.parseInt(a[0]);
                int v = Integer.parseInt(a[1]);
                double w = Double.parseDouble(a[2]);
                if (u < 0 || u >= n || v < 0 || v >= n) throw new IOException("Vértice fora de faixa em: " + lines.get(i));
                g.addEdge(u, v, w);
            }
            String[] st = lines.get(1 + m).split("\\s+");
            if (st.length < 2) throw new IOException("Linha final deve conter s e t.");
            int s = Integer.parseInt(st[0]);
            int t = Integer.parseInt(st[1]);
            if (s < 0 || s >= n || t < 0 || t >= n) throw new IOException("s/t fora de faixa.");

            ParserOut out = new ParserOut();
            out.g = g; out.s = s; out.t = t;
            return out;
        }
    }

    static Result dijkstraFewestEdgesTie(Graph g, int s, int t) {
        double[] dist = new double[g.n];
        int[] edges = new int[g.n];
        int[] parent = new int[g.n];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(edges, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);

        PriorityQueue<State> pq = new PriorityQueue<>();
        dist[s] = 0.0; edges[s] = 0;
        pq.add(new State(s, 0.0, 0));

        while (!pq.isEmpty()) {
            State cur = pq.poll();
            if (cur.dist > dist[cur.v]) continue;
            if (cur.dist == dist[cur.v] && cur.edges > edges[cur.v]) continue;
            if (cur.v == t) break; // Já é ótimo por (dist, edges)

            for (Edge e : g.adj.get(cur.v)) {
                double nd = cur.dist + e.w;
                int ne = cur.edges + 1;
                boolean better = false;
                if (nd < dist[e.to]) better = true;
                else if (nd == dist[e.to] && ne < edges[e.to]) better = true;

                if (better) {
                    dist[e.to] = nd;
                    edges[e.to] = ne;
                    parent[e.to] = cur.v;
                    pq.add(new State(e.to, nd, ne));
                }
            }
        }

        Result r = new Result();
        if (Double.isInfinite(dist[t])) {
            r.reachable = false;
            return r;
        }
        r.reachable = true;
        r.dist = dist[t];
        r.edges = edges[t];

        LinkedList<Integer> path = new LinkedList<>();
        for (int v = t; v != -1; v = parent[v]) path.addFirst(v);
        r.path = path;
        return r;
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("Uso: java ShortestPath <arquivo_grafo>");
            System.exit(1);
        }
        ParserOut in = loadGraph(new File(args[0]));
        long t0 = System.nanoTime();
        Result r = dijkstraFewestEdgesTie(in.g, in.s, in.t);
        long t1 = System.nanoTime();

        if (!r.reachable) {
            System.out.println("Sem caminho de " + in.s + " para " + in.t + ".");
            return;
        }
        double ms = (t1 - t0) / 1e6;
        System.out.printf(Locale.ROOT, "Distância mínima: %.6f%n", r.dist);
        System.out.println("Número de arestas: " + r.edges);
        System.out.println("Caminho: " + r.path);
        System.out.printf(Locale.ROOT, "Tempo (ms): %.3f%n", ms);
    }
}
