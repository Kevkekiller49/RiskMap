package nz.ac.auckland.se281;

import java.util.*;

/** This class is the main entry point. */
public class MapEngine {
  private Map<String, Country> countriesMap = new HashMap<>();
  private Map<String, List<String>> adjacencyMap = new HashMap<>();
  private RiskMap riskMap;

  public MapEngine() {
    loadMap();
    riskMap = new RiskMap(countriesMap, adjacencyMap);
  }

  /** invoked one time only when constracting the MapEngine class. */
  private void loadMap() {

    List<String> countries = Utils.readCountries();
    List<String> adjacencies = Utils.readAdjacencies();

    // Parse countries
    for (String line : countries) {
      String[] parts = line.split(",");
      String name = parts[0];
      String continent = parts[1];
      int fuel = Integer.parseInt(parts[2]);
      countriesMap.put(name, new Country(name, continent, fuel));
    }

    // Parse adjacencies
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

  /** this method is invoked when the user run the command info-country. */
  public void showInfoCountry() {
    while (true) {
      MessageCli.INSERT_COUNTRY.printMessage();
      String input = Utils.scanner.nextLine().trim();
      String formattedInput = Utils.capitalizeFirstLetterOfEachWord(input);
      try {
        Country country = getCountryOrThrow(formattedInput);
        List<String> neighbors = adjacencyMap.get(formattedInput);
        MessageCli.COUNTRY_INFO.printMessage(
            country.name, country.continent, String.valueOf(country.fuel), neighbors.toString());
        break; // Exit loop on success
      } catch (InvalidCountryException e) {
        MessageCli.INVALID_COUNTRY.printMessage(formattedInput);
      }
    }
  }

  private Country getCountryOrThrow(String countryName) throws InvalidCountryException {
    Country country = countriesMap.get(countryName);
    if (country == null) {
      throw new InvalidCountryException(countryName);
    }
    return country;
  }

  /** this method is invoked when the user run the command show-route. */
  public void showRoute() {
    String source = promptForValidCountry(MessageCli.INSERT_SOURCE);
    String destination = promptForValidCountry(MessageCli.INSERT_DESTINATION);

    if (source.equals(destination)) {
      MessageCli.NO_CROSSBORDER_TRAVEL.printMessage();
      return;
    }

    List<String> route = riskMap.findShortestPath(source, destination);
    if (route != null) {
      MessageCli.ROUTE_INFO.printMessage(route.toString());

      // Use LinkedHashMap to preserve order of first appearance
      Map<String, Integer> continentFuel = new LinkedHashMap<>();
      for (int i = 0; i < route.size(); i++) {
        String countryName = route.get(i);
        Country country = countriesMap.get(countryName);
        String continent = country.continent;
        // Add continent if first appearance
        continentFuel.putIfAbsent(continent, 0);
        // Only add fuel for intermediate countries (not source or destination)
        if (i != 0 && i != route.size() - 1) {
          continentFuel.put(continent, continentFuel.get(continent) + country.fuel);
        }
      }
      // Build output string
      StringBuilder sb = new StringBuilder();
      sb.append("[");
      boolean first = true;
      for (Map.Entry<String, Integer> entry : continentFuel.entrySet()) {
        if (!first) sb.append(", ");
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
        totalFuel += country.fuel;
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

  // Helper method to prompt for a valid country name (reused for both info-country and route)
  private String promptForValidCountry(MessageCli prompt) {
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
