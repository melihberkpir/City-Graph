package project3;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class CityGraph {

    private LinkedList<Edge>[] adjacencyList;
    private int numVertices;
    private int numEdges;
    private HashTable<String, Integer> cityToVertex;
    private ArrayList<City> cities;

    public CityGraph(int vertices) {
        this.numVertices = vertices;
        this.numEdges = 0;
        adjacencyList = new LinkedList[vertices];
        cityToVertex = new HashTable<>(vertices);
        cities = new ArrayList<>();

        for (int i = 0; i < vertices; i++) {
            adjacencyList[i] = new LinkedList<>();
        }
    }

    public void addEdge(int source, int destination, double distance) {
        if (source >= 0 && source < numVertices
                && destination >= 0 && destination < numVertices) {
            adjacencyList[source].add(new Edge(destination, distance));
            numEdges++;
        }
    }


    public void readGraphFromFile(String filename) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String firstLine = reader.readLine();
            ArrayList<String> uniqueVertices = new ArrayList<>();
            
            // Tüm dosyayı oku ve benzersiz vertex'leri topla
            BufferedReader countReader = new BufferedReader(new FileReader(filename));
            String line;
            while ((line = countReader.readLine()) != null) {
                String[] parts = line.split("->");
                String source = parts[0].trim();
                
                // Eğer kaynak şehir daha önce eklenmemişse ekle
                if (!uniqueVertices.contains(source)) {
                    uniqueVertices.add(source);
                }
                
                String[] destinations = parts[1].trim().split(",");
                for (String dest : destinations) {
                    String destCity = dest.trim().split(":")[0].trim();
                    // Eğer hedef şehir daha önce eklenmemişse ekle
                    if (!uniqueVertices.contains(destCity)) {
                        uniqueVertices.add(destCity);
                    }
                }
            }
            
            // Graf boyutunu ayarla
            numVertices = uniqueVertices.size();
            adjacencyList = new LinkedList[numVertices];
            cityToVertex = new HashTable<>(numVertices);
            cities = new ArrayList<>();
            
            // Vertex'leri hazırla
            for (int i = 0; i < uniqueVertices.size(); i++) {
                String cityName = uniqueVertices.get(i);
                City city = new City(cityName, i);
                cities.add(city);
                cityToVertex.put(cityName, i);
                adjacencyList[i] = new LinkedList<>();
            }
            
            // Kenarları oku ve ekle
            BufferedReader edgeReader = new BufferedReader(new FileReader(filename));
            while ((line = edgeReader.readLine()) != null) {
                String[] parts = line.split("->");
                String sourceCity = parts[0].trim();
                String[] destinations = parts[1].trim().split(",");
                
                for (int i = 0; i < destinations.length; i++) {
                    String[] destParts = destinations[i].trim().split(":");
                    String destCity = destParts[0].trim();
                    double distance = Double.parseDouble(destParts[1].trim());
                    
                    int sourceId = cityToVertex.get(sourceCity);
                    int destId = cityToVertex.get(destCity);
                    addEdge(sourceId, destId, distance);
                }
            }
        }
    }

    
    public List<String> findPath(String city1, String city2) {
        int start = cityToVertex.get(city1);
        int end = cityToVertex.get(city2);
        boolean[] visited = new boolean[numVertices];
        List<String> currentPath = new ArrayList<>();
        List<String> shortestPath = new ArrayList<>();
        double[] shortestDistance = {Double.MAX_VALUE};

        // İlk şehri ekle
        currentPath.add(city1);
        visited[start] = true;  // Başlangıç noktasını visited yap
        findShortestPathUtil(start, end, visited, currentPath, shortestPath, 0.0, shortestDistance);

        return shortestPath;
    }

    private void findShortestPathUtil(int current, int end, boolean[] visited, 
                                    List<String> currentPath, List<String> shortestPath, 
                                    double currentDistance, double[] shortestDistance) {
        // Eğer mevcut mesafe en kısa mesafeden büyükse, bu yolu araştırmayı bırak
        if (currentDistance >= shortestDistance[0]) {
            return;
        }

        // Hedefe ulaştıysak
        if (current == end) {
            shortestDistance[0] = currentDistance;
            shortestPath.clear();
            shortestPath.addAll(currentPath);
            return;
        }

        // Tüm komşuları kontrol et
        for (Edge edge : adjacencyList[current]) {
            int neighbor = edge.getDestinationVertex();
            if (!visited[neighbor]) {
                visited[neighbor] = true;  // Ziyaret edildi olarak işaretle
                currentPath.add(cities.get(neighbor).getName());
                
                findShortestPathUtil(neighbor, end, visited, currentPath, shortestPath, 
                                   currentDistance + edge.getDistance(), shortestDistance);
                
                // Backtrack
                currentPath.remove(currentPath.size() - 1);
                visited[neighbor] = false;  // Ziyaret işaretini kaldır
            }
        }
    }



    public void DFSfromTo(String city1, String city2) {
        int start = cityToVertex.get(city1);
        int end = cityToVertex.get(city2);
        boolean[] visited = new boolean[numVertices];
        List<Integer> path = new ArrayList<>();

        if (DFSUtil(start, end, visited, path)) {
            System.out.println("Path found with DFS: ");
            for (int i = 0; i < path.size(); i++) {
                System.out.print(cities.get(path.get(i)).getName());
                if (i < path.size() - 1) {
                    System.out.print(" -> ");
                }
            }
            System.out.println();
        } else {
            System.out.println("No path found!");
        }
    }

    private boolean DFSUtil(int current, int end, boolean[] visited, List<Integer> path) {
        visited[current] = true;
        path.add(current);

        if (current == end) {
            return true;
        }

        for (int i = 0; i < adjacencyList[current].size(); i++) {
            Edge edge = adjacencyList[current].get(i);
            int dest = edge.getDestinationVertex();
            if (!visited[dest]) {
                if (DFSUtil(dest, end, visited, path)) {
                    return true;
                }
            }
        }

        path.remove(path.size() - 1);
        return false;
    }

    public void BFSfromTo(String city1, String city2) {
        int start = cityToVertex.get(city1);
        int end = cityToVertex.get(city2);
        boolean[] visited = new boolean[numVertices];
        int[] parent = new int[numVertices];
        LinkedList<Integer> queue = new LinkedList<>();

        for (int i = 0; i < numVertices; i++) {
            parent[i] = -1;
        }

        visited[start] = true;
        queue.add(start);

        while (!queue.isEmpty()) {
            int current = queue.removeFirst();

            if (current == end) {
                // Yolu yazdır
                List<String> path = new ArrayList<>();
                for (int v = end; v != -1; v = parent[v]) {
                    path.add(0, cities.get(v).getName());
                }
                System.out.println("Path found with BFS: " + String.join(" -> ", path));
                return;
            }

            for (int i = 0; i < adjacencyList[current].size(); i++) {
                Edge edge = adjacencyList[current].get(i);
                int dest = edge.getDestinationVertex();
                if (!visited[dest]) {
                    visited[dest] = true;
                    parent[dest] = current;
                    queue.add(dest);
                }
            }
        }
        System.out.println("Path not found!");
    }

    public boolean isThereACycle(String city) {
        int start = cityToVertex.get(city);
        boolean[] visited = new boolean[numVertices];
        boolean[] recStack = new boolean[numVertices];

        return isCyclicUtil(start, visited, recStack);
    }

    private boolean isCyclicUtil(int v, boolean[] visited, boolean[] recStack) {
        if (recStack[v]) {
            return true;
        }
        if (visited[v]) {
            return false;
        }

        visited[v] = true;
        recStack[v] = true;

        for (int i = 0; i < adjacencyList[v].size(); i++) {
            Edge edge = adjacencyList[v].get(i);
            if (isCyclicUtil(edge.getDestinationVertex(), visited, recStack)) {
                return true;
            }
        }

        recStack[v] = false;
        return false;
    }

    public int numberOfVerticesInComponent(String city) {
        int start = cityToVertex.get(city);
        boolean[] visited = new boolean[numVertices];
        return countComponent(start, visited);
    }

    private int countComponent(int v, boolean[] visited) {
        int count = 1;
        visited[v] = true;

        for (int i = 0; i < adjacencyList[v].size(); i++) {
            Edge edge = adjacencyList[v].get(i);
            if (!visited[edge.getDestinationVertex()]) {
                count += countComponent(edge.getDestinationVertex(), visited);
            }
        }
        return count;
    }

    public boolean areTheyAdjacent(String city1, String city2) {
        int v1 = cityToVertex.get(city1);
        int v2 = cityToVertex.get(city2);

        for (int i = 0; i < adjacencyList[v1].size(); i++) {
            if (adjacencyList[v1].get(i).getDestinationVertex() == v2) {
                return true;
            }
        }
        return false;
    }

    public List<String> neighbors(String city) {
        int vertex = cityToVertex.get(city);
        List<String> neighborList = new ArrayList<>();

        for (int i = 0; i < adjacencyList[vertex].size(); i++) {
            Edge edge = adjacencyList[vertex].get(i);
            neighborList.add(cities.get(edge.getDestinationVertex()).getName());
        }
        return neighborList;
    }

    public boolean isThereAPath(String v1, String v2) {
        int start = cityToVertex.get(v1);
        int end = cityToVertex.get(v2);
        boolean[] visited = new boolean[numVertices];

        return isThereAPathUtil(start, end, visited);
    }

    private boolean isThereAPathUtil(int current, int end, boolean[] visited) {
        if (current == end) {
            return true;
        }
        visited[current] = true;

        for (int i = 0; i < adjacencyList[current].size(); i++) {
            Edge edge = adjacencyList[current].get(i);
            if (!visited[edge.getDestinationVertex()]) {
                if (isThereAPathUtil(edge.getDestinationVertex(), end, visited)) {
                    return true;
                }
            }
        }
        return false;
    }

    public int whatIsShortestPathLength(String v1, String v2) {
        List<String> path = findPath(v1, v2);
        if (path.isEmpty()) {
            return -1;
        }
        
        int totalDistance = 0;
        // Yoldaki ardışık şehirler arasındaki mesafeleri topla
        for (int i = 0; i < path.size() - 1; i++) {
            String currentCity = path.get(i);
            String nextCity = path.get(i + 1);
            totalDistance += getDistance(currentCity, nextCity);
        }
        return totalDistance;
    }

    // Yardımcı metod - iki şehir arasındaki mesafeyi döndürür
    private double getDistance(String city1, String city2) {
        // Her iki şehrin de vertex'lerini al
        int sourceVertex = cityToVertex.get(city1);
        int targetVertex = cityToVertex.get(city2);
        
        // sourceVertex'in kenar listesini al
        LinkedList<Edge> edges = adjacencyList[sourceVertex];
        
        // Kenarları dolaş
        for (Edge edge : edges) {
            // Eğer hedef vertex'i bulduysan mesafeyi döndür
            if (edge.getDestinationVertex() == targetVertex) {
                return edge.getDistance();
            }
        }
        
        // Bağlantı bulunamadıysa -1 döndür
        return -1;
    }

    public int numberOfSimplePaths(String v1, String v2) {
        int start = cityToVertex.get(v1);
        int end = cityToVertex.get(v2);
        boolean[] visited = new boolean[numVertices];
        return countPaths(start, end, visited);
    }

    private int countPaths(int current, int end, boolean[] visited) {
        if (current == end) {
            return 1;
        }

        visited[current] = true;
        int count = 0;

        for (int i = 0; i < adjacencyList[current].size(); i++) {
            Edge edge = adjacencyList[current].get(i);
            if (!visited[edge.getDestinationVertex()]) {
                count += countPaths(edge.getDestinationVertex(), end, visited);
            }
        }

        visited[current] = false;
        return count;
    }

    public String highestDegree() {
        int maxDegree = -1;
        int maxVertex = -1;

        for (int i = 0; i < numVertices; i++) {
            int outDegree = adjacencyList[i].size();  // Dışa giden kenarlar
            int inDegree = 0;  // İçe gelen kenarlar
            
            // İçe gelen kenarları say
            for (int j = 0; j < numVertices; j++) {
                for (int k = 0; k < adjacencyList[j].size(); k++) {
                    if (adjacencyList[j].get(k).getDestinationVertex() == i) {
                        inDegree++;
                    }
                }
            }
            
            int totalDegree = inDegree + outDegree;  // Toplam derece
            
            if (totalDegree > maxDegree) {
                maxDegree = totalDegree;
                maxVertex = i;
            }
        }

        return cities.get(maxVertex).getName();
    }

    public boolean isDirected() {
        for (int i = 0; i < numVertices; i++) {
            for (int j = 0; j < adjacencyList[i].size(); j++) {
                boolean hasReverse = false;
                Edge edge = adjacencyList[i].get(j);
                int dest = edge.getDestinationVertex();

                for (int k = 0; k < adjacencyList[dest].size(); k++) {
                    Edge reverseEdge = adjacencyList[dest].get(k);
                    if (reverseEdge.getDestinationVertex() == i) {
                        hasReverse = true;
                        break;
                    }
                }

                if (!hasReverse) {
                    return true;
                }
            }
        }
        return false;
    }

}
