package nz.ac.auckland.se281;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * The RiskMap class encapsulates the graph structure of the Risk map. It provides methods for
 * finding the shortest path between countries using BFS.
 */
public class RiskMap {

  // Stores the adjacency list for each country
  private Map<String, List<String>> adjacencyMap;

  /**
   * Constructs a RiskMap with the given adjacency map.
   *
   * @param countriesMap the mapping of country names to Country objects (not used here)
   * @param adjacencyMap the mapping of country names to their neighboring countries
   */
  public RiskMap(Map<String, Country> countriesMap, Map<String, List<String>> adjacencyMap) {
    // countriesMap parameter can be removed from the constructor if not needed elsewhere
    this.adjacencyMap = adjacencyMap;
  }

  /**
   * Finds the shortest path between the source and destination countries using BFS.
   *
   * @param source the starting country name
   * @param destination the destination country name
   * @return a list of country names representing the shortest path, or null if no path exists
   */
  public List<String> findShortestPath(String source, String destination) {
    // Queue for BFS, each element is a path from source to current node
    Queue<List<String>> queue = new LinkedList<>();
    // Set to keep track of visited countries
    Set<String> visited = new HashSet<>();
    // Initialize the BFS with the source country
    List<String> startPath = new ArrayList<>();
    startPath.add(source);
    queue.add(startPath);
    visited.add(source);

    // Perform BFS
    while (!queue.isEmpty()) {
      List<String> path = queue.poll();
      String last = path.get(path.size() - 1);

      // If destination is reached, return the path
      if (last.equals(destination)) {
        return path;
      }

      // Explore neighbors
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
    // Return null if no path is found
    return null;
  }
}
