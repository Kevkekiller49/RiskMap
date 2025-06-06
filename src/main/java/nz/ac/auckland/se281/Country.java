package nz.ac.auckland.se281;

/**
 * The Country class represents a country in the Risk map. It stores the country's name, continent,
 * and fuel cost.
 */
public class Country {
  // The name of the country
  String name;
  // The continent the country belongs to
  String continent;
  // The fuel cost to cross the country
  int fuel;

  /**
   * Constructs a Country object with the given name, continent, and fuel cost.
   *
   * @param name the name of the country
   * @param continent the continent the country belongs to
   * @param fuel the fuel cost to cross the country
   */
  public Country(String name, String continent, int fuel) {
    this.name = name;
    this.continent = continent;
    this.fuel = fuel;
  }
}
