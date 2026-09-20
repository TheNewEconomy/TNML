package net.tnemc.menu.core.icon.impl;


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

import net.tnemc.item.AbstractItemStack;
import net.tnemc.menu.core.compatibility.MenuPlayer;
import net.tnemc.menu.core.context.MenuContext;
import net.tnemc.menu.core.handlers.MenuClickHandler;
import net.tnemc.menu.core.icon.Icon;
import net.tnemc.menu.core.session.DataKey;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * An icon backed by typed viewer/session state.
 *
 * @param <T> state value type
 */
public class StateIcon<T> extends Icon {

  protected final Function<T, T> stateHandler;
  private final Map<T, AbstractItemStack<?>> states = new HashMap<>();
  private final DataKey<T> stateKey;
  private final T defaultState;

  public StateIcon(@NotNull final AbstractItemStack<?> item,
                   @Nullable final Function<MenuPlayer, AbstractItemStack<?>> itemProvider,
                   @NotNull final DataKey<T> stateKey, final T defaultState,
                   @NotNull final Function<T, T> stateHandler) {

    super(item, itemProvider);
    this.stateKey = stateKey;
    this.defaultState = defaultState;
    this.stateHandler = stateHandler;
  }

  @SuppressWarnings("unchecked")
  public StateIcon(@NotNull final AbstractItemStack<?> item,
                   @Nullable final Function<MenuPlayer, AbstractItemStack<?>> itemProvider,
                   final String stateID, final String defaultState,
                   @NotNull final Function<String, String> stateHandler) {

    this(item, itemProvider, (DataKey<T>)DataKey.of(stateID, String.class), (T)defaultState, value -> (T)stateHandler.apply((String)value));
  }

  public Map<T, AbstractItemStack<?>> getStates() {
    return states;
  }

  public void addState(final T state, final AbstractItemStack<?> item) {
    states.put(state, item);
  }

  public DataKey<T> stateKey() {
    return stateKey;
  }

  @Override
  public boolean onClick(final MenuClickHandler handler) {
    if(super.onClick(handler)) {

      final MenuContext context = handler.context();
      final T currentState = context.data().getOrDefault(stateKey, defaultState);

      context.data().set(stateKey, stateHandler.apply(currentState));
      context.refreshSlot(this);
    }
    return false;
  }

  @Override
  public AbstractItemStack<?> getItem(@NotNull final MenuContext context) {
    if(contextItemProvider != null) {

      return contextItemProvider.apply(context);
    }
    return states.getOrDefault(context.data().getOrDefault(stateKey, defaultState), item);
  }

  @Override
  public AbstractItemStack<?> getItem(@Nullable final MenuPlayer player) {
    if(player != null && player.viewer().isPresent()) {

      final T state = player.viewer().get().data().getOrDefault(stateKey, defaultState);
      return states.getOrDefault(state, item);
    }
    return item;
  }
}
