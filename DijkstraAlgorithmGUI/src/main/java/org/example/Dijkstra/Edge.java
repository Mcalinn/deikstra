package org.example.Dijkstra;

public class Edge {
    private final String source;
    private final String dest;
    private final int weight;

    public Edge(String source, String dest, int weight) {
        this.source = source;
        this.dest = dest;
        this.weight = weight;
    }

    public String getSource() {
        return source;
    }

    public String getDest() {
        return dest;
    }

    public int getWeight() {
        return weight;
    }

    @Override
    public String toString() {
        return source + " -> " + dest + " (Вес: " + weight + ")";
    }
}
