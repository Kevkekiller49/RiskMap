package nz.ac.auckland.se281;

/** Thrown to indicate that a specified country name is invalid or not found in the map. */
public class InvalidCountryException extends Exception {
  /**
   * Constructs an InvalidCountryException with the specified detail message.
   *
   * @param message the detail message (typically the invalid country name)
   */
  public InvalidCountryException(String message) {
    super(message);
  }
}
