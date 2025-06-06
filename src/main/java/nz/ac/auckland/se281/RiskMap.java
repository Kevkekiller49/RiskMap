package nz.ac.auckland.se281;

import java.util.*;

public class RiskMap {

  private Map<String, List<String>> adjacencyMap;

  public RiskMap(Map<String, Country> countriesMap, Map<String, List<String>> adjacencyMap) {
    // countriesMap parameter can be removed from the constructor if not needed elsewhere
    this.adjacencyMap = adjacencyMap;
  }

  // Returns the shortest path from source to destination as a list of country names
  public List<String> findShortestPath(String source, String destination) {
    Queue<List<String>> queue = new LinkedList<>();
    Set<String> visited = new HashSet<>();
    List<String> startPath = new ArrayList<>();
    startPath.add(source);
    queue.add(startPath);
    visited.add(source);

    while (!queue.isEmpty()) {
      List<String> path = queue.poll();
      String last = path.get(path.size() - 1);

      if (last.equals(destination)) {
        return path;
      }

      List<String> neighbors = adjacencyMap.get(last);
      if (neighbors != null) {
        for (String neighbor : neighbors) {
          if (!visited.contains(neighbor)) {
            visited.add(neighbor);
            List<String> newPath = new ArrayList<>(path);
            newPath.add(neighbor);
            queue.add(newPath);
          }
        }
      }
    }
    return null; // No path found
  }
}
