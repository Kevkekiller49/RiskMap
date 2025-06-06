package nz.ac.auckland.se281;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * This class is the main entry point for the Risk map engine. It loads the map data, processes
 * commands, and manages country and route information.
 */
public class MapEngine {
  // Stores country name to Country object mapping
  private Map<String, Country> countriesMap = new HashMap<>();
  // Stores country name to list of neighboring country names
  private Map<String, List<String>> adjacencyMap = new HashMap<>();
  // Encapsulates graph logic for route finding
  private RiskMap riskMap;

  /** Constructs the MapEngine and loads the map data. */
  public MapEngine() {
    loadMap();
    riskMap = new RiskMap(countriesMap, adjacencyMap);
  }

  /**
   * Loads countries and adjacencies from files and populates the data structures. Invoked only once
   * during construction.
   */
  private void loadMap() {
    List<String> countries = Utils.readCountries();
    List<String> adjacencies = Utils.readAdjacencies();

    // Parse countries and populate countriesMap
    for (String line : countries) {
      String[] parts = line.split(",");
      String name = parts[0];
      String continent = parts[1];
      int fuel = Integer.parseInt(parts[2]);
      countriesMap.put(name, new Country(name, continent, fuel));
    }

    // Parse adjacencies and populate adjacencyMap
    for (String line : adjacencies) {
      String[] parts = line.split(",");
      String country = parts[0];
      List<String> neighbors = new ArrayList<>();
      for (int i = 1; i < parts.length; i++) {
        neighbors.add(parts[i]);
      }
      adjacencyMap.put(country, neighbors);
    }
  }

  /**
   * Handles the info-country command. Prompts the user for a country name, validates it, and prints
   * country information.
   */
  public void showInfoCountry() {
    while (true) {
      MessageCli.INSERT_COUNTRY.printMessage();
      String input = Utils.scanner.nextLine().trim();
      String formattedInput = Utils.capitalizeFirstLetterOfEachWord(input);
      try {
        Country country = getCountryOrThrow(formattedInput);
        List<String> neighbors = adjacencyMap.get(formattedInput);
        MessageCli.COUNTRY_INFO.printMessage(
            country.getName(),
            country.getContinent(),
            String.valueOf(country.getFuel()),
            neighbors.toString());
        break; // Exit loop on success
      } catch (InvalidCountryException e) {
        MessageCli.INVALID_COUNTRY.printMessage(formattedInput);
      }
    }
  }

  /**
   * Retrieves a Country object by name or throws an exception if not found.
   *
   * @param countryName the name of the country to retrieve
   * @return the Country object
   * @throws InvalidCountryException if the country does not exist
   */
  private Country getCountryOrThrow(String countryName) throws InvalidCountryException {
    Country country = countriesMap.get(countryName);
    if (country == null) {
      throw new InvalidCountryException(countryName);
    }
    return country;
  }

  /**
   * Handles the route command. Prompts for source and destination, finds the shortest path, and
   * prints route and fuel info.
   */
  public void showRoute() {
    String source = promptForValidCountry(MessageCli.INSERT_SOURCE);
    String destination = promptForValidCountry(MessageCli.INSERT_DESTINATION);

    // If source and destination are the same, no travel is needed
    if (source.equals(destination)) {
      MessageCli.NO_CROSSBORDER_TRAVEL.printMessage();
      return;
    }

    // Find the shortest route using RiskMap
    List<String> route = riskMap.findShortestPath(source, destination);
    if (route != null) {
      MessageCli.ROUTE_INFO.printMessage(route.toString());

      // Use LinkedHashMap to preserve order of first appearance for continents
      Map<String, Integer> continentFuel = new LinkedHashMap<>();
      for (int i = 0; i < route.size(); i++) {
        String countryName = route.get(i);
        Country country = countriesMap.get(countryName);
        String continent = country.getContinent();
        // Add continent if first appearance
        continentFuel.putIfAbsent(continent, 0);
        // Only add fuel for intermediate countries (not source or destination)
        if (i != 0 && i != route.size() - 1) {
          continentFuel.put(continent, continentFuel.get(continent) + country.getFuel());
        }
      }
      // Build continent info output string
      StringBuilder sb = new StringBuilder();
      sb.append("[");
      boolean first = true;
      for (Map.Entry<String, Integer> entry : continentFuel.entrySet()) {
        if (!first) {
          sb.append(", ");
        }
        sb.append(entry.getKey()).append(" (").append(entry.getValue()).append(")");
        first = false;
      }
      sb.append("]");
      MessageCli.CONTINENT_INFO.printMessage(sb.toString());

      // Calculate total fuel spent (excluding source and destination)
      int totalFuel = 0;
      for (int i = 1; i < route.size() - 1; i++) {
        String countryName = route.get(i);
        Country country = countriesMap.get(countryName);
        totalFuel += country.getFuel();
      }
      MessageCli.FUEL_INFO.printMessage(String.valueOf(totalFuel));

      // Find the continent with the most fuel spent (first in order if tie)
      String maxContinent = null;
      int maxFuel = -1;
      for (Map.Entry<String, Integer> entry : continentFuel.entrySet()) {
        if (entry.getValue() > maxFuel) {
          maxFuel = entry.getValue();
          maxContinent = entry.getKey();
        }
      }
      if (maxContinent != null) {
        MessageCli.FUEL_CONTINENT_INFO.printMessage(maxContinent + " (" + maxFuel + ")");
      }
    }
    // No else needed; valid input guarantees a path
  }

  /**
   * Prompts the user for a valid country name using the given prompt message. Keeps prompting until
   * a valid country is entered.
   *
   * @param prompt the MessageCli prompt to display
   * @return the validated and formatted country name
   */
  private String promptForValidCountry(MessageCli prompt) {
    // This method repeatedly prompts the user for a country name,
    // capitalizes it, and checks if it exists in the map.
    // If not, it prints an error and asks again.
    while (true) {
      prompt.printMessage();
      String input = Utils.scanner.nextLine().trim();
      String formattedInput = Utils.capitalizeFirstLetterOfEachWord(input);
      try {
        getCountryOrThrow(formattedInput);
        return formattedInput;
      } catch (InvalidCountryException e) {
        MessageCli.INVALID_COUNTRY.printMessage(formattedInput);
      }
    }
  }
}
