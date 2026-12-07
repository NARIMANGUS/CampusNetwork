import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.ArrayDeque;

public class Main {
    static final int N = 6;
    static final long INF = Long.MAX_VALUE / 4;

    record Edge(int from, int to, int weight) {}
    record State(int vertex, long distance) {}
    record Paths(long[] dist, int[] prev) {}
    record BellmanResult(Paths paths, boolean[] affected) {}

    static String name(int v) {
        return String.valueOf((char) ('A' + v));
    }

    static List<List<Edge>> adjacency(List<Edge> edges, boolean undirected) {
        List<List<Edge>> graph = new ArrayList<>();
        for (int i = 0; i < N; i++) graph.add(new ArrayList<>());
        for (Edge e : edges) {
            graph.get(e.from()).add(e);
            if (undirected) {
                graph.get(e.to()).add(new Edge(e.to(), e.from(), e.weight()));
            }
        }
        return graph;
    }

    static Paths dijkstra(List<Edge> edges, int start) {
        List<List<Edge>> graph = adjacency(edges, false);
        long[] dist = new long[N];
        int[] prev = new int[N];
        Arrays.fill(dist, INF);
        Arrays.fill(prev, -1);
        dist[start] = 0;
        PriorityQueue<State> queue = new PriorityQueue<>(Comparator.comparingLong(State::distance));
        queue.add(new State(start, 0));
        while (!queue.isEmpty()) {
            State s = queue.poll();
            if (s.distance() != dist[s.vertex()]) continue;
            for (Edge e : graph.get(s.vertex())) {
                long candidate = s.distance() + e.weight();
                if (candidate < dist[e.to()]) {
                    dist[e.to()] = candidate;
                    prev[e.to()] = s.vertex();
                    queue.add(new State(e.to(), candidate));
                }
            }
        }
        return new Paths(dist, prev);
    }

    static BellmanResult bellmanFord(List<Edge> edges, int start) {
        long[] dist = new long[N];
        int[] prev = new int[N];
        Arrays.fill(dist, INF);
        Arrays.fill(prev, -1);
        dist[start] = 0;
        for (int i = 0; i < N - 1; i++) {
            boolean changed = false;
            for (Edge e : edges) {
                if (dist[e.from()] != INF && dist[e.from()] + e.weight() < dist[e.to()]) {
                    dist[e.to()] = dist[e.from()] + e.weight();
                    prev[e.to()] = e.from();
                    changed = true;
                }
            }
            if (!changed) break;
        }
        boolean[] affected = new boolean[N];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        for (Edge e : edges) {
            if (dist[e.from()] != INF && dist[e.from()] + e.weight() < dist[e.to()] && !affected[e.to()]) {
                affected[e.to()] = true;
                queue.add(e.to());
            }
        }
        List<List<Edge>> graph = adjacency(edges, false);
        while (!queue.isEmpty()) {
            int v = queue.remove();
            for (Edge e : graph.get(v)) {
                if (!affected[e.to()]) {
                    affected[e.to()] = true;
                    queue.add(e.to());
                }
            }
        }
        return new BellmanResult(new Paths(dist, prev), affected);
    }

    static long[][] floydWarshall(List<Edge> edges) {
        long[][] dist = new long[N][N];
        for (int i = 0; i < N; i++) {
            Arrays.fill(dist[i], INF);
            dist[i][i] = 0;
        }
        for (Edge e : edges) {
            dist[e.from()][e.to()] = Math.min(dist[e.from()][e.to()], e.weight());
        }
        for (int k = 0; k < N; k++) {
            for (int i = 0; i < N; i++) {
                for (int j = 0; j < N; j++) {
                    if (dist[i][k] != INF && dist[k][j] != INF) {
                        dist[i][j] = Math.min(dist[i][j], dist[i][k] + dist[k][j]);
                    }
                }
            }
        }
        return dist;
    }

    static List<Edge> prim(List<Edge> edges, int start) {
        List<List<Edge>> graph = adjacency(edges, true);
        List<Edge> tree = new ArrayList<>();
        boolean[] visited = new boolean[N];
        PriorityQueue<Edge> queue = new PriorityQueue<>(Comparator.comparingInt(Edge::weight));
        visited[start] = true;
        queue.addAll(graph.get(start));
        while (!queue.isEmpty() && tree.size() < N - 1) {
            Edge e = queue.poll();
            if (visited[e.to()]) continue;
            visited[e.to()] = true;
            tree.add(e);
            for (Edge next : graph.get(e.to())) {
                if (!visited[next.to()]) queue.add(next);
            }
        }
        return tree;
    }

    static class DSU {
        final int[] parent = new int[N];
        final int[] rank = new int[N];

        DSU() {
            for (int i = 0; i < N; i++) parent[i] = i;
        }

        int find(int v) {
            if (parent[v] != v) parent[v] = find(parent[v]);
            return parent[v];
        }

        boolean union(int a, int b) {
            a = find(a);
            b = find(b);
            if (a == b) return false;
            if (rank[a] < rank[b]) {
                parent[a] = b;
            } else {
                parent[b] = a;
                if (rank[a] == rank[b]) rank[a]++;
            }
            return true;
        }
    }

    static List<Edge> kruskal(List<Edge> edges) {
        List<Edge> sorted = new ArrayList<>(edges);
        sorted.sort(Comparator.comparingInt(Edge::weight));
        List<Edge> tree = new ArrayList<>();
        DSU dsu = new DSU();
        for (Edge e : sorted) {
            if (dsu.union(e.from(), e.to())) tree.add(e);
            if (tree.size() == N - 1) break;
        }
        return tree;
    }

