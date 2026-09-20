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

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MenuViewer
 *
 * @author creatorfromhell
 * @since 1.5.0.0
 */
public final class SessionData {

  private final Map<String, Object> values = new ConcurrentHashMap<>();

  public <T> void set(final DataKey<T> key, final T value) {

    if(value == null) {

      values.remove(key.identifier());
    } else {

      values.put(key.identifier(), key.type().cast(value));
    }
  }

  public <T> Optional<T> get(final DataKey<T> key) {

    final Object value = values.get(key.identifier());
    return (value == null)? Optional.empty() : Optional.of(key.type().cast(value));
  }

  public <T> T getOrDefault(final DataKey<T> key, final T defaultValue) {

    return get(key).orElse(defaultValue);
  }

  public void remove(final DataKey<?> key) {

    values.remove(key.identifier());
  }

  public void clear() {

    values.clear();
  }

  public void set(final String key, final Object value) {

    if(value == null) {

      values.remove(key);
    } else {

      values.put(key, value);
    }
  }
  public Optional<Object> get(final String key) {

    return Optional.ofNullable(values.get(key));
  }

  public Object getOrDefault(final String key, final Object defaultValue) {

    return values.getOrDefault(key, defaultValue);
  }
}
