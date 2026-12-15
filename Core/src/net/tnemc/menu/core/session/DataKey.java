package net.tnemc.menu.core.session;

/*
 * The New Menu Library
 * Copyright (C) 2022 - 2026 Daniel "creatorfromhell" Vidmar
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * MenuViewer
 *
 * @author creatorfromhell
 * @since 1.5.0.0
 */
public final class DataKey<T> {

  private final String identifier;
  private final Class<T> type;

  private DataKey(@NotNull final String identifier, @NotNull final Class<T> type) {

    this.identifier = Objects.requireNonNull(identifier, "identifier");
    this.type = Objects.requireNonNull(type, "type");
  }

  public static <T> DataKey<T> of(@NotNull final String identifier, @NotNull final Class<T> type) {

    return new DataKey<>(identifier, type);
  }

  public String identifier() {

    return identifier;
  }

  public Class<T> type() {

    return type;
  }

  @Override public boolean equals(final Object other) {
    if(this == other) {

      return true;
    }

    if(!(other instanceof final DataKey<?> key)) {

      return false;
    }

    return identifier.equals(key.identifier) && type.equals(key.type);
  }

  @Override
  public int hashCode() {

    return Objects.hash(identifier, type);
  }
}
