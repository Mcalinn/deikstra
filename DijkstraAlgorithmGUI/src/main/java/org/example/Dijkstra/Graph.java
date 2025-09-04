package org.example.Dijkstra;

import java.util.*;

public class Graph {
    private final Map<String, List<Edge>> adjList = new HashMap<>();

    public void addVertex(String vertex) {
        adjList.putIfAbsent(vertex, new ArrayList<>());
    }

    public boolean containsVertex(String vertex) {
        return adjList.containsKey(vertex);
    }

    public void addEdge(String source, String dest, int weight) {
        if (!adjList.containsKey(source)) {
            addVertex(source);
        }
        if (!adjList.containsKey(dest)) {
            addVertex(dest);
        }
        adjList.get(source).add(new Edge(source, dest, weight));
    }

    // Удаление вершины и всех связанных с ней рёбер
    public void removeVertex(String vertex) {
        adjList.remove(vertex);
        for (List<Edge> edges : adjList.values()) {
            edges.removeIf(edge -> edge.getDest().equals(vertex));
        }
    }

    // Удаление ребра
    public void removeEdge(String source, String dest, int weight) {
        List<Edge> edges = adjList.get(source);
        if (edges != null) {
            edges.removeIf(edge -> edge.getDest().equals(dest) && edge.getWeight() == weight);
        }
    }

    // Алгоритм Дейкстры
    public Map<String, Integer> dijkstra(String start) {
        Map<String, Integer> distances = new HashMap<>();
        for (String vertex : adjList.keySet()) {
            distances.put(vertex, Integer.MAX_VALUE);
        }
        distances.put(start, 0);

        PriorityQueue<Node> pq = new PriorityQueue<>();
        pq.add(new Node(start, 0));

        while (!pq.isEmpty()) {
            Node current = pq.poll();
            int currentDistance = distances.get(current.getVertex());
            if (current.getDistance() > currentDistance) {
                continue;
            }
            List<Edge> edges = adjList.get(current.getVertex());
            if (edges != null) {
                for (Edge edge : edges) {
                    int newDist = currentDistance + edge.getWeight();
                    if (newDist < distances.get(edge.getDest())) {
                        distances.put(edge.getDest(), newDist);
                        pq.add(new Node(edge.getDest(), newDist));
                    }
                }
            }
        }
        return distances;
    }

    // Возвращает список всех рёбер (для обновления GUI)
    public List<Edge> getEdges() {
        List<Edge> allEdges = new ArrayList<>();
        for (List<Edge> edges : adjList.values()) {
            allEdges.addAll(edges);
        }
        return allEdges;
    }
}
