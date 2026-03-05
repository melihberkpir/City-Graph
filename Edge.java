package project3;

public class Edge {
    private int destinationVertex;
    private double distance;
    
    public Edge(int destinationVertex, double weight) {
        this.destinationVertex = destinationVertex;
        this.distance = weight;
    }
    
    public int getDestinationVertex() {
        return destinationVertex;
    }
    
    public void setDestinationVertex(int destinationVertex) {
        this.destinationVertex = destinationVertex;
    }
    
    public double getDistance() {
        return distance;
    }
    
    public void setDistance(double weight) {
        this.distance = weight;
    }
    
    @Override
    public String toString() {
        return "(" + destinationVertex + ", distance: " + distance + ")";
    }
} 