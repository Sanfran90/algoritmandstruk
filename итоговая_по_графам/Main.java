import java.util.*;

public class Main {
    static final int INF = Integer.MAX_VALUE / 2;
    static final String NAMES = "ABCDEF";
    static final int N = 6;

    static int[][] delays = {
            {0, 1, 4}, {0, 2, 2}, {2, 1, 1}, {1, 3, 5},
            {2, 3, 8}, {3, 4, 2}, {1, 4, 10}, {4, 5, 3}
    };

    static int[][] cables = {
            {0, 1, 6}, {0, 2, 3}, {1, 2, 2}, {1, 3, 5}, {2, 3, 4},
            {2, 4, 7}, {3, 4, 2}, {3, 5, 6}, {4, 5, 3}
    };

    record Result(int[] dist, int[] prev, boolean negativeCycle) {}

    static Result dijkstra(int n, int[][] edges, int src) {
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) adj.get(e[0]).add(new int[]{e[1], e[2]});
        int[] dist = new int[n];
        int[] prev = new int[n];
        Arrays.fill(dist, INF);
        Arrays.fill(prev, -1);
        dist[src] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        pq.add(new int[]{src, 0});
        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int u = cur[0];
            if (cur[1] > dist[u]) continue;
            for (int[] e : adj.get(u)) {
                int v = e[0];
                int nd = dist[u] + e[1];
                if (nd < dist[v]) {
                    dist[v] = nd;
                    prev[v] = u;
                    pq.add(new int[]{v, nd});
                }
            }
        }
        return new Result(dist, prev, false);
    }

    static Result bellmanFord(int n, int[][] edges, int src) {
        int[] dist = new int[n];
        int[] prev = new int[n];
        Arrays.fill(dist, INF);
        Arrays.fill(prev, -1);
        dist[src] = 0;
        for (int i = 0; i < n - 1; i++) {
            boolean changed = false;
            for (int[] e : edges) {
                if (dist[e[0]] != INF && dist[e[0]] + e[2] < dist[e[1]]) {
                    dist[e[1]] = dist[e[0]] + e[2];
                    prev[e[1]] = e[0];
                    changed = true;
                }
            }
            if (!changed) break;
        }
        boolean negativeCycle = false;
        for (int[] e : edges) {
            if (dist[e[0]] != INF && dist[e[0]] + e[2] < dist[e[1]]) {
                negativeCycle = true;
                break;
            }
        }
        return new Result(dist, prev, negativeCycle);
    }

    static int[][] floydWarshall(int n, int[][] edges) {
        int[][] d = new int[n][n];
        for (int[] row : d) Arrays.fill(row, INF);
        for (int i = 0; i < n; i++) d[i][i] = 0;
        for (int[] e : edges) d[e[0]][e[1]] = Math.min(d[e[0]][e[1]], e[2]);
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    if (d[i][k] != INF && d[k][j] != INF && d[i][k] + d[k][j] < d[i][j])
                        d[i][j] = d[i][k] + d[k][j];
        return d;
    }

    static List<int[]> prim(int n, int[][] edges, int start) {
        int[][] w = new int[n][n];
        for (int[] row : w) Arrays.fill(row, INF);
        for (int[] e : edges) {
            w[e[0]][e[1]] = e[2];
            w[e[1]][e[0]] = e[2];
        }
        boolean[] used = new boolean[n];
        int[] best = new int[n];
        int[] from = new int[n];
        Arrays.fill(best, INF);
        Arrays.fill(from, -1);
        best[start] = 0;
        List<int[]> result = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            int u = -1;
            for (int v = 0; v < n; v++)
                if (!used[v] && (u == -1 || best[v] < best[u])) u = v;
            if (best[u] == INF) break;
            used[u] = true;
            if (from[u] != -1) result.add(new int[]{from[u], u, best[u]});
            for (int v = 0; v < n; v++) {
                if (!used[v] && w[u][v] < best[v]) {
                    best[v] = w[u][v];
                    from[v] = u;
                }
            }
        }
        return result;
    }

    static int find(int[] parent, int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    static List<int[]> kruskal(int n, int[][] edges) {
        int[][] sorted = edges.clone();
        Arrays.sort(sorted, Comparator.comparingInt(e -> e[2]));
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        List<int[]> result = new ArrayList<>();
        for (int[] e : sorted) {
            int a = find(parent, e[0]);
            int b = find(parent, e[1]);
            if (a != b) {
                parent[a] = b;
                result.add(e);
            }
        }
        return result;
    }

    static int[][] both(int[][] edges) {
        int[][] r = new int[edges.length * 2][];
        for (int i = 0; i < edges.length; i++) {
            r[2 * i] = edges[i];
            r[2 * i + 1] = new int[]{edges[i][1], edges[i][0], edges[i][2]};
        }
        return r;
    }

    static int[][] listToArray(List<int[]> list) {
        return list.toArray(new int[0][]);
    }

    static int total(List<int[]> edges) {
        int s = 0;
        for (int[] e : edges) s += e[2];
        return s;
    }

    static boolean connectsAll(int n, List<int[]> edges) {
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        for (int[] e : edges) parent[find(parent, e[0])] = find(parent, e[1]);
        int root = find(parent, 0);
        for (int i = 1; i < n; i++) if (find(parent, i) != root) return false;
        return true;
    }

    static String path(int[] prev, int target) {
        LinkedList<Integer> p = new LinkedList<>();
        for (int v = target; v != -1; v = prev[v]) p.addFirst(v);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < p.size(); i++) {
            if (i > 0) sb.append(" -> ");
            sb.append(NAMES.charAt(p.get(i)));
        }
        return sb.toString();
    }

    static String val(int x) {
        return x >= INF ? "∞" : String.valueOf(x);
    }

    static int[][] withWeight(int[][] edges, int from, int to, int weight) {
        int[][] r = new int[edges.length][];
        for (int i = 0; i < edges.length; i++) {
            r[i] = edges[i].clone();
            if (r[i][0] == from && r[i][1] == to) r[i][2] = weight;
        }
        return r;
    }

    static int[][] plusEdge(int[][] edges, int[] extra) {
        int[][] r = Arrays.copyOf(edges, edges.length + 1);
        r[edges.length] = extra;
        return r;
    }

    static void printEdges(List<int[]> edges) {
        for (int[] e : edges)
            System.out.println("  " + NAMES.charAt(e[0]) + " — " + NAMES.charAt(e[1]) + "  " + e[2]);
        System.out.println("  Общая стоимость: " + total(edges));
    }

    static void checkMst(String name, List<int[]> edges, int otherCost) {
        System.out.println("Проверка " + name + ":");
        System.out.println("  соединены все корпуса: " + connectsAll(N, edges));
        System.out.println("  ровно пять участков: " + (edges.size() == 5));
        System.out.println("  стоимость совпадает со вторым алгоритмом: " + (total(edges) == otherCost));
    }

    public static void main(String[] args) {
        System.out.println("ЧАСТЬ 1");
        System.out.println();

        System.out.println("Дейкстра (задержки, мс):");
        Result dj = dijkstra(N, delays, 0);
        for (int i = 0; i < N; i++)
            System.out.println("  A -> " + NAMES.charAt(i) + ": " + val(dj.dist()[i]));
        System.out.println("  Маршрут A -> F: " + path(dj.prev(), 5));
        System.out.println();

        System.out.println("Беллман — Форд (D -> E = -2):");
        int[][] costs = withWeight(delays, 3, 4, -2);
        Result bf = bellmanFord(N, costs, 0);
        for (int i = 0; i < N; i++)
            System.out.println("  A -> " + NAMES.charAt(i) + ": " + val(bf.dist()[i]));
        System.out.println("  Отрицательный цикл: " + (bf.negativeCycle() ? "да" : "нет"));
        System.out.println("  Самый дешёвый маршрут A -> F: " + path(bf.prev(), 5) + ", стоимость " + bf.dist()[5]);
        System.out.println();

        System.out.println("Беллман — Форд (добавлен E -> B = -4):");
        int[][] costs2 = plusEdge(costs, new int[]{4, 1, -4});
        Result bf2 = bellmanFord(N, costs2, 0);
        System.out.println("  Отрицательный цикл: " + (bf2.negativeCycle() ? "да" : "нет"));
        if (bf2.negativeCycle()) {
            int cycle = 5 + (-2) + (-4);
            System.out.println("  Цикл B -> D -> E -> B имеет вес " + cycle + ", он достижим из A, а из E достижим F.");
            System.out.println("  Каждый обход цикла уменьшает стоимость, поэтому конечной минимальной стоимости A -> F не существует.");
        } else {
            System.out.println("  Стоимость A -> F: " + bf2.dist()[5]);
        }
        System.out.println();

        System.out.println("Флойд — Уоршалл (исходные задержки):");
        int[][] fw = floydWarshall(N, delays);
        System.out.print("     ");
        for (int j = 0; j < N; j++) System.out.printf("%4s", NAMES.charAt(j));
        System.out.println();
        for (int i = 0; i < N; i++) {
            System.out.print("  " + NAMES.charAt(i) + "  ");
            for (int j = 0; j < N; j++) System.out.printf("%4s", val(fw[i][j]));
            System.out.println();
        }
        System.out.println("  Строка A совпадает с Дейкстрой: " + Arrays.equals(fw[0], dj.dist()));
        System.out.println();

        System.out.println("ЧАСТЬ 2");
        System.out.println();

        System.out.println("Алгоритм Прима (старт в A):");
        List<int[]> primTree = prim(N, cables, 0);
        printEdges(primTree);
        System.out.println();

        System.out.println("Алгоритм Краскалла:");
        List<int[]> kruskalTree = kruskal(N, cables);
        printEdges(kruskalTree);
        System.out.println();

        checkMst("Прима", primTree, total(kruskalTree));
        checkMst("Краскалла", kruskalTree, total(primTree));
        System.out.println();

        System.out.println("Путь A -> B:");
        Result full = dijkstra(N, both(cables), 0);
        Result tree = dijkstra(N, both(listToArray(primTree)), 0);
        System.out.println("  В полном графе: " + path(full.prev(), 1) + ", вес " + full.dist()[1]);
        System.out.println("  В дереве Прима: " + path(tree.prev(), 1) + ", вес " + tree.dist()[1]);
        System.out.println("  Остаётся кратчайшим: " + (full.dist()[1] == tree.dist()[1]));
    }
}