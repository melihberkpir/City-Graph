package project3;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
                    
    static CityGraph graph;
    
    public static void main(String[] args) {
        Scanner mainScanner = new Scanner(System.in);
        try {
            graph = new CityGraph(10);
            graph.readGraphFromFile("/Users/melih/NetBeansProjects/Project3/src/main/java/project3/graph.txt");
        } catch (IOException e) {
            System.err.println("Dosya okuma hatası: " + e.getMessage());
            return;
        }
        
        while (true) {
            printMenu();
            int choice = getIntInput("Choose what to do: ");
            
            switch (choice) {
                case 0:
                    System.out.println("Ending the program...");
                    mainScanner.close();
                    return;
                case 1:
                    findPath();
                    break;
                case 2:
                    dfsPath();
                    break;
                case 3:
                    bfsPath();
                    break;
                case 4:
                    checkCycle();
                    break;
                case 5:
                    countComponentVertices();
                    break;
                case 6:
                    checkAdjacent();
                    break;
                case 7:
                    findNeighbors();
                    break;
                case 8:
                    isThereAPath();
                    break;
                case 9:
                    numberOfSimplePaths();
                    break;
                case 10:
                    highestDegree();
                    break;
                case 11:
                    isDirected();
                    break;
                case 12:
                    shortest_lenght();
                    break;
                default:
                    System.out.println("Invalid choice!");
                    break;
            }
        }
    }
    
    private static void printMenu() {
        System.out.println("\n=== Graph processes ===");
        System.out.println("1. Find the shortest path between two cities ");
        System.out.println("2. Find path with DFS ");
        System.out.println("3. Find path with bfs ");
        System.out.println("4. Is there a cycle in the city? ");
        System.out.println("5. Number of components vertices ");
        System.out.println("6. Are those two cities neighbors? ");
        System.out.println("7. A citys neighbours ");
        System.out.println("8. Is there a path between two cities?");
        System.out.println("9. Number of simple paths");
        System.out.println("10. The vertex with the highest degree");
        System.out.println("11. Is the graph directed");
        System.out.println("12. What is the length of shortest path between two cities.");
        
        System.out.println("0. Exit");
    }
    
    private static void findPath() {
        String city1 = getStringInput("Starting city : ");
        String city2 = getStringInput("Destination city : ");
        
        List<String> path = graph.findPath(city1, city2);
        
        if (path.isEmpty()) {
            System.out.println("“v1 --x-- v2");
        } else {
            System.out.println("Shortest path: " + String.join(" -> ", path));
        }
    }
    private static void shortest_lenght(){
        String city1 = getStringInput("Starting city : ");
        String city2 = getStringInput("Destination city : ");
        int lenght =graph.whatIsShortestPathLength(city1, city2);
        System.out.println(lenght);
    }
    
    private static void dfsPath() {
        String city1 = getStringInput("Starting city : ");
        String city2 = getStringInput("Destination city : ");
        graph.DFSfromTo(city1, city2);
    }
    
    private static void bfsPath() {
        String city1 = getStringInput("Starting city: ");
        String city2 = getStringInput("Destination city: ");
        graph.BFSfromTo(city1, city2);
    }
    
    private static void checkCycle() {
        String city = getStringInput("City name: ");
        boolean hasCycle = graph.isThereACycle(city);
        if(hasCycle == true){
            System.out.println("There is a cycle.");
        }
        else{
            System.out.println("There is no cycle.");
        }
    }
    
    private static void countComponentVertices() {
        String city = getStringInput("City name: ");
        int count = graph.numberOfVerticesInComponent(city);
        if (count > 0) {
            System.out.println("Number of vertices: " + count);
        }
    }
    
    private static void checkAdjacent() {
        String city1 = getStringInput("First city: ");
        String city2 = getStringInput("Second city: ");
        boolean adjacent = graph.areTheyAdjacent(city1, city2);
        if(adjacent == true){
            System.out.println("These cities are neighbors.");
        }
        else{
            System.out.println("These cities are not neighbors.");
        }
    }
    
    private static void findNeighbors() {
        String city = getStringInput("City name: ");
        List<String> neighbors = graph.neighbors(city);
        if (neighbors.isEmpty()) {
            System.out.println("This city doesn't have any neighbours");
        } else {
            System.out.println("Neighbour cities: " + String.join(", ", neighbors));
        }
    }
    
    private static String getStringInput(String prompt){
        Scanner scanner = new Scanner(System.in);
        System.out.print(prompt);
        String input = scanner.nextLine();
        return input.toUpperCase();
    }
    
    private static int getIntInput(String prompt) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            try {
                System.out.print(prompt);
                int input = scanner.nextInt();
                return input;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number!");
            }
        }
    }
    
    private static void isThereAPath(){
        String city1 = getStringInput("Starting city : ");
        String city2 = getStringInput("Destination city : ");
        
        List<String> path = graph.findPath(city1, city2);
        
        if (path.isEmpty()) {
            System.out.println("Path not found!");
        }
        else{
            System.out.println("There is a path.");
        }
    }
    
    private static void numberOfSimplePaths(){
        String city1 = getStringInput("Starting city : ");
        String city2 = getStringInput("Destination city : ");
        
        int num = graph.numberOfSimplePaths(city1, city2);
        
        System.out.println("Number of simple paths are: " + num);
    }
    
    private static void highestDegree(){
        String hd = graph.highestDegree();
        
        System.out.println("The highest degree vertex is: " + hd);
    }
    
    private static void isDirected(){
        boolean d = graph.isDirected();
        if(d == true){
        System.out.println("The graph is directed.");
        }
        else{
            System.out.println("The graph is not directed.");
        }
    }
} 