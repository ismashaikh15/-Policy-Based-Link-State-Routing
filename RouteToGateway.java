import java.util.*;

public class RouteToGateway {

    static final int INF = Integer.MAX_VALUE / 4;

    static class DijkstraResult {
        int[] dist;
        int[] parent;

        DijkstraResult(int[] dist, int[] parent) {
            this.dist = dist;
            this.parent = parent;
        }
    }

    static int[][] transposeGraph(int[][] graph) {
        int n = graph.length;
        int[][] t = new int[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                t[j][i] = graph[i][j];
            }
        }

        return t;
    }

    static int[][] buildPolicyGraph(int[][] graph, boolean[] isGateway) {
        int n = graph.length;
        int[][] policyGraph = new int[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                policyGraph[i][j] = graph[i][j];
            }
        }

        // Gateways cannot be intermediate nodes.
        // Remove all outgoing edges from gateways so paths can end at a gateway
        // but cannot continue through one.
        for (int g = 0; g < n; g++) {
            if (isGateway[g]) {
                for (int j = 0; j < n; j++) {
                    if (g == j) {
                        policyGraph[g][j] = 0;
                    } else {
                        policyGraph[g][j] = -1;
                    }
                }
            }
        }

        return policyGraph;
    }

    static DijkstraResult dijkstra(int[][] graph, int src) {
        int n = graph.length;

        int[] dist = new int[n];
        int[] parent = new int[n];
        boolean[] visited = new boolean[n];

        Arrays.fill(dist, INF);
        Arrays.fill(parent, -1);
        dist[src] = 0;

        for (int count = 0; count < n; count++) {
            int u = -1;
            int best = INF;

            for (int i = 0; i < n; i++) {
                if (!visited[i] && dist[i] < best) {
                    best = dist[i];
                    u = i;
                }
            }

            if (u == -1) {
                break;
            }

            visited[u] = true;

            for (int v = 0; v < n; v++) {
                if (graph[u][v] != -1 && !visited[v]) {
                    int newDist = dist[u] + graph[u][v];

                    if (newDist < dist[v]) {
                        dist[v] = newDist;
                        parent[v] = u;
                    }
                }
            }
        }

        return new DijkstraResult(dist, parent);
    }

    static int getNextHopFromSourceToSA(int source, int sa, int[] parentToSA) {
        if (source == sa) {
            return -1;
        }

        int current = source;
        int next = parentToSA[current];

        if (next == -1) {
            return -1;
        }

        while (next != sa) {
            current = next;
            next = parentToSA[current];

            if (next == -1) {
                return -1;
            }
        }

        return parentToSA[source];
    }

    static int getNextHopFromSAToGateway(int sa, int gateway, int[] parentFromSA) {
        if (sa == gateway) {
            return -1;
        }

        int current = gateway;

        if (parentFromSA[current] == -1) {
            return -1;
        }

        while (parentFromSA[current] != sa) {
            current = parentFromSA[current];
            if (current == -1) {
                return -1;
            }
        }

        return current;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int n = sc.nextInt();
        int[][] graph = new int[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                graph[i][j] = sc.nextInt();
            }
        }

        sc.nextLine();

        String[] gatewayLine = sc.nextLine().trim().split("\\s+");
        int[] gateways = new int[gatewayLine.length];
        boolean[] isGateway = new boolean[n];

        for (int i = 0; i < gateways.length; i++) {
            gateways[i] = Integer.parseInt(gatewayLine[i]) - 1;
            isGateway[gateways[i]] = true;
        }

        int sa = sc.nextInt() - 1;

        int[][] policyGraph = buildPolicyGraph(graph, isGateway);
        int[][] transposePolicyGraph = transposeGraph(policyGraph);

        DijkstraResult fromSA = dijkstra(policyGraph, sa);
        DijkstraResult toSA = dijkstra(transposePolicyGraph, sa);

        for (int router = 0; router < n; router++) {
            if (isGateway[router]) {
                continue;
            }

            System.out.println("Forwarding Table for " + (router + 1));
            System.out.println("To Cost Next Hop");

            for (int gateway : gateways) {
                if (toSA.dist[router] >= INF || fromSA.dist[gateway] >= INF) {
                    System.out.println((gateway + 1) + " -1 -1");
                } else {
                    int totalCost = toSA.dist[router] + fromSA.dist[gateway];
                    int nextHop;

                    if (router == sa) {
                        nextHop = getNextHopFromSAToGateway(sa, gateway, fromSA.parent);
                    } else {
                        nextHop = getNextHopFromSourceToSA(router, sa, toSA.parent);
                    }

                    if (nextHop == -1) {
                        System.out.println((gateway + 1) + " -1 -1");
                    } else {
                        System.out.println((gateway + 1) + " " + totalCost + " " + (nextHop + 1));
                    }
                }
            }
        }

        sc.close();
    }
}