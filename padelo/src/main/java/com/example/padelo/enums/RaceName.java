package com.example.padelo.enums;

import java.util.HashMap;
import java.util.Map;

public enum RaceName {
  WHITE("White"),
  BLACK("Black"),
  HISPANIC("Hispanic"),
  ASIAN_PACIFIC_ISLANDER("Asian/Pacific Islander"),
  OTHER("Other");

  private final String displayName;
  private static final Map<String, RaceName> DISPLAY_NAME_TO_ENUM = new HashMap<>();

  static {
    for (RaceName race : values()) {
      DISPLAY_NAME_TO_ENUM.put(race.displayName, race);
    }
  }

  RaceName(String displayName) {
    this.displayName = displayName;
  }

  public String getDisplayName() {
    return displayName;
  }

  public static RaceName fromDisplayName(String displayName) {
    return DISPLAY_NAME_TO_ENUM.getOrDefault(displayName, null);
  }
}