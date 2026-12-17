package org.sebsy.cicd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Arrange / Act / Assert, one behaviour per test — the shape the labs extend. */
class VersionTest {

  @Test
  @DisplayName("parse reads MAJOR.MINOR.PATCH")
  void parse_reads_the_three_numbers() {
    Version version = Version.parse("1.4.2");

    assertEquals(1, version.major());
    assertEquals(4, version.minor());
    assertEquals(2, version.patch());
  }

  @Test
  @DisplayName("a feature resets the patch")
  void next_minor_resets_the_patch() {
    Version next = Version.parse("1.4.2").nextMinor();

    assertEquals("1.5.0", next.toString());
  }

  @Test
  @DisplayName("versions compare number by number, not as text")
  void compare_is_numeric() {
    assertTrue(Version.parse("1.10.0").compareTo(Version.parse("1.9.0")) > 0);
  }

  @Test
  @DisplayName("a malformed version is rejected, never guessed")
  void parse_rejects_garbage() {
    assertThrows(IllegalArgumentException.class, () -> Version.parse("1.4"));
  }

  @Test
  @DisplayName("a breaking change resets minor and patch")
  void next_major_resets_minor_and_patch() {
    Version version = Version.parse("1.4.2");

    Version next = version.nextMajor();

    assertEquals("2.0.0", next.toString());
  }

  @Test
  @DisplayName("0.0.0 is the smallest valid version")
  void parse_accepts_all_zeros() {
    Version version = Version.parse("0.0.0");

    assertEquals(0, version.major());
    assertEquals(0, version.minor());
    assertEquals(0, version.patch());
  }

  @Test
  @DisplayName("the major wins over any minor and patch")
  void major_wins_over_minor_and_patch() {
    Version two = Version.parse("2.0.0");
    Version almostTwo = Version.parse("1.99.99");

    int result = two.compareTo(almostTwo);

    assertTrue(result > 0);
  }

  @Test
  @DisplayName("a fix only moves the patch")
  void next_patch_only_moves_the_patch() {
    Version version = Version.parse("1.4.2");

    Version next = version.nextPatch();

    assertEquals("1.4.3", next.toString());
  }

  @Test
  @DisplayName("letters are rejected, not read as numbers")
  void parse_rejects_letters() {
    assertThrows(IllegalArgumentException.class, () -> Version.parse("a.b.c"));
  }

  @Test
  @DisplayName("a version number is never negative")
  void constructor_rejects_negative_numbers() {
    assertThrows(IllegalArgumentException.class, () -> new Version(-1, 0, 0));
  }
}