    static String route(Paths paths, int start, int end) {
        if (paths.dist()[end] == INF) return "Нет пути";
        ArrayDeque<String> route = new ArrayDeque<>();
        for (int v = end; v != -1; v = paths.prev()[v]) {
            route.addFirst(name(v));
            if (v == start) return String.join(" → ", route);
        }
        return "Нет пути";
    }

    static String distance(long d) {
        return d == INF ? "∞" : Long.toString(d);
    }

    static void printMatrix(long[][] dist) {
        System.out.printf("%5s", "");
        for (int i = 0; i < N; i++) System.out.printf("%5s", name(i));
        System.out.println();
        for (int i = 0; i < N; i++) {
            System.out.printf("%5s", name(i));
            for (int j = 0; j < N; j++) System.out.printf("%5s", distance(dist[i][j]));
            System.out.println();
        }
    }

    static int cost(List<Edge> edges) {
        return edges.stream().mapToInt(Edge::weight).sum();
    }

    static boolean connected(List<Edge> edges) {
        DSU dsu = new DSU();
        for (Edge e : edges) dsu.union(e.from(), e.to());
        for (int i = 1; i < N; i++) {
            if (dsu.find(i) != dsu.find(0)) return false;
        }
        return true;
    }

    static void printTree(String title, List<Edge> tree) {
        System.out.println(title);
        for (Edge e : tree) {
            System.out.println(name(e.from()) + " — " + name(e.to()) + ": " + e.weight());
        }
        System.out.println("Стоимость: " + cost(tree) + " тыс. руб.");
        System.out.println("Все корпуса соединены: " + connected(tree));
        System.out.println("Ровно пять участков: " + (tree.size() == N - 1));
    }

    static List<Edge> bothDirections(List<Edge> edges) {
        List<Edge> result = new ArrayList<>();
        for (Edge e : edges) {
            result.add(e);
            result.add(new Edge(e.to(), e.from(), e.weight()));
        }
        return result;
    }

    public static void main(String[] args) {
        List<Edge> channels = List.of(
            new Edge(0, 1, 4), new Edge(0, 2, 2),
            new Edge(2, 1, 1), new Edge(1, 3, 5),
            new Edge(2, 3, 8), new Edge(3, 4, 2),
            new Edge(1, 4, 10), new Edge(4, 5, 3)
        );

        System.out.println("Часть 1. Маршруты\n\nДейкстра:");
        Paths shortest = dijkstra(channels, 0);
        for (int i = 0; i < N; i++) {
            System.out.println("A → " + name(i) + ": " + distance(shortest.dist()[i]) + " мс");
        }
        System.out.println("Маршрут A → F: " + route(shortest, 0, 5));

        System.out.println("\nБеллман — Форд:");
        List<Edge> bonus = new ArrayList<>();
        for (Edge e : channels) {
            bonus.add(e.from() == 3 && e.to() == 4 ? new Edge(3, 4, -2) : e);
        }
        BellmanResult before = bellmanFord(bonus, 0);
        System.out.println("Маршрут A → F: " + route(before.paths(), 0, 5));
        System.out.println("Минимальная стоимость: " + before.paths().dist()[5] + " баллов");
        bonus.add(new Edge(4, 1, -4));
        BellmanResult after = bellmanFord(bonus, 0);
        System.out.println("После добавления E → B (-4):");
        System.out.println("Конечная минимальная стоимость A → F: " +
            (after.affected()[5] ? "не существует" : distance(after.paths().dist()[5])));
        if (after.affected()[5]) {
            System.out.println("Цикл B → D → E → B имеет вес 5 - 2 - 4 = -1.");
            System.out.println("Он достижим из A, а из него достижим F. Каждый обход уменьшает стоимость на 1.");
        }

        System.out.println("\nФлойд — Уоршалл:");
        long[][] matrix = floydWarshall(channels);
        printMatrix(matrix);
        System.out.println("Строка A совпадает с Дейкстрой: " + Arrays.equals(matrix[0], shortest.dist()));

        List<Edge> cables = List.of(
            new Edge(0, 1, 6), new Edge(0, 2, 3), new Edge(1, 2, 2),
            new Edge(1, 3, 5), new Edge(2, 3, 4), new Edge(2, 4, 7),
            new Edge(3, 4, 2), new Edge(3, 5, 6), new Edge(4, 5, 3)
        );
        System.out.println("\nЧасть 2. Кабельная сеть\n");
        List<Edge> primTree = prim(cables, 0);
        List<Edge> kruskalTree = kruskal(cables);
        printTree("Прим (старт A):", primTree);
        System.out.println();
        printTree("Краскалл:", kruskalTree);
        System.out.println("Стоимость обоих деревьев совпадает: " + (cost(primTree) == cost(kruskalTree)));

        Paths full = dijkstra(bothDirections(cables), 0);
        Paths tree = dijkstra(bothDirections(primTree), 0);
        System.out.println("\nСравнение маршрутов A → B:");
        System.out.println("Полный граф: " + route(full, 0, 1) + ", стоимость " + full.dist()[1]);
        System.out.println("Дерево Прима: " + route(tree, 0, 1) + ", стоимость " + tree.dist()[1]);
        System.out.println("Кратчайший путь сохранён: " + (full.dist()[1] == tree.dist()[1]));
    }
}
